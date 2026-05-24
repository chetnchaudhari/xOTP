package org.xotp.authenticator.database

data class OTPAccountold (
    val accountName: String,
    val issuer: String,
    val sharedSecret: String,
    val algorithm: OTPAlgorithm,
    val period: Int = 30,
    // val counter: Long = 0L
)

enum class OTPAlgorithm {
    TOTP, HOTP
}
