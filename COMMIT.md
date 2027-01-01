feat(security): encrypt the saved MyAnimeList sign-in

- Keep the account data (tokens, username, login code, recommendations) in an
  encrypted file, using Tink with a key locked by Android Keystore
- Move the data of existing installs over on first start, so nobody has to sign
  in again, and empty the old unencrypted file afterwards
- If the key can't be read for a moment, keep the encrypted file untouched; if
  it's gone for good, ask to sign in again
- Leave the new file and its key out of backup and device transfer
- Add datastore-tink 1.3.0 and tink-android 1.24.0
