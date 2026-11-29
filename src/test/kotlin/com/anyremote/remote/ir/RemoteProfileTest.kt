package com.anyremote.remote.ir

import com.anyremote.remote.data.BrandSearchIndex
import com.anyremote.remote.data.RemoteDatabase.Brand
import com.anyremote.remote.data.RemoteDatabase.DeviceType
import com.anyremote.remote.data.RemoteDatabase.RemoteProfile
import org.junit.Assert.*
import org.junit.Test

class RemoteProfileTest {
    @Test
    fun modelAndHebrewQueriesFindTheRightProfiles() {
        val devices =
            DeviceType(
                3,
                "AC",
                listOf(
                    Brand(
                        1,
                        "Tadiran · Gree",
                        "popular",
                        listOf("תדיראן", "תאדיראן"),
                        RemoteProfile.AirConditioner(AcProtocol.GREE),
                    ),
                    Brand(
                        2,
                        "Electra Classic INV 17",
                        "popular",
                        listOf("אלקטרה", "YKR-M/003E"),
                        RemoteProfile.AirConditioner(AcProtocol.ELECTRA),
                    ),
                    Brand(
                        3,
                        "Amcor ADR-853H",
                        "popular",
                        listOf("TAC-495"),
                        RemoteProfile.AirConditioner(AcProtocol.AMCOR),
                    ),
                    Brand(
                        4,
                        "Gree",
                        "popular",
                        listOf("גרי", "格力", "グリー"),
                        RemoteProfile.AirConditioner(AcProtocol.GREE),
                    ),
                ),
            )
        val index = BrandSearchIndex(devices)
        for ((query, id) in
            mapOf(
                "תַּדִירָאן" to 1,
                "תאדיראן" to 1,
                "תאדיראן gree" to 1,
                "tadiram" to 1,
                "tadiram gree" to 1,
                "tadrian" to 1,
                "tadira" to 1,
                "格力" to 4,
                "グリー" to 4,
                "אלקטרה 17" to 2,
                "003e ykr" to 2,
                "tac 495" to 3,
                "גרי" to 4,
            )) {
            assertTrue(query, index.search(query).any { it.id == id })
        }
        assertEquals(setOf(1, 4), index.search("Gree").map { it.id }.toSet())
        assertTrue(index.search("32S327").isEmpty())
        assertTrue(index.search("אלקטרה 18").isEmpty())
        assertTrue(index.search("tadiram gree 18").isEmpty())
    }

    @Test
    fun cachedSearchPreservesRankingAcrossQueries() {
        val index =
            BrandSearchIndex(
                DeviceType(
                    1,
                    "TV",
                    listOf(
                        Brand(1, "Vizio Alpha", "normal"),
                        Brand(2, "Vizio Beta", "popular"),
                        Brand(3, "Vizio", "normal"),
                        Brand(
                            4,
                            "Vízio V5",
                            "normal",
                            listOf("V-5"),
                            RemoteProfile.Buttons(
                                ModelCommands(0, 255, mapOf(RemoteKey.POWER to 1)),
                                RemoteKey.POWER,
                            ),
                        ),
                    ),
                )
            )

        assertEquals(listOf(3, 1, 2, 4), index.search(" ").map { it.id })
        assertEquals(listOf(3, 4, 2, 1), index.search("vizio").map { it.id })
        assertEquals(listOf(4), index.search("V-5").map { it.id })
        assertTrue(index.search("…").isEmpty())
        assertEquals(listOf(3, 4, 2, 1), index.search("vizio").map { it.id })
    }

    @Test
    fun searchRanksNamesAliasesAndModelNumbersAcrossBrands() {
        val index =
            BrandSearchIndex(
                DeviceType(
                    1,
                    "TV",
                    listOf(
                        Brand(1, "Samsung", "popular", listOf("三星", "סמסונג")),
                        Brand(2, "Samsung QN-90D", "normal", listOf("三星", "סמסונג")),
                        Brand(3, "Samsung QN-90B", "popular", listOf("三星")),
                        Brand(4, "Panasonic TX-55", "normal", listOf("パナソニック")),
                        Brand(5, "Panasonic TX-554", "popular"),
                        Brand(6, "Westinghouse", "normal"),
                        Brand(7, "Samsung QN-90DX", "popular"),
                    ),
                )
            )

        assertEquals(listOf(1, 3, 2), index.search("三星").map { it.id })
        assertEquals(listOf(2), index.search("סמסונג QN90D").map { it.id })
        assertEquals(listOf(2, 7), index.search("qn-90d samsnug").map { it.id })
        assertEquals(listOf(2, 7), index.search("ＳＡＭＳＵＮＧ ＱＮ９０Ｄ").map { it.id })
        assertEquals(listOf(2, 7), index.search("QN90D").map { it.id })
        assertEquals(4, index.search("Panasonic TX 55").first().id)
        assertEquals(listOf(4), index.search("パナソニック 55").map { it.id })
        assertEquals(listOf(6), index.search("westnghous").map { it.id })
        assertTrue(index.search("Samsung QN99D").isEmpty())
        assertTrue(index.search("panasonic 54").isEmpty())
    }

    private fun bytes(pulses: IntArray, count: Int, isOne: (Int) -> Boolean) =
        List(count) { byte ->
            (0..7).sumOf { bit -> if (isOne(2 + 16 * byte + 2 * bit)) 1 shl bit else 0 }
        }

    @Test
    fun electraDefaultAndAmcorRepeatedFrames() {
        val electra = AcState().toPulses(AcProtocol.ELECTRA)
        assertEquals(
            listOf(0xc3, 0x80, 0xe0, 0, 0xa0, 0, 0x20, 0, 0, 0x20, 0, 8, 0x0b),
            bytes(electra, 13) { electra[it + 1] == 1647 },
        )
        val amcor = AcState().toPulses(AcProtocol.AMCOR)
        assertEquals(
            listOf(1, 0x41, 0x30, 0, 0, 0x30, 0, 12),
            bytes(amcor, 8) { amcor[it] == 1500 },
        )
        assertArrayEquals(amcor.copyOfRange(0, 132), amcor.copyOfRange(132, 264))
    }

    @Test
    fun tclPowerUsesCapturedExtendedAddress() {
        val commands = ModelCommands(0xea, 0xc7, mapOf(RemoteKey.POWER to 0x17))
        val power = commands.pulses(RemoteKey.POWER)
        assertEquals(listOf(0xea, 0xc7, 0x17, 0xe8), bytes(power, 4) { power[it + 1] == 1690 })
        assertTrue(commands.pulses(RemoteKey.DIGIT_0).isEmpty())
    }

    @Test
    fun samsungPowerRepeatsTheAddressAndUsesSamsungTimings() {
        val commands =
            ModelCommands(0x07, 0x07, mapOf(RemoteKey.POWER to 0x02), ButtonProtocol.SAMSUNG32)
        val power = commands.pulses(RemoteKey.POWER)

        assertEquals(68, power.size)
        assertArrayEquals(intArrayOf(4500, 4500), power.copyOfRange(0, 2))
        assertArrayEquals(intArrayOf(550, 46000), power.copyOfRange(66, 68))
        for (bit in 0 until 32) {
            assertEquals(550, power[2 + bit * 2])
            assertTrue(power[3 + bit * 2] in listOf(550, 1650))
        }
        assertEquals(listOf(0x07, 0x07, 0x02, 0xfd), bytes(power, 4) { power[it + 1] == 1650 })
        assertTrue(commands.pulses(RemoteKey.MUTE).isEmpty())
    }
}
