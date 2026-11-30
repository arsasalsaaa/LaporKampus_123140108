package com.laporkampus

class JVMPlatform: Platform {
    override val name: String = "Java ${System.getProperty("java.version")}"
}

actual fun getPlatform(): Platform = JVMPlatform()

// Implementasi actual fungsi vibrate() untuk platform Desktop (JVM)
//actual fun vibrate() { // Memenuhi kontrak expect fun vibrate() dari commonMain
//    println("Simulasi getar di Desktop (JVM)") // Desktop tidak punya motor getar, sehingga dicetak ke konsol
//}