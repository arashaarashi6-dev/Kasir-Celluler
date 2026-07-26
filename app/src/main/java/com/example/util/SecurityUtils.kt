package com.example.util

import java.security.MessageDigest

object SecurityUtils {

    /**
     * Hashes a raw PIN or password string using SHA-256.
     */
    fun hashPin(pin: String): String {
        if (pin.isBlank()) return ""
        val bytes = MessageDigest.getInstance("SHA-256").digest(pin.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    /**
     * Verifies an input PIN against a stored hash or legacy plain-text PIN.
     */
    fun verifyPin(inputPin: String, storedHashOrPin: String): Boolean {
        if (inputPin.isBlank() || storedHashOrPin.isBlank()) return false
        val trimmedInput = inputPin.trim()
        if (storedHashOrPin == trimmedInput) return true // Legacy unhashed check
        return hashPin(trimmedInput).equals(storedHashOrPin, ignoreCase = true)
    }

    /**
     * Sanitizes user input string by stripping HTML tags and trimming unwanted control characters.
     */
    fun sanitizeInput(input: String): String {
        return input.replace(Regex("<[^>]*>"), "").replace(Regex("[\r\n\t]+"), " ").trim()
    }

    /**
     * Validates if a PIN string is numeric and between 4 and 6 digits.
     */
    fun validatePin(pin: String): Boolean {
        val trimmed = pin.trim()
        return trimmed.matches(Regex("^\\d{4,6}$"))
    }

    /**
     * Validates phone number format (optional leading +, numeric digits, hyphens, min 8 chars if provided).
     */
    fun validatePhone(phone: String): Boolean {
        val trimmed = phone.trim()
        if (trimmed.isBlank() || trimmed == "-") return true
        return trimmed.matches(Regex("^[+]?[0-9\\s-]{8,18}$"))
    }

    /**
     * Validates numeric amount string and returns Double value if >= 0.
     */
    fun validateAmount(amountStr: String): Double? {
        val cleaned = amountStr.replace(".", "").replace(",", ".").trim()
        val parsed = cleaned.toDoubleOrNull()
        return if (parsed != null && parsed >= 0) parsed else null
    }

    /**
     * Masks sensitive phone numbers or usernames for display in audit logs or public views.
     */
    fun maskPhone(phone: String): String {
        if (phone.length <= 4) return phone
        val prefix = phone.take(3)
        val suffix = phone.takeLast(3)
        return "$prefix***$suffix"
    }
}
