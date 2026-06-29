package com.imedisync.isyncwave.common.util

import android.util.Base64
import android.util.Log
import com.google.android.gms.common.util.Base64Utils
import java.security.*
import java.security.spec.InvalidKeySpecException
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.X509EncodedKeySpec
import javax.crypto.Cipher

object KeyCryptoUtil {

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

    fun sliceLineBreak(str:String):String{
        return str.replace("\n", "")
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


    fun getRSAEncryptStringOwnKey(input:String,publicKey: PublicKey):String{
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
}