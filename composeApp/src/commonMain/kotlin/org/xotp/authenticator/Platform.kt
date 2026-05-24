package org.xotp.authenticator

interface Platform {
    val name: String
    val type: String
}

expect fun getPlatform(): Platform
