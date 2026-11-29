package com.anyremote.remote.data

import com.anyremote.remote.data.RemoteDatabase.Brand
import com.anyremote.remote.data.RemoteDatabase.DeviceType
import com.anyremote.remote.util.limitCodePoints
import java.text.Normalizer

private val accents = Regex("\\p{M}+")
private val separators = Regex("[^\\p{L}\\p{N}]+")
private val whitespace = Regex("\\s+")

private fun foldText(text: String) =
    Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD).replace(accents, "")

private fun normalized(text: String) = foldText(text).replace(separators, "")

internal const val MAX_BRAND_QUERY_LENGTH = 80

internal class BrandSearchIndex(device: DeviceType) {
    private data class Entry(
        val brand: Brand,
        val name: String,
        val aliases: List<String>,
        val words: Set<String>,
    ) {
        fun matches(term: String) = name.contains(term) || aliases.any { it.contains(term) }
    }

    val alphabetical = device.brands.sortedBy { it.nameEn.lowercase() }
    private val entries = alphabetical.map { brand ->
        val words =
            (listOf(brand.nameEn) + brand.aliases)
                .flatMap { separators.split(foldText(it)) }
                .filter { it.length >= 3 && it.all(Char::isLetter) }
                .toSet()
        Entry(brand, normalized(brand.nameEn), brand.aliases.map(::normalized), words)
    }

    fun search(input: String): List<Brand> {
        val query = input.limitCodePoints(MAX_BRAND_QUERY_LENGTH).trim()
        if (query.isEmpty()) return alphabetical
        val terms = query.split(whitespace).map(::normalized).filter { it.isNotEmpty() }
        if (terms.isEmpty()) return emptyList()
        val exactName = terms.joinToString("")
        val exact =
            entries
                .mapNotNull { entry ->
                    if (!terms.all(entry::matches)) return@mapNotNull null
                    val (brand, name) = entry
                    val rank =
                        when {
                            brand.profile != null && name == exactName -> 0
                            brand.profile != null -> 1
                            name == exactName -> 2
                            name.startsWith(terms.first()) -> 3
                            else -> 4
                        }
                    brand to rank
                }
                .sortedWith(
                    compareBy<Pair<Brand, Int>> { it.second }
                        .thenByDescending { it.first.category == "popular" }
                )
                .map { it.first }
        if (exact.isNotEmpty()) return exact

        // Allow one mistyped brand word while keeping any model terms exact.
        return entries
            .filter { entry ->
                val missing = terms.filterNot(entry::matches).singleOrNull() ?: return@filter false
                missing.length >= 4 &&
                    missing.all(Char::isLetter) &&
                    entry.words.any { word -> isOneEditAway(missing, word) }
            }
            .sortedWith(
                compareByDescending<Entry> { it.brand.profile != null }
                    .thenByDescending { it.brand.category == "popular" }
            )
            .map { it.brand }
    }
}

private fun isOneEditAway(first: String, second: String): Boolean {
    val shorter = if (first.length <= second.length) first else second
    val longer = if (first.length <= second.length) second else first
    val extra = longer.length - shorter.length
    if (extra > 1) return false

    val mismatch = shorter.indices.firstOrNull { shorter[it] != longer[it] } ?: return extra == 1
    if (extra == 1)
        return shorter.regionMatches(mismatch, longer, mismatch + 1, shorter.length - mismatch)

    val next = mismatch + 1
    if (shorter.regionMatches(next, longer, next, shorter.length - next)) return true
    return next < shorter.length &&
        shorter[mismatch] == longer[next] &&
        shorter[next] == longer[mismatch] &&
        shorter.regionMatches(next + 1, longer, next + 1, shorter.length - next - 1)
}
