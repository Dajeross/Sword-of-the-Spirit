package com.example.game.render

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import android.graphics.Bitmap

/**
 * Generates crisp nearest-neighbor pixel-art ImageBitmaps from ASCII sprite matrices.
 */
object PixelSprites {

    private fun buildSprite(rows: List<String>, palette: Map<Char, Int>): ImageBitmap {
        val height = rows.size
        val width = rows.maxOf { it.length }
        val pixels = IntArray(width * height)
        for (y in 0 until height) {
            val row = rows[y]
            for (x in 0 until width) {
                val ch = if (x < row.length) row[x] else '.'
                pixels[y * width + x] = palette[ch] ?: 0x00000000
            }
        }
        val bmp = Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
        return bmp.asImageBitmap()
    }

    private val heroPalette = mapOf(
        '.' to 0x00000000,
        'K' to 0xFF0A0914.toInt(), // Deep outline
        'D' to 0xFF1F2247.toInt(), // Dark cloak
        'M' to 0xFF343A73.toInt(), // Mid cloak
        'L' to 0xFF535FA6.toInt(), // Cloak highlight
        'F' to 0xFF121024.toInt(), // Hood shadow face
        'E' to 0xFF2EF2FF.toInt(), // Glowing spirit eye
        'G' to 0xFFFFD147.toInt(), // Gold hilt / clasp
        'B' to 0xFF2D1E18.toInt(), // Boots / belt
        'C' to 0xFF7AF9FF.toInt(), // Spirit blade core
        'W' to 0xFFFFFFFF.toInt()  // Pure white glint
    )

    val heroIdle1: ImageBitmap by lazy {
        buildSprite(
            listOf(
                ".....KKKKK......",
                "....KLLLLLK.....",
                "...KLMFFMMLK....",
                "...KMFEEFFMK....",
                "...KMFMMMMK.....",
                "....KKGGKK......",
                "...KDMMMMMK.....",
                "..KDDMMGMMDDK...",
                "..KDDMMMMMDDK...",
                "..KDDMMBMMDK.C..",
                "..K.DMMBMMDKCWC.",
                "....KMMMMDK.CGK.",
                "....KDMDMDK..G..",
                "....KBK.KBK.....",
                "...KBBK.KBBK....",
                "...KKK...KKK...."
            ),
            heroPalette
        )
    }

    val heroRun1: ImageBitmap by lazy {
        buildSprite(
            listOf(
                ".....KKKKK......",
                "....KLLLLLK.....",
                "...KLMFFMMLK....",
                "...KMFEEFFMK....",
                "...KMFMMMMK.....",
                "....KKGGKK......",
                "..KDDMMMMMK.....",
                ".KDDDMMGMMDDK...",
                "KDD.DMMMMMDDK...",
                "KK..DMMBMMDK..C.",
                "....KMMBMMDKCWC.",
                "...KDMMMMDK.CGK.",
                "..KBBK..KDK..G..",
                "..KKK...KBBK....",
                "........KKK.....",
                "................"
            ),
            heroPalette
        )
    }

    val heroRun2: ImageBitmap by lazy {
        buildSprite(
            listOf(
                ".....KKKKK......",
                "....KLLLLLK.....",
                "...KLMFFMMLK....",
                "...KMFEEFFMK....",
                "...KMFMMMMK.....",
                "....KKGGKK......",
                "..KDDMMMMMK.....",
                ".KDDDMMGMMDDK...",
                "KDD.DMMMMMDK....",
                "KK..KMMBMMDK..C.",
                "....KMMBMMDKCWC.",
                "....KMMMMDK.CGK.",
                "....KDK.KBBK.G..",
                "...KBBK..KKK....",
                "...KKK..........",
                "................"
            ),
            heroPalette
        )
    }

    val heroJump: ImageBitmap by lazy {
        buildSprite(
            listOf(
                ".....KKKKK......",
                "....KLLLLLK.....",
                "...KLMFFMMLK....",
                "...KMFEEFFMK....",
                "...KMFMMMMK.....",
                "....KKGGKK...C..",
                "..KDDMMMMMK.CWC.",
                ".KDDDMMGMMDDKGK.",
                "KDD.DMMMMMDDKG..",
                "KK..KMMBMMDK....",
                "...KDMMBMMDK....",
                "..KBBK.KBBK.....",
                "..KKK...KKK.....",
                "................",
                "................",
                "................"
            ),
            heroPalette
        )
    }

    val heroSlash: ImageBitmap by lazy {
        buildSprite(
            listOf(
                ".....KKKKK......",
                "....KLLLLLK.....",
                "...KLMFFMMLK....",
                "...KMFEEFFMK....",
                "...KMFMMMMK.....",
                "....KKGGKK......",
                "..KDDMMMMMK.....",
                ".KDDDMMGMMDDKKKK",
                "KDD.DMMMMMDGGCCC",
                "KK..DMMBMMDK.WWW",
                "....KMMBMMDK.CCC",
                "....KDMMMMDK....",
                "...KBBK..KBBK...",
                "...KKK....KKK...",
                "................",
                "................"
            ),
            heroPalette
        )
    }

    private val shadowPalette = mapOf(
        '.' to 0x00000000,
        'K' to 0xFF0A0612.toInt(),
        'P' to 0xFF2B1347.toInt(),
        'V' to 0xFF4D217A.toInt(),
        'L' to 0xFF7A3BC2.toInt(),
        'R' to 0xFFFF2E55.toInt(),
        'Y' to 0xFFFFC247.toInt()
    )

    val shadowMonster1: ImageBitmap by lazy {
        buildSprite(
            listOf(
                "....KKKKKK......",
                "..KKPVVVVPKK....",
                ".KPVLLLLLLVPK...",
                ".KPVPPPPPPVP.K..",
                "KPVPPRKKRPPVK...",
                "KPVPPRYYRPPVK...",
                "KPVPPPPPPPPVK...",
                ".KPVVVPPVVVPK...",
                ".KPVKPVVPKVPK...",
                "KPK.KPVVPK.KPK..",
                "KK..KPKKPK..KK..",
                "....KK..KK......"
            ),
            shadowPalette
        )
    }

    val shadowMonster2: ImageBitmap by lazy {
        buildSprite(
            listOf(
                ".....KKKKKK.....",
                "...KKPVVVVPKK...",
                "..KPVLLLLLLVPK..",
                ".KPVPPPPPPPPVPK.",
                ".KPVPPRKKRPPPVK.",
                ".KPVPPRYYRPPPVK.",
                ".KPVPPPPPPPPPVK.",
                "..KPVVVPPVVVPK..",
                ".KPK.KPVVPK.KPK.",
                "KK...KPVVPK...KK",
                ".....KK..KK.....",
                "................"
            ),
            shadowPalette
        )
    }

    private val knightPalette = mapOf(
        '.' to 0x00000000,
        'K' to 0xFF0E0E18.toInt(),
        'S' to 0xFF8B99B8.toInt(), // Steel
        'H' to 0xFFD5E1FA.toInt(), // Highlight steel
        'D' to 0xFF4A536E.toInt(), // Dark armor
        'R' to 0xFFD9304C.toInt(), // Crimson plume
        'G' to 0xFFFFC947.toInt(), // Gold trim
        'V' to 0xFF141224.toInt(), // Visor slit
        'E' to 0xFFFF596D.toInt()  // Eye glow
    )

    val knight1: ImageBitmap by lazy {
        buildSprite(
            listOf(
                ".....KRRRK......",
                "....KRRRRRK.....",
                "....KHHHHHK.....",
                "...KHHSSSHHK....",
                "...KSVEEEVSK....",
                "...KSDDDDDSK....",
                "..KKSHHHHHSKK...",
                ".KGGSSSHHSSSGK..",
                ".KGSSSDDDSSSHHK.",
                ".KGSSDDDDSSSHK..",
                ".KGGSDDDDSSSHK..",
                "..KKSDSSSDSKK...",
                "....KSDKSDK.....",
                "...KDDK.KDDK....",
                "...KKK...KKK....",
                "................"
            ),
            knightPalette
        )
    }

    val knight2: ImageBitmap by lazy {
        buildSprite(
            listOf(
                ".....KRRRK......",
                "....KRRRRRK.....",
                "....KHHHHHK.....",
                "...KHHSSSHHK....",
                "...KSVEEEVSK....",
                "...KSDDDDDSK....",
                "..KKSHHHHHSKK...",
                ".KGGSSSHHSSSGK..",
                ".KGSSSDDDSSSHHK.",
                ".KGSSDDDDSSSHK..",
                ".KGGSDDDDSSSHK..",
                "..KKSDSSSDSKK...",
                "...KSDK..KSDK...",
                "..KDDK....KDDK..",
                "..KKK......KKK..",
                "................"
            ),
            knightPalette
        )
    }

    // Boss 1: Dusk Warden (20x20)
    val bossDuskWarden: ImageBitmap by lazy {
        val p = shadowPalette + mapOf(
            'C' to 0xFFFF4A9E.toInt(),
            'W' to 0xFFFFFFFF.toInt()
        )
        buildSprite(
            listOf(
                "..KK............KK..",
                ".KLVK..........KVLK.",
                ".KLVVK..KKKK..KVVLK.",
                "..KLVVKPVVVVPKVVLK..",
                "...KLVVLLLLLLVVLK...",
                "..KPVVPPPPPPPPVVPK..",
                ".KPVPPPRWKWRPPPPVPK.",
                ".KPVPPPRRRRRPPPPVPK.",
                "KPVVPPPCCCCCPPPVVPK.",
                "KPVVPPPPCCCPPPPVVPK.",
                "KPVVVPPPPPPPPPVVVPK.",
                ".KPVVVVPPPPPPVVVPK..",
                ".KPVKPVVVVVVVPKVPK..",
                "KPK.KPVVPKPVVPK.KPK.",
                "KK..KPVPK.KPVPK..KK.",
                "....KPPK...KPPK.....",
                "....KPK.....KPK.....",
                "....KK.......KK....."
            ),
            p
        )
    }

    // Boss 2: Thornplate Sentinel (20x20)
    val bossThornKnight: ImageBitmap by lazy {
        val p = knightPalette + mapOf(
            'M' to 0xFF3FD67A.toInt(),
            'T' to 0xFF1F6E43.toInt()
        )
        buildSprite(
            listOf(
                "...KK..KMMMK..KK....",
                "..KHHK.KMMMK.KHHK...",
                "..KSSKKHHHHHKKSSK...",
                "...KSHHHHHHHHHSK....",
                "...KSSVVEEEVVSSK....",
                "..KTTDDDDDDDDDTTK...",
                ".KGGSSHHHHHHHSSGGK..",
                "KGMMSSDDDDDDDSSMMGK.",
                "KGMMSSDDMMMDDSSMMGK.",
                "KGGSSSDDMMMDDSSSGGK.",
                ".KGSSSDDDDDDDSSSGK..",
                ".KGGSSSDDDDDSSSGGK..",
                "..KKSSSDSSSDSSSKK...",
                "....KSSDK.KDSSK.....",
                "...KDDDK...KDDDK....",
                "...KKKK.....KKKK...."
            ),
            p
        )
    }

    // Boss 3a: Pyre (Magma Twin)
    val bossPyre: ImageBitmap by lazy {
        val p = mapOf(
            '.' to 0x00000000,
            'K' to 0xFF1A0707.toInt(),
            'D' to 0xFF5E1616.toInt(),
            'R' to 0xFFB8251E.toInt(),
            'O' to 0xFFFF6D24.toInt(),
            'Y' to 0xFFFFD84D.toInt(),
            'W' to 0xFFFFFFFF.toInt()
        )
        buildSprite(
            listOf(
                "....KK......KK......",
                "...KOYK....KYOK.....",
                "..KROYYKKKKYYORK....",
                "..KRROOOOOOOORRK....",
                ".KDRRROWWWWORRRDK...",
                ".KDRROYKKKKYORRDK...",
                "KDDDRROYYYYORRRDDK..",
                "KDRROOOOOOOOOORRDK..",
                "KDRRROOYYYYOORRRDK..",
                ".KDRRROOOOOORRRDK...",
                "..KDDDRRRRRRDDDK....",
                "..KDRRKDDDDKRRDK....",
                ".KDRDK......KDRDK...",
                ".KKKK........KKKK..."
            ),
            p
        )
    }

    // Boss 3b: Ash (Obsidian Twin)
    val bossAsh: ImageBitmap by lazy {
        val p = mapOf(
            '.' to 0x00000000,
            'K' to 0xFF0A0612.toInt(),
            'D' to 0xFF281A3D.toInt(),
            'P' to 0xFF563285.toInt(),
            'M' to 0xFFC74DFF.toInt(),
            'C' to 0xFFFF88E8.toInt(),
            'W' to 0xFFFFFFFF.toInt()
        )
        buildSprite(
            listOf(
                "....KK......KK......",
                "...KMCK....KCMK.....",
                "..KPMCCKKKKCCMPK....",
                "..KPPMMMMMMMMPPK....",
                ".KDPPPMWWWWMPPPDK...",
                ".KDPPMCKKKKCMPPDK...",
                "KDDDPPMCCCCMPPPDDK..",
                "KDPPMMMMMMMMPPPPDK..",
                "KDPPPMMCCCCMMPPPDK..",
                ".KDPPPMMMMMMPPPDK...",
                "..KDDDPPPPPPDDDK....",
                "..KDPPKDDDDKPPDK....",
                ".KDPDK......KDPDK...",
                ".KKKK........KKKK..."
            ),
            p
        )
    }

    // Boss 4: Astral Archon (Cosmic Construct)
    val bossAstralArchon: ImageBitmap by lazy {
        val p = mapOf(
            '.' to 0x00000000,
            'K' to 0xFF0A1026.toInt(),
            'B' to 0xFF224285.toInt(),
            'C' to 0xFF2EF2FF.toInt(),
            'G' to 0xFFFFD147.toInt(),
            'W' to 0xFFFFFFFF.toInt(),
            'V' to 0xFF8C5EFF.toInt()
        )
        buildSprite(
            listOf(
                "........KKKK........",
                "......KKGGGGKK......",
                "....KKGBBBBBBGKK....",
                "..KKGBBCWWWWCBBGKK..",
                ".KGBBBCWCCCCWCBBBGK.",
                "KGBBBCWCCWWCCWCBBBGK",
                "KGBBBCWCWWWWCWCBBBGK",
                ".KGBBBCCWWWWCCBBBGK.",
                "..KVVGBBBBBBBBGVVK..",
                ".KVVV.KKGGGGKK.VVVK.",
                "KCCK....KGGK....KCCK",
                ".KK.....KCCK.....KK.",
                "........KWWK........",
                ".........KK........."
            ),
            p
        )
    }

    // Boss 5: Malakor, Lord of Eclipse (Multi-phase Final Boss)
    val bossMalakorPhase1: ImageBitmap by lazy {
        val p = mapOf(
            '.' to 0x00000000,
            'K' to 0xFF07050F.toInt(),
            'A' to 0xFF2B224A.toInt(),
            'S' to 0xFF5B4A8A.toInt(),
            'G' to 0xFFFFD147.toInt(),
            'R' to 0xFFFF2E55.toInt(),
            'C' to 0xFFAE7AFF.toInt(),
            'W' to 0xFFFFFFFF.toInt()
        )
        buildSprite(
            listOf(
                "..KK....KKKK....KK..",
                ".KGGK..KGGGGK..KGGK.",
                ".KSSKKKSSSSSSKKKSSK.",
                "..KSSAAAAAAAAAASSK..",
                "..KSAARWWKKWWRAASK..",
                "..KSAARRRKKRRRAASK..",
                ".KKSSAAAAAAAAAASSKK.",
                "KGGSSSSSSSSSSSSSSGGK",
                "KGAAASSSRRRRSSSAAAGK",
                "KGAAASSRWWWWRSAAAGK.",
                "KGGAAASSRRRRSSAAAGK.",
                ".KGAAAAASSSSAAAAAGK.",
                ".KKAAAAAAAAAAAAAAKK.",
                "..KAAAKKAAAAKKAAAK..",
                "..KAAK..KKKK..KAAK..",
                ".KSSK..........KSSK.",
                ".KKK............KKK."
            ),
            p
        )
    }

    val bossMalakorPhase2: ImageBitmap by lazy {
        val p = mapOf(
            '.' to 0x00000000,
            'K' to 0xFF090414.toInt(),
            'A' to 0xFF42156B.toInt(),
            'S' to 0xFF9136E8.toInt(),
            'G' to 0xFFFFD147.toInt(),
            'R' to 0xFFFF3864.toInt(),
            'C' to 0xFF2EF2FF.toInt(),
            'W' to 0xFFFFFFFF.toInt()
        )
        buildSprite(
            listOf(
                "KK......KKKK......KK",
                "KSCK...KGGGGK...KCSK",
                "KSSCK.KSSSSSSK.KCSSK",
                "KSSSCKKAAAAAACKCSSSK",
                ".KSSSAARWWWWRAASSSK.",
                ".KSSSAARRRRRRAASSSK.",
                "..KSSAAACCCCAAASSK..",
                "KCKSSAAWWWWWWAAASSKC",
                "KCCSSAAACCCCAAASSCCK",
                ".KKSSSAAAAAAAAASSKK.",
                "..KSSKAAAAAAAAKSSK..",
                "..KK..KAAKKAAK..KK..",
                "......KAK..KAK......",
                ".....KCK....KCK....."
            ),
            p
        )
    }

    // Collectibles (12x12)
    val spriteShard: ImageBitmap by lazy {
        val p = mapOf(
            '.' to 0x00000000,
            'K' to 0xFF0A1629.toInt(),
            'D' to 0xFF008B9E.toInt(),
            'C' to 0xFF2EF2FF.toInt(),
            'W' to 0xFFFFFFFF.toInt()
        )
        buildSprite(
            listOf(
                ".....KK.....",
                "....KCCK....",
                "...KCWWCK...",
                "..KCWCCWCK..",
                ".KCCWWWWCCK.",
                ".KDCCCCCCDK.",
                "..KDCCCCDK..",
                "...KDCCDK...",
                "....KDDK....",
                ".....KK....."
            ),
            p
        )
    }

    val spriteHeart: ImageBitmap by lazy {
        val p = mapOf(
            '.' to 0x00000000,
            'K' to 0xFF290610.toInt(),
            'D' to 0xFFA61434.toInt(),
            'R' to 0xFFFF385C.toInt(),
            'W' to 0xFFFFFFFF.toInt()
        )
        buildSprite(
            listOf(
                "..KKK..KKK..",
                ".KRRRK.KRRK.",
                "KRWWWRKRRRRK",
                "KRWWRRRRRRDK",
                "KRRRRRRRRDDK",
                ".KRRRRRRDDK.",
                "..KRRRRDDK..",
                "...KRRDDK...",
                "....KRDK....",
                ".....KK....."
            ),
            p
        )
    }

    val spritePowerWave: ImageBitmap by lazy {
        val p = mapOf(
            '.' to 0x00000000,
            'K' to 0xFF0F1024.toInt(),
            'G' to 0xFFFFD147.toInt(),
            'C' to 0xFF2EF2FF.toInt(),
            'W' to 0xFFFFFFFF.toInt()
        )
        buildSprite(
            listOf(
                ".....KK.....",
                "....KCCK....",
                "...KCWWCK...",
                "...KCWWCK...",
                "...KCWWCK...",
                "...KCCCCK...",
                "..KGGGGGGK..",
                "...KKGGKK...",
                "....KGGK....",
                ".....KK....."
            ),
            p
        )
    }

    val spritePowerFeather: ImageBitmap by lazy {
        val p = mapOf(
            '.' to 0x00000000,
            'K' to 0xFF141833.toInt(),
            'G' to 0xFFFFD147.toInt(),
            'B' to 0xFF8CEBFF.toInt(),
            'W' to 0xFFFFFFFF.toInt()
        )
        buildSprite(
            listOf(
                "......KKKK..",
                ".....KWWWWK.",
                "....KWWBBWWK",
                "...KWWBBWWK.",
                "..KWWBBWWK..",
                "..KWBBWWK...",
                ".KGGGGKK....",
                ".KGGKK......",
                ".KK.........",
                "............"
            ),
            p
        )
    }

    val spritePowerShield: ImageBitmap by lazy {
        val p = mapOf(
            '.' to 0x00000000,
            'K' to 0xFF0F1E2E.toInt(),
            'G' to 0xFFFFD147.toInt(),
            'E' to 0xFF47E68A.toInt(),
            'W' to 0xFFFFFFFF.toInt()
        )
        buildSprite(
            listOf(
                "..KKKKKKKK..",
                ".KGGGGGGGGK.",
                ".KGEWWWWEEK.",
                ".KGEWEEEEGK.",
                ".KGEWEEEEGK.",
                "..KGEEEEGK..",
                "...KGGGGK...",
                "....KGGK....",
                ".....KK.....",
                "............"
            ),
            p
        )
    }

    val spritePowerBoots: ImageBitmap by lazy {
        val p = mapOf(
            '.' to 0x00000000,
            'K' to 0xFF1D0D2E.toInt(),
            'V' to 0xFF9B6BFF.toInt(),
            'G' to 0xFFFFD147.toInt(),
            'W' to 0xFFFFFFFF.toInt()
        )
        buildSprite(
            listOf(
                "....KKKK....",
                "...KVVWWK...",
                "...KVVVVK...",
                "...KGGGGK...",
                "..KVVVVVK...",
                ".KVVVVVVGGK.",
                ".KGGGGGGGGK.",
                "..KKKKKKKK..",
                "............",
                "............"
            ),
            p
        )
    }
}
