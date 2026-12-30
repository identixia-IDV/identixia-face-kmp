
package com.identixia.face.kmp

actual class FaceSdk {
    actual fun activate(license: String) = com.identixia.FaceSdk.activate(license)
    actual fun open(configJson: String): Long = com.identixia.FaceSdk.open(configJson)
    actual fun execute(context: Long, requestJson: String, parts: Map<String, ByteArray>): String {
        val names = parts.keys.toTypedArray()
        val blobs = parts.values.toTypedArray()
        return com.identixia.FaceSdk.execute(context, requestJson, names, blobs)
    }
    actual fun close(context: Long) = com.identixia.FaceSdk.close(context)
}
