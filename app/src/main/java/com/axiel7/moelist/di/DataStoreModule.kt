package com.axiel7.moelist.di

import android.content.Context
import androidx.datastore.core.DataMigration
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStoreFile
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.axiel7.moelist.data.local.AccountDataStore
import com.axiel7.moelist.data.local.AccountKey
import com.axiel7.moelist.data.repository.DefaultPreferencesRepository
import kotlinx.coroutines.flow.map
import org.koin.android.ext.koin.androidApplication
import org.koin.core.qualifier.named
import org.koin.dsl.module

const val DEFAULT_DATA_STORE = "default"
const val NOTIFICATIONS_DATA_STORE = "notifications"
/** Excluded from backup by name: keep res/xml/backup_rules.xml and data_extraction_rules.xml in step. */
const val ACCOUNT_DATA_STORE = "account"
private const val ENCRYPTED_ACCOUNT_FILE = "account.enc"

val dataStoreModule = module {
    single(named(DEFAULT_DATA_STORE)) { provideDataStore(androidApplication(), DEFAULT_DATA_STORE) }
    single(named(NOTIFICATIONS_DATA_STORE)) { provideDataStore(androidApplication(), NOTIFICATIONS_DATA_STORE) }
    single<DataStore<Preferences>>(named(ACCOUNT_DATA_STORE)) {
        // The unencrypted file of 3.5.7 and older, emptied once its data has been encrypted
        val plainStore = provideDataStore(
            context = androidApplication(),
            name = ACCOUNT_DATA_STORE,
            migrations = listOf(
                DefaultPreferencesRepository.accountDataMigration(get(named(DEFAULT_DATA_STORE)))
            ),
        )
        AccountDataStore(
            plainStore = plainStore,
            file = androidApplication().dataStoreFile(ENCRYPTED_ACCOUNT_FILE),
            migration = DefaultPreferencesRepository.accountEncryptionMigration(plainStore),
            onDamaged = { DefaultPreferencesRepository.lostAccountData },
            loadKey = AccountKey(androidApplication())::load,
        )
    }
}

private fun provideDataStore(
    context: Context,
    name: String,
    migrations: List<DataMigration<Preferences>> = emptyList(),
) = PreferenceDataStoreFactory.create(
    // A damaged file can't be read ever again: start it over rather than fail on every read
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
    migrations = migrations,
) {
    context.preferencesDataStoreFile(name)
}

fun <T> DataStore<Preferences>.getValue(key: Preferences.Key<T>) = data.map { it[key] }

fun <T> DataStore<Preferences>.getValue(
    key: Preferences.Key<T>,
    default: T,
) = data.map { it[key] ?: default }

suspend fun <T> DataStore<Preferences>.setValue(
    key: Preferences.Key<T>,
    value: T?
) = edit {
    if (value != null) it[key] = value
    else it.remove(key)
}