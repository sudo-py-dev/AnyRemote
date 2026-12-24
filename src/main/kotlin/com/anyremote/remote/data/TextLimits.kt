package com.anyremote.remote.data

/** Keeps whole Unicode code points, and looks at [limit] of them at most. */
internal fun String.limitCodePoints(limit: Int): String = if (length <= limit || codePointCount(0, length) <= limit) {
    this
} else {
    substring(0, offsetByCodePoints(0, limit))
}
