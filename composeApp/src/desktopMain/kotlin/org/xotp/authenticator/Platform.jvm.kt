package org.xotp.authenticator

class JVMPlatform: Platform {
    override val name: String = "Java ${System.getProperty("java.version")}"
    override val type: String = "JVM"
}

actual fun getPlatform(): Platform = JVMPlatform()
