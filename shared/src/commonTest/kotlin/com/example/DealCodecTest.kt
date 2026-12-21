package com.example

import com.example.data.DealCodec
import com.example.model.BeverageCategory
import com.example.model.DrinkDeal
import com.example.model.VolumeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DealCodecTest {

    @Test
    fun encodeAndDecode_roundTripsDealsWithSpecialCharacters() {
        val deals = listOf(
            DrinkDeal(
                id = "id-1",
                name = "IPA | 100% Hoppy\nSpecial",
                abvPercent = 6.8,
                containerCount = 12,
                volumePerContainer = 12.0,
                volumeUnit = VolumeUnit.FL_OZ,
                totalPrice = 17.99,
                category = BeverageCategory.BEER
            ),
            DrinkDeal(
                id = "id-2",
                name = "",
                abvPercent = 45.0,
                containerCount = 1,
                volumePerContainer = 1.75,
                volumeUnit = VolumeUnit.L,
                totalPrice = 34.50,
                category = BeverageCategory.SPIRITS
            )
        )

        val encoded = DealCodec.encode(deals)
        val decoded = DealCodec.decode(encoded)
        assertEquals(deals, decoded)
    }

    @Test
    fun decode_handlesEmptyAndCorruptedLinesGracefully() {
        assertTrue(DealCodec.decode(null).isEmpty())
        assertTrue(DealCodec.decode("").isEmpty())
        assertTrue(DealCodec.decode("bad|line\n|||").isEmpty())

        val mixed = "bad_row\nvalid-id|House Wine|12.5|1|750.0|ML|9.99|WINE\ninvalid-abv|Zero|0.0|1|750.0|ML|9.99|WINE"
        val decoded = DealCodec.decode(mixed)
        assertEquals(1, decoded.size)
        assertEquals("House Wine", decoded.first().name)
        assertEquals(BeverageCategory.WINE, decoded.first().category)
    }
}
