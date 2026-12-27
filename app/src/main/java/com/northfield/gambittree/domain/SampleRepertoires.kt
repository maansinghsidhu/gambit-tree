package com.northfield.gambittree.domain

object SampleRepertoires {
    val whiteRuyLopezPgn = """
        [Event "Ruy Lopez & Morphy Attack"]
        [ECO "C78"]
        [Opening "Ruy Lopez & Morphy Attack"]
        [Perspective "WHITE"]
        [Result "*"]

        1. e4 e5 2. Nf3 Nc6 3. Bb5 { [%cal Gb5c6,Ye4e5] Classic Spanish pressure on the e5 defender. }
        3... a6 (3... Nf6 { Berlin Defense — transpose or keep closed tension. }
        4. O-O Nxe4 5. Re1 Nd6 6. Nxe5 Be7 7. Bf1)
        4. Ba4 Nf6 5. O-O Be7 (5... b5 6. Bb3 Bc5 { Arkhangelsk active setup } 7. c3 d6 8. d4)
        6. Re1 b5 7. Bb3 d6 8. c3 O-O 9. h3! { Prevent Bg4 pin before expanding with d4. } *
    """.trimIndent()

    val blackSicilianNajdorfPgn = """
        [Event "Sicilian Najdorf Counterattack"]
        [ECO "B90"]
        [Opening "Sicilian Najdorf Counterattack"]
        [Perspective "BLACK"]
        [Result "*"]

        1. e4 c5 2. Nf3 d6 3. d4 cxd4 4. Nxd4 Nf6 5. Nc3 a6!
        { [%cal Ga6b5,Gc5d4] Deny b5 outpost and prepare queenside counterplay. }
        6. Be3 (6. Bg5 e6 7. f4 Qb6 { Poisoned Pawn novelty check } 8. Qd2 Qxb2)
        (6. Bc4 e6 7. Bb3 b5 8. O-O Be7)
        6... e5 7. Nb3 Be6 8. f3 Be7 9. Qd2 O-O *
    """.trimIndent()

    fun defaultBooks(): List<ParsedPgnBook> =
        PgnCodec.parsePgn(whiteRuyLopezPgn) + PgnCodec.parsePgn(blackSicilianNajdorfPgn)
}
