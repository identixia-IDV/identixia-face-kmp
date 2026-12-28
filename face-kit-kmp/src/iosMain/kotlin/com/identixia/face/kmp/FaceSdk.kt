package com.identixia.face.kmp

import com.identixia.face.nativeapi.ix_face_activate
import com.identixia.face.nativeapi.ix_face_create
import com.identixia.face.nativeapi.ix_face_ctx
import com.identixia.face.nativeapi.ix_face_destroy
import com.identixia.face.nativeapi.ix_face_execute
import com.identixia.face.nativeapi.ix_face_part
import com.identixia.face.nativeapi.ix_face_request
import com.identixia.face.nativeapi.ix_face_result
import com.identixia.face.nativeapi.ix_face_result_json
import com.identixia.face.nativeapi.ix_face_result_release
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.CPointer
import kotlinx.cinterop.CPointerVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.Pinned
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.allocArray
import kotlinx.cinterop.get
import kotlinx.cinterop.interpretCPointer
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.nativeNullPtr
import kotlinx.cinterop.pin
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.sizeOf
import kotlinx.cinterop.toKString
import kotlinx.cinterop.value

@OptIn(ExperimentalForeignApi::class)
actual class FaceSdk {
    actual fun activate(license: String) {
        if (ix_face_activate(license) != 0) error("license was not accepted")
    }

    actual fun open(configJson: String): Long = memScoped {
        val ctx = alloc<CPointerVar<ix_face_ctx>>()
        val out = alloc<CPointerVar<ix_face_result>>()
        val request = alloc<ix_face_request>()
        val pins = mutableListOf<Pinned<ByteArray>>()
        fill(request, configJson, emptyMap(), pins)
        try {
            val status = ix_face_create(request.ptr, ctx.ptr, out.ptr)
            out.value?.let { ix_face_result_release(it) }
            val opened = ctx.value ?: error("open failed")
            if (status != 0) error("open failed")
            opened.rawValue.toLong()
        } finally {
            pins.forEach { it.unpin() }
        }
    }

    actual fun execute(context: Long, requestJson: String, parts: Map<String, ByteArray>): String = memScoped {
        if (context == 0L) error("The SDK is not open.")
        val out = alloc<CPointerVar<ix_face_result>>()
        val request = alloc<ix_face_request>()
        val pins = mutableListOf<Pinned<ByteArray>>()
        fill(request, requestJson, parts, pins)
        try {
            ix_face_execute(context.asCtx(), request.ptr, out.ptr)
            val result = out.value ?: error("execute failed")
            try {
                val blob = ix_face_result_json(result)
                blob.ptr?.reinterpret<ByteVar>()?.toKString() ?: "{}"
            } finally {
                ix_face_result_release(result)
            }
        } finally {
            pins.forEach { it.unpin() }
        }
    }

    actual fun close(context: Long) {
        if (context != 0L) ix_face_destroy(context.asCtx())
    }

    private fun kotlinx.cinterop.MemScope.fill(
        request: ix_face_request,
        json: String,
        parts: Map<String, ByteArray>,
        pins: MutableList<Pinned<ByteArray>>,
    ) {
        request.struct_size = sizeOf<ix_face_request>().toUInt()
        val jsonBytes = json.encodeToByteArray()
        val jsonPin = jsonBytes.pin()
        pins += jsonPin
        request.json.ptr = jsonPin.addressOf(0).reinterpret()
        request.json.len = jsonBytes.size.toULong()
        if (parts.isEmpty()) {
            request.parts = null
            request.part_count = 0u
            return
        }
        val array = allocArray<ix_face_part>(parts.size)
        parts.entries.forEachIndexed { index, (name, data) ->
            val nameBytes = name.encodeToByteArray()
            val payload = if (data.isEmpty()) byteArrayOf(0) else data
            val namePin = nameBytes.pin()
            val dataPin = payload.pin()
            pins += namePin
            pins += dataPin
            array[index].name.ptr = namePin.addressOf(0).reinterpret()
            array[index].name.len = nameBytes.size.toULong()
            array[index].data.ptr = dataPin.addressOf(0).reinterpret()
            array[index].data.len = data.size.toULong()
        }
        request.parts = array
        request.part_count = parts.size.toULong()
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun Long.asCtx(): CPointer<ix_face_ctx> = interpretCPointer(nativeNullPtr + this)!!
