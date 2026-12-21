package com.example.data

import com.example.model.BeverageCategory
import com.example.model.DrinkDeal
import com.example.model.VolumeUnit

object DealCodec {

    private const val FIELD_SEPARATOR = '|'
    private const val RECORD_SEPARATOR = '\n'

    fun encode(deals: List<DrinkDeal>): String {
        if (deals.isEmpty()) return ""
        return deals.joinToString(separator = RECORD_SEPARATOR.toString()) { deal ->
            listOf(
                escape(deal.id),
                escape(deal.name),
                deal.abvPercent.toString(),
                deal.containerCount.toString(),
                deal.volumePerContainer.toString(),
                deal.volumeUnit.name,
                deal.totalPrice.toString(),
                deal.category.name
            ).joinToString(separator = FIELD_SEPARATOR.toString())
        }
    }

    fun decode(raw: String?): List<DrinkDeal> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(RECORD_SEPARATOR).mapNotNull { line ->
            if (line.isBlank()) return@mapNotNull null
            val parts = line.split(FIELD_SEPARATOR)
            if (parts.size < 8) return@mapNotNull null
            val id = unescape(parts[0]).ifBlank { return@mapNotNull null }
            val name = unescape(parts[1])
            val abv = parts[2].toDoubleOrNull() ?: return@mapNotNull null
            val count = parts[3].toIntOrNull() ?: return@mapNotNull null
            val volume = parts[4].toDoubleOrNull() ?: return@mapNotNull null
            val unit = VolumeUnit.fromNameOrDefault(parts[5])
            val price = parts[6].toDoubleOrNull() ?: return@mapNotNull null
            val category = BeverageCategory.entries.firstOrNull { it.name == parts[7] }
                ?: BeverageCategory.BEER
            if (abv <= 0.0 || abv > 100.0 || count < 1 || volume <= 0.0 || price <= 0.0) {
                return@mapNotNull null
            }
            DrinkDeal(
                id = id,
                name = name,
                abvPercent = abv,
                containerCount = count,
                volumePerContainer = volume,
                volumeUnit = unit,
                totalPrice = price,
                category = category
            )
        }
    }

    private fun escape(value: String): String {
        val sb = StringBuilder(value.length)
        for (ch in value) {
            when (ch) {
                '%' -> sb.append("%25")
                '|' -> sb.append("%7C")
                '\n' -> sb.append("%0A")
                '\r' -> sb.append("%0D")
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun unescape(value: String): String {
        val sb = StringBuilder(value.length)
        var i = 0
        while (i < value.length) {
            if (value[i] == '%' && i + 2 < value.length) {
                when (value.substring(i, i + 3)) {
                    "%25" -> { sb.append('%'); i += 3; continue }
                    "%7C" -> { sb.append('|'); i += 3; continue }
                    "%0A" -> { sb.append('\n'); i += 3; continue }
                    "%0D" -> { sb.append('\r'); i += 3; continue }
                }
            }
            sb.append(value[i])
            i++
        }
        return sb.toString()
    }
}
