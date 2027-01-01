package com.axiel7.moelist.data.local

import android.content.Context
import androidx.datastore.core.DataMigration
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesFileSerializer
import androidx.datastore.tink.AeadSerializer
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplate
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.aead.PredefinedAeadParameters
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import com.google.crypto.tink.integration.android.AndroidKeystore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import javax.crypto.BadPaddingException

/**
 * The account preferences, encrypted on disk.
 *
 * The key is read from Android Keystore on first use. If that fails, [plainStore] is used until
 * the app restarts, without touching the encrypted file: Keystore can fail for a moment on some
 * phones, and that must not lose the sign-in. What was saved there is moved into the encrypted
 * file by [migration] on the next start that can read the key.
 *
 * @param plainStore the unencrypted file older versions kept the account in
 * @param file where the encrypted preferences are kept
 * @param onDamaged what to start over with when [file] can't be decrypted
 * @param loadKey returns null when the key can't be read right now
 */
class AccountDataStore(
    private val plainStore: DataStore<Preferences>,
    private val file: File,
    private val migration: DataMigration<Preferences>,
    private val onDamaged: () -> Preferences,
    private val loadKey: suspend () -> Aead?,
) : DataStore<Preferences> {

    private val lock = Mutex()
    private var openStore: DataStore<Preferences>? = null

    override val data: Flow<Preferences> = flow { emitAll(store().data) }

    override suspend fun updateData(
        transform: suspend (t: Preferences) -> Preferences,
    ): Preferences =
        // A read-only copy, so nothing can change the value DataStore keeps in memory
        store().updateData { transform(it).toPreferences() }

    /** Picked once: switching files while the app runs would lose changes. */
    private suspend fun store(): DataStore<Preferences> = lock.withLock {
        openStore ?: (loadKey()?.let(::encryptedStore) ?: plainStore).also { openStore = it }
    }

    private fun encryptedStore(aead: Aead) = DataStoreFactory.create(
        serializer = AeadSerializer(
            aead = aead,
            wrappedSerializer = PreferencesFileSerializer,
            associatedData = file.name.encodeToByteArray(),
        ),
        corruptionHandler = ReplaceFileCorruptionHandler { onDamaged() },
        migrations = listOf(migration),
        produceFile = { file },
    )
}

/**
 * The key of [AccountDataStore]: a Tink key kept in the app's preferences, itself encrypted with a
 * key that never leaves Android Keystore. Where Keystore doesn't work at all, Tink keeps its key
 * unencrypted instead.
 */
class AccountKey(private val context: Context) {

    /** Null when the key exists but can't be read right now. Makes a new one if it's gone for good. */
    suspend fun load(): Aead? = withContext(Dispatchers.IO) {
        repeat(LOAD_ATTEMPTS) { attempt ->
            if (attempt > 0) delay(RETRY_DELAY_MILLIS)
            try {
                return@withContext readOrCreate()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // The file it encrypted is then unreadable, and gets replaced on first read
                if (isLost(e)) delete()
            }
        }
        null
    }

    private fun readOrCreate(): Aead {
        AeadConfig.register()
        return AndroidKeysetManager.Builder()
            .withSharedPref(context, KEYSET_NAME, ACCOUNT_KEY_PREFERENCES)
            .withKeyTemplate(KeyTemplate.createFrom(PredefinedAeadParameters.AES256_GCM))
            .withMasterKeyUri("android-keystore://$KEYSTORE_ALIAS")
            .build()
            .keysetHandle
            .getPrimitive(RegistryConfiguration.get(), Aead::class.java)
    }

    /** Whether trying again can't help: the Keystore key is gone, or isn't the one that was used. */
    private fun isLost(error: Exception): Boolean =
        generateSequence<Throwable>(error) { it.cause }.any { it is BadPaddingException } ||
            runCatching { !AndroidKeystore.hasKey(KEYSTORE_ALIAS) }.getOrDefault(false)

    private fun delete() {
        context.getSharedPreferences(ACCOUNT_KEY_PREFERENCES, Context.MODE_PRIVATE)
            .edit().remove(KEYSET_NAME).commit()
        try {
            AndroidKeystore.deleteKey(KEYSTORE_ALIAS)
        } catch (_: Exception) {
            // Still there and unusable: the next attempt fails too, and the next start tries again
        }
    }

    private companion object {
        /** Excluded from backup by name: keep backup_rules.xml and data_extraction_rules.xml in step. */
        const val ACCOUNT_KEY_PREFERENCES = "account_key"
        const val KEYSET_NAME = "account_keyset"
        const val KEYSTORE_ALIAS = "yumelist_account"
        const val LOAD_ATTEMPTS = 3
        const val RETRY_DELAY_MILLIS = 100L
    }
}
