package com.skydive
import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class Store(c: Context) {
  val p = c.getSharedPreferences("sky", Context.MODE_PRIVATE)
  private fun key(): SecretKey {
    val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
    (ks.getKey("sky", null) as SecretKey?)?.let { return it }
    val g = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
    g.init(KeyGenParameterSpec.Builder("sky", KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
      .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())
    return g.generateKey()
  }
  var apiKey: String
    get() = try {
      val (iv, d) = p.getString("k", "")!!.split(":").map { Base64.decode(it, Base64.NO_WRAP) }
      val c = Cipher.getInstance("AES/GCM/NoPadding")
      c.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, iv)); String(c.doFinal(d))
    } catch (e: Exception) { "" }
    set(v) {
      val c = Cipher.getInstance("AES/GCM/NoPadding"); c.init(Cipher.ENCRYPT_MODE, key())
      val enc = { b: ByteArray -> Base64.encodeToString(b, Base64.NO_WRAP) }
      p.edit().putString("k", enc(c.iv) + ":" + enc(c.doFinal(v.toByteArray()))).apply()
    }
  fun num(n: String) = p.getString(n, "")!!.replace(',', '.').toDoubleOrNull() ?: 0.0
}
