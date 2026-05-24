package org.xotp.authenticator.database

interface OTPStorage {
    fun saveAccount(otpAccount: OtpAccount)
    fun getAccount(accountName: String): OtpAccount?
    // fun getAllAccounts(): List<OTPAccount>
    fun clearAccount(accountName: String)
}
