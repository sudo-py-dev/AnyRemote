package com.anyremote.remote.data

import java.text.Collator
import java.text.Normalizer
import java.util.Locale

private val accents = Regex("\\p{M}+")
private val separators = Regex("[^\\p{L}\\p{N}]+")
private val whitespace = Regex("\\s+")

private fun words(text: String): List<String> = separators
    .split(Normalizer.normalize(text.lowercase(), Normalizer.Form.NFKD).replace(accents, ""))
    .filter(String::isNotEmpty)

internal const val MAX_BRAND_QUERY_LENGTH = 80

private enum class TermMatch {
    WORD,
    PREFIX,
    SUBSTRING
}

internal class BrandSearchIndex(device: DeviceType) {
    private class Field(val words: List<String>) {
        val compact = words.joinToString("")
        val wordSet = words.toSet()

        // A model may be typed with or without its punctuation, e.g. YKR-M/003E or YKRM003E.
        private val boundaries = words.runningFold(0) { offset, word -> offset + word.length }
        val wordStarts = boundaries.dropLast(1)
        private val wordEnds = boundaries.drop(1).toSet()

        fun containsWholeTerm(term: String) = wordStarts.any { start ->
            start + term.length in wordEnds && compact.startsWith(term, start)
        }
    }

    private class Entry(val brand: Brand) {
        val fields = (listOf(brand.nameEn) + brand.aliases).map { Field(words(it)) }
        val typoWords = fields.flatMap { it.words }.filter { it.all(Char::isLetter) }.toSet()

        fun match(term: String): TermMatch? = when {
            fields.any { term in it.wordSet } -> TermMatch.WORD

            term.all(Char::isDigit) -> null

            fields.any { it.containsWholeTerm(term) } -> TermMatch.WORD

            fields.any { field ->
                field.wordStarts.any { field.compact.startsWith(term, it) }
            } -> TermMatch.PREFIX

            term.length >= 3 && term.none(Char::isDigit) && fields.any { term in it.compact } ->
                TermMatch.SUBSTRING

            else -> null
        }
    }

    private data class Candidate(val entry: Entry, val missing: List<String>, val penalty: Int)

    private data class Result(val entry: Entry, val fullMatch: Boolean, val edits: Int, val termPenalty: Int)

    val alphabetical = device.brands.sortedWith(compareBy(Collator.getInstance(Locale.ROOT)) { it.nameEn })
    private val entries = alphabetical.map(::Entry)
    private val resultOrder =
        compareBy<Result> { it.edits }
            .thenByDescending { it.fullMatch }
            .thenBy { it.termPenalty }
            .thenByDescending { it.entry.brand.profile != null }
            .thenByDescending { it.entry.brand.category == "popular" }

    fun search(input: String): List<Brand> {
        val query = input.limitCodePoints(MAX_BRAND_QUERY_LENGTH).trim()
        if (query.isEmpty()) return alphabetical

        val terms =
            query.split(whitespace).map { words(it).joinToString("") }.filter(String::isNotEmpty)
        if (terms.isEmpty()) return emptyList()
        val fullQuery = terms.joinToString("")
        val matches = entries.map { entry ->
            val termMatches = terms.map(entry::match)
            val missing = terms.filterIndexed { index, _ -> termMatches[index] == null }
            val penalty = termMatches.filterNotNull().sumOf { it.ordinal }
            Candidate(entry, missing, penalty)
        }
        val direct = matches.mapNotNull { (entry, missing, penalty) ->
            val fullMatch = entry.fields.any { it.compact == fullQuery }
            if (!fullMatch && missing.isNotEmpty()) return@mapNotNull null
            Result(entry, fullMatch, 0, penalty)
        }
        if (direct.isNotEmpty()) return direct.sortedWith(resultOrder).map { it.entry.brand }

        val distances = mutableMapOf<Pair<String, String>, Int>()
        val near = matches.mapNotNull { (entry, missing, penalty) ->
            val term = missing.singleOrNull() ?: return@mapNotNull null
            if (term.length < 4 || !term.all(Char::isLetter)) return@mapNotNull null
            val maxEdits = if (term.length >= 8) 2 else 1
            val edits =
                entry.typoWords.minOfOrNull { word ->
                    distances.getOrPut(term to word) { editDistance(term, word, maxEdits) }
                } ?: return@mapNotNull null
            Result(entry, false, edits, penalty).takeIf { edits <= maxEdits }
        }
        return near.sortedWith(resultOrder).map { it.entry.brand }
    }
}

/** Counts edits like a person's typos: a swapped pair of letters is one edit, not two. */
private fun editDistance(query: String, word: String, limit: Int): Int {
    if (kotlin.math.abs(query.length - word.length) > limit) return limit + 1

    val rows = Array(query.length + 1) { IntArray(word.length + 1) }
    for (row in 0..query.length) rows[row][0] = row
    for (col in 0..word.length) rows[0][col] = col
    for (row in 1..query.length) {
        for (col in 1..word.length) {
            val cost = if (query[row - 1] == word[col - 1]) 0 else 1
            val edited =
                minOf(rows[row][col - 1] + 1, rows[row - 1][col] + 1, rows[row - 1][col - 1] + cost)
            val swapped =
                row > 1 && col > 1 && query[row - 1] == word[col - 2] && query[row - 2] == word[col - 1]
            rows[row][col] = if (swapped) minOf(edited, rows[row - 2][col - 2] + 1) else edited
        }
    }
    return rows[query.length][word.length]
}
