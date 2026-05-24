package org.xotp.authenticator.util

import java.security.InvalidKeyException
import java.security.NoSuchAlgorithmException
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import java.io.ByteArrayOutputStream

object OtpGenerator {

    private const val HOTP_DIGITS = 6L
    private const val TOTP_TIME_STEP = 30L

    fun generateHOTP(secret: ByteArray, counter: Long, algorithm: String = "HmacSHA1", digits: Long = HOTP_DIGITS): String {
        val counterBytes = longToBytes(counter)
        val hmac = hmac(secret, counterBytes, algorithm)
        val mod = Math.pow(10.0, digits.toDouble()).toLong()
        return (truncateHash(hmac) % mod).toString().padStart(digits.toInt(), '0')
    }

    fun generateTOTP(secret: ByteArray, algorithm: String = "HmacSHA1", time: Long = TOTP_TIME_STEP, digits: Long = HOTP_DIGITS): String {
        val counter = System.currentTimeMillis() / (time * 1000L)
        return generateHOTP(secret, counter, algorithm, digits)
    }

    fun decodeBase32(base32: String): ByteArray {
        val base32Alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"
        var cleanedInput = base32.replace("=", "").replace("\\s".toRegex(), "").uppercase()

        if (cleanedInput.isEmpty()) return ByteArray(0)

        val output = ByteArrayOutputStream()
        var buffer = 0
        var bitsLeft = 0

        for (c in cleanedInput) {
            val value = base32Alphabet.indexOf(c)
            require(value >= 0) { "Invalid Base32 character: $c" }

            buffer = buffer shl 5 or value
            bitsLeft += 5

            if (bitsLeft >= 8) {
                output.write(buffer shr (bitsLeft - 8) and 0xFF)
                bitsLeft -= 8
            }
        }

        return output.toByteArray()
    }

    private fun longToBytes(value: Long): ByteArray {
        return ByteArray(8) { i ->
            (value ushr (8 * (7 - i))).toByte()
        }
    }

    private fun hmac(secret: ByteArray, data: ByteArray, algorithm: String): ByteArray {
        return try {
            val mac = Mac.getInstance(algorithm)
            mac.init(SecretKeySpec(secret, algorithm))
            mac.doFinal(data)
        } catch (e: NoSuchAlgorithmException) {
            throw RuntimeException("$algorithm not supported", e)
        } catch (e: InvalidKeyException) {
            throw RuntimeException("Invalid secret key", e)
        }
    }

    private fun truncateHash(hmac: ByteArray): Long {
        val offset = hmac.last().toInt() and 0x0F
        val code = ((hmac[offset].toInt() and 0x7F).toLong() shl 24) or
        ((hmac[offset + 1].toInt() and 0xFF).toLong() shl 16) or
        ((hmac[offset + 2].toInt() and 0xFF).toLong() shl 8) or
        (hmac[offset + 3].toInt() and 0xFF).toLong()

        return code
    }

    fun generateHotpCode(base32Secret: String, counter: Long, algorithm: String = "HmacSHA1", digits: Long = HOTP_DIGITS): String {
        val secret = decodeBase32(base32Secret)
        return generateHOTP(secret, counter, algorithm, digits)
    }

    fun generateTotpCode(base32Secret: String, algorithm: String = "HmacSHA1", time: Long = TOTP_TIME_STEP, digits: Long = HOTP_DIGITS): String {
        val secret = decodeBase32(base32Secret)
        return generateTOTP(secret, algorithm, time, digits)
    }

    fun generateNextHOTP(base32Secret: String, currentCounter: Long, algorithm: String = "HmacSHA1", digits: Long = HOTP_DIGITS): String {
        val secret = decodeBase32(base32Secret)
        return generateHOTP(secret, currentCounter + 1, algorithm, digits)
    }

    fun generateNextTOTP(base32Secret: String, algorithm: String = "HmacSHA1",time: Long = TOTP_TIME_STEP, digits: Long = HOTP_DIGITS): String {
        val secret = decodeBase32(base32Secret)
        val currentTime = System.currentTimeMillis()
        val nextCounter = (currentTime / (time * 1000L)) + 1
        return generateHOTP(secret, nextCounter, algorithm, digits)
    }
}


// fun main() {
    //     val secret = "GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ"
    //     println("SHA1:    ${Authenticator.generateHOTP(Authenticator.decodeBase32(secret), 0L, Authenticator.Algorithm.SHA1)}")
    //     println("SHA256:  ${Authenticator.generateHOTP(Authenticator.decodeBase32(secret), 0L, Authenticator.Algorithm.SHA256)}")
    //     println("SHA512:  ${Authenticator.generateHOTP(Authenticator.decodeBase32(secret), 0L, Authenticator.Algorithm.SHA512)}")
    //
    //     val totpSecret = "JBSWY3DPEHPK3PXP"
    //     println("\nCurrent TOTP Codes:")
    //     println("SHA1:    ${Authenticator.generateTotpCode(totpSecret, Authenticator.Algorithm.SHA1)}")
    //     println("SHA256:  ${Authenticator.generateTotpCode(totpSecret, Authenticator.Algorithm.SHA256)}")
    //     println("SHA512:  ${Authenticator.generateTotpCode(totpSecret, Authenticator.Algorithm.SHA512)}")
    // }
