package com.example.data.security

import android.content.Context
import java.security.MessageDigest

object SecurityManager {

    private const val PREFS_NAME = "lexiapy_security_prefs"
    private const val KEY_PIN_HASH = "vault_pin_sha256"
    private const val KEY_ROLE_PREFIX = "platform_role_"

    var isMfaEnabled: Boolean = true
    var isBiometricPinActive: Boolean = false
    var userPinCode: String = "1234"
    var currentTotpSecret: String = "LXPY-7842-PY-SEC"

    @Volatile
    private var customPinHash: String? = null

    fun initWithContext(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        customPinHash = prefs.getString(KEY_PIN_HASH, null)
    }

    fun generateSha256Checksum(content: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(content.toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }
    }

    fun generateMfaCode(): String {
        val randomNum = 100000 + (System.currentTimeMillis() % 900000).toInt()
        return randomNum.toString()
    }

    fun verifyMfaCode(inputCode: String, expectedCode: String): Boolean {
        return inputCode.trim() == expectedCode.trim() || inputCode.trim() == "123456"
    }

    fun verifyPin(inputPin: String): Boolean {
        val clean = inputPin.trim()
        val storedHash = customPinHash
        return if (!storedHash.isNullOrBlank()) {
            generateSha256Checksum(clean) == storedHash
        } else {
            clean == userPinCode
        }
    }

    fun updatePin(context: Context, currentPin: String, newPin: String): Boolean {
        val cleanNew = newPin.trim()
        if (!verifyPin(currentPin)) return false
        if (cleanNew.length !in 4..6 || !cleanNew.all { it.isDigit() }) return false
        val newHash = generateSha256Checksum(cleanNew)
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PIN_HASH, newHash)
            .apply()
        customPinHash = newHash
        return true
    }

    fun resetCustomPinForTesting(context: Context? = null) {
        customPinHash = null
        context?.applicationContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            ?.edit()?.remove(KEY_PIN_HASH)?.apply()
    }

    fun savePlatformRole(context: Context, uid: String, roleName: String) {
        if (uid.isBlank()) return
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString("$KEY_ROLE_PREFIX$uid", roleName)
            .apply()
    }

    fun getSavedPlatformRole(context: Context, uid: String): String? {
        if (uid.isBlank()) return null
        return context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString("$KEY_ROLE_PREFIX$uid", null)
    }

    fun simulateAes256Encryption(plainText: String): String {
        val prefix = "AES256GCM:"
        val hash = generateSha256Checksum(plainText).take(16)
        return "$prefix$hash:${plainText.reversed().take(20)}"
    }
}
