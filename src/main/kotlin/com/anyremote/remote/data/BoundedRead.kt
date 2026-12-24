package com.anyremote.remote.data

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream

/** Reads text from outside the app. Stops at [maxBytes], so a huge file cannot fill the memory. */
internal fun InputStream.readTextUpTo(maxBytes: Int): String {
    val text = ByteArrayOutputStream()
    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
    while (true) {
        val count = read(buffer)
        if (count < 0) return text.toByteArray().decodeToString()
        if (text.size() + count > maxBytes) throw IOException("Too big")
        text.write(buffer, 0, count)
    }
}
