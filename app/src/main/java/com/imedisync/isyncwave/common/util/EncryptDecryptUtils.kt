package com.imedisync.isyncwave.common.util

import android.content.Context
import android.os.Build
import android.util.Base64
import android.util.Log
import androidx.annotation.RequiresApi
import com.google.android.gms.common.util.Base64Utils
import com.imedisync.isyncwave.common.Constants
import java.nio.charset.StandardCharsets
import java.security.*
import java.security.spec.InvalidKeySpecException
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.X509EncodedKeySpec
import java.util.*
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

class EncryptDecryptUtils {

    private val rsaPublicKey = "-----BEGIN PUBLIC KEY-----\n" +
            "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCRSQY7vJFDDejWCGn5WtSX+6dR\n" +
            "GP0mN0hySnnFUgfXsyDboFZNlmKfUvSFxpuO2M3KeGrSFFfjP1kue6EjrXinkuls\n" +
            "C8EYSE9Htb9R+Is+KmAYda2jRwaYIty1QpBClziRR5/eqVkSi/zVQkRegA6/y66z\n" +
            "t4JkPVRALfVQFXVXSQIDAQAB\n" +
            "-----END PUBLIC KEY-----"

    fun getRSAEncryptString(input: String): String {
        val cipher = Cipher.getInstance("rsa/ecb/pkcs1padding")
        cipher.init(Cipher.ENCRYPT_MODE, pemToKey(rsaPublicKey) as PublicKey)
        val encrypt = cipher.doFinal(input.toByteArray())
        return  Base64Utils.encode(encrypt)
    }

    private fun pemToKey(keyStr : String): Key?{
        return try{
            val keyFactory: KeyFactory = KeyFactory.getInstance("RSA")
            var keyString = keyStr
            var tmpKey: Key? = null;
            if (keyString.contains("PUBLIC KEY") ) {
                keyString = keyString.replace("-----BEGIN PUBLIC KEY-----", "")
                keyString = keyString.replace("-----END PUBLIC KEY-----", "")
                val spec = X509EncodedKeySpec(Base64.decode(keyString, Base64.DEFAULT))
                tmpKey = keyFactory.generatePublic(spec)
            } else if (keyString.contains("PRIVATE KEY")) {
                keyString = keyString.replace("-----BEGIN RSA PRIVATE KEY-----", "")
                keyString = keyString.replace("-----END RSA PRIVATE KEY-----", "")
                val spec = PKCS8EncodedKeySpec(Base64.decode(keyString, Base64.DEFAULT))
                tmpKey = keyFactory.generatePrivate(spec)
            }
            tmpKey
        }  catch (e: NoSuchAlgorithmException) {
            e.printStackTrace()
            null
        } catch (e: InvalidKeySpecException) {
            e.printStackTrace()
            null
        }
    }

    fun KeytoPEM (key : Key):String{
        var keyString="";
        val KeyBase64: String = Base64.encodeToString(key.encoded, Base64.NO_WRAP)
        Log.d("linsoo","algorithm : "+key.algorithm)
        Log.d("linsoo","format : "+key.format)
        if (key is PublicKey){
            keyString = KeyBase64.chunked(64).joinToString(
                separator = "\n",
                prefix = "-----BEGIN PUBLIC KEY-----\n",
                postfix = "\n-----END PUBLIC KEY-----\n"
            )
        } else if (key is PrivateKey){
            keyString = KeyBase64.chunked(64).joinToString(
                separator = "\n",
                prefix = "-----BEGIN PRIVATE KEY-----\n",
                postfix = "\n-----END PRIVATE KEY-----\n"
            )
        }
        return keyString;
    }


    fun getRSAEncryptStringOwnKey(input:String,publicKey:PublicKey ):String{
        val cipher = Cipher.getInstance("rsa/ecb/pkcs1padding")
        cipher.init(Cipher.ENCRYPT_MODE, publicKey)
        val encrypt = cipher.doFinal(input.toByteArray())
        return  Base64Utils.encode(encrypt)
    }

    fun getRSADecryptStringOwnKey(input:String, privateKey: PrivateKey):String{ // PublicKey
        val byteEncrypt: ByteArray = Base64Utils.decode(input)
        val cipher = Cipher.getInstance("rsa/ecb/pkcs1padding")
        cipher.init(Cipher.DECRYPT_MODE, privateKey)
        val decrypt = cipher.doFinal(byteEncrypt)
        return String(decrypt)
    }

    fun saveSecretKey(secretKey: SecretKey) {
        val encodedKey = Base64.encodeToString(secretKey.encoded, Base64.NO_WRAP)
        prefUtils!!.saveSecretKey(encodedKey)
    }

    /*
     * Use this method to aut--generate key
     *
     * */
    val secretKey: SecretKey
        get() {
            val encodedKey = prefUtils!!.secretKey
            if (null == encodedKey || encodedKey.isEmpty()) {
                val secureRandom = SecureRandom()
                var keyGenerator: KeyGenerator? = null
                try {
                    keyGenerator = KeyGenerator.getInstance(Constants.KEY_SPEC_ALGORITHM)
                } catch (e: NoSuchAlgorithmException) {
                    e.printStackTrace()
                }
                if (keyGenerator != null) {
                    keyGenerator.init(Constants.OUTPUT_KEY_LENGTH, secureRandom)
                    val secretKey = keyGenerator.generateKey()
                    saveSecretKey(secretKey)
                    return secretKey
                }
            }
            val decodedKey = Base64.decode(encodedKey, Base64.NO_WRAP)
            return SecretKeySpec(decodedKey, 0, decodedKey.size, Constants.KEY_SPEC_ALGORITHM)
        }

    /*
     * Use this method to generate the key using user specified key
     *
     * */
    @RequiresApi(api = Build.VERSION_CODES.KITKAT)
    fun getSecretKey(userKey: String): SecretKey {
        val encodedKey = prefUtils!!.secretKey
        if (null == encodedKey || encodedKey.isEmpty()) {
            var key: ByteArray? = userKey.toByteArray(StandardCharsets.UTF_8)
            val sha: MessageDigest
            try {
                sha = MessageDigest.getInstance("SHA-1")
                key = sha.digest(key)
                key = Arrays.copyOf(key, 16) // use only first 128 bit
            } catch (e: NoSuchAlgorithmException) {
                e.printStackTrace()
            }
            val secretKey = SecretKeySpec(key, Constants.KEY_SPEC_ALGORITHM)
            saveSecretKey(secretKey)
            return secretKey
        }
        val decodedKey = Base64.decode(encodedKey, Base64.NO_WRAP)
        return SecretKeySpec(decodedKey, 0, decodedKey.size, Constants.KEY_SPEC_ALGORITHM)
    }

    companion object {
        var instance: EncryptDecryptUtils? = null
        private var prefUtils: PrefUtils? = null
        fun getInstance(context: Context?): EncryptDecryptUtils? {
            if (null == instance) instance = EncryptDecryptUtils()
            if (null == prefUtils) prefUtils = PrefUtils.getInstance(context)
            return instance
        }

        @Throws(Exception::class)
        fun encode(yourKey: SecretKey, fileData: ByteArray?): ByteArray {
            val data = yourKey.encoded
            val skeySpec = SecretKeySpec(data, 0, data.size, Constants.KEY_SPEC_ALGORITHM)
            val cipher = Cipher.getInstance(Constants.CIPHER_ALGORITHM)
            cipher.init(Cipher.ENCRYPT_MODE, skeySpec, IvParameterSpec(ByteArray(cipher.blockSize)))
            return cipher.doFinal(fileData)
        }

        @Throws(Exception::class)
        fun decode(yourKey: SecretKey?, fileData: ByteArray?): ByteArray {
            val decrypted: ByteArray
            val cipher = Cipher.getInstance(Constants.CIPHER_ALGORITHM)
            cipher.init(Cipher.DECRYPT_MODE, yourKey, IvParameterSpec(ByteArray(cipher.blockSize)))
            decrypted = cipher.doFinal(fileData)
            return decrypted
        }

        fun decryptWithAES256(key: ByteArray, encText: ByteArray, iv: ByteArray): String {
            val keySpec = SecretKeySpec(key, Constants.KEY_SPEC_ALGORITHM)
            val cipher = Cipher.getInstance(Constants.CIPHER_ALGORITHM)
            cipher.init(Cipher.DECRYPT_MODE, keySpec, IvParameterSpec(iv))
            val secureKey = cipher.doFinal(encText)
            return String(secureKey)
        }
    }
}