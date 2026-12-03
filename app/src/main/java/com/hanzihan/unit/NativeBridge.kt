package com.hanzihan.unit

object NativeBridge {
    init { System.loadLibrary("unit_engine") }
    external fun runUnit(arguments: Array<String>): String
}
