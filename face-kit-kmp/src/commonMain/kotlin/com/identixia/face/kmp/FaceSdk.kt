
package com.identixia.face.kmp

/** Shared Identixia FaceSDK session for Android and iOS. */
expect class FaceSdk() {
    fun activate(license: String)
    fun open(configJson: String): Long
    fun execute(context: Long, requestJson: String, parts: Map<String, ByteArray> = emptyMap()): String
    fun close(context: Long)
}
