package de.lukasneugebauer.nextcloudcookbook.core.data

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Encrypts and decrypts what must stay secret on the phone. Kept apart so that tests can replace it. */
interface SecretCipher {
    /** Returns the encrypted text, or null when the phone cannot encrypt. Never throws. */
    fun encrypt(plain: String): String?

    /** Returns the original text, or null when it cannot be read (lost key, damaged text). Never throws. */
    fun decrypt(stored: String): String?
}

/**
 * AES-GCM with a key kept by Android ("Android Keystore"): the key never leaves the phone and the
 * app itself cannot read it, only use it. Same choice as Indiana Notes and Task Norris.
 *
 * The key asks for no screen unlock: recipes must load as soon as the app opens.
 */
class KeystoreSecretCipher : SecretCipher {
    private fun key(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        generator.init(
            KeyGenParameterSpec
                .Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(KEY_BITS)
                .build(),
        )
        return generator.generateKey()
    }

    @Synchronized
    override fun encrypt(plain: String): String? =
        try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, key())
            // The initialisation vector (not secret) is stored in front of the encrypted text.
            val iv = cipher.iv
            val data = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
            Base64.encodeToString(byteArrayOf(iv.size.toByte()) + iv + data, Base64.NO_WRAP)
        } catch (e: Exception) {
            null
        }

    @Synchronized
    override fun decrypt(stored: String): String? =
        try {
            val all = Base64.decode(stored, Base64.NO_WRAP)
            val ivSize = all[0].toInt()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(TAG_BITS, all, 1, ivSize))
            String(cipher.doFinal(all, 1 + ivSize, all.size - 1 - ivSize), Charsets.UTF_8)
        } catch (e: Exception) {
            null
        }

    private companion object {
        const val KEYSTORE = "AndroidKeyStore"
        const val KEY_ALIAS = "harrypopote_account"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val KEY_BITS = 256
        const val TAG_BITS = 128
    }
}
