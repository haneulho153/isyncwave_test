package com.imedisync.isyncwave.common.util

fun Collection<IntRange>.spreadIndices(): List<Int> {
    return if (isNotEmpty()) {
        map { r ->
            r.map { it }.filter { i -> i != r.last }.toMutableList()
        }.reduce { acc, mutableList ->
            acc.addAll(mutableList)
            acc
        }
    } else {
        listOf()
    }
}

fun IntRange.spreadIndices(): List<Int> {
    return map { it }.filter { i -> i != last }
}

fun IntRange.spreadToRanges(): List<IntRange> {
    return spreadIndices().map { it.toRange() }
}

fun Int.toRange(): IntRange {
    return IntRange(this, this + 1)
}