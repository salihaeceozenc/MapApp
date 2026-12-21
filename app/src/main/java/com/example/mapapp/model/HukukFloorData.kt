package com.example.mapapp.model
import kotlin.math.hypot

object HukukFloorData {
    const val IMAGE_WIDTH = 2000f
    const val IMAGE_HEIGHT = 1413f

    const val MIN_X = 127246.60f
    const val MAX_X = 147037.04f

    const val MIN_Y = -51946.46f
    const val MAX_Y = -38189.90f

    val basementNodes: List<MapNode> = listOf(
        // FACILITY
        MapNode(
            id = "B_KANTIN",
            nameTr = "Kantin",
            nameEn = "Canteen",
            floor = -1,
            rawX = 133471.215f,
            rawY = -44968.8856f,
            type = NodeType.FACILITY
        ),
        MapNode(
            id = "B_SOL_ERKEK_WC",
            nameTr = "Erkek WC(Sol)",
            nameEn = "WC",
            floor = -1,
            rawX = 133482.0277f,
            rawY = -44311.3678f,
            type = NodeType.FACILITY
        ),
        MapNode(
            id = "B_SOL_KADIN_WC",
            nameTr = "Kadın WC(Sol)",
            nameEn = "WC",
            floor = -1,
            rawX = 133366.4691f,
            rawY = -43907.7662f,
            type = NodeType.FACILITY
        ),
        MapNode(
            id = "B_SAG_ERKEK_WC",
            nameTr = "Erkek WC(Sağ)",
            nameEn = "WC",
            floor = -1,
            rawX = 138411.1832f,
            rawY = -44313.0197f,
            type = NodeType.FACILITY
        ),
        MapNode(
            id = "B_SAG_KADIN_WC",
            nameTr = "Kadın WC(Sağ)",
            nameEn = "WC",
            floor = -1,
            rawX = 138519.1656f,
            rawY = -43925.1146f,
            type = NodeType.FACILITY
        ),
        // RESTRICTED
        MapNode(
            id = "B_ELEK_ODA1",
            nameTr = "Elektrik Odası",
            nameEn = "Electric Room",
            floor = -1,
            rawX = 132975.0364f,
            rawY = -44037.2523f,
            type = NodeType.RESTRICTED
        ),
        MapNode(
            id = "B_MUTFAK_DEPO",
            nameTr = "Mutfak Deposu",
            nameEn = "Kitchen Storage",
            floor = -1,
            rawX = 133103.1846f,
            rawY = -44438.6667f,
            type = NodeType.RESTRICTED
        ),
        MapNode(
            id = "B_KAZAN_DAİRESİ",
            nameTr = "Kazan Dairesi",
            nameEn = "Boiler Room",
            floor = -1,
            rawX = 133149.0036f,
            rawY = -43156.1180f,
            type = NodeType.RESTRICTED
        ),
        MapNode(
            id = "B_ELEK_ODA2",
            nameTr = "Elektrik Odası 2",
            nameEn = "Electric Room 2",
            floor = -1,
            rawX = 133870.3270f,
            rawY = -44535.9824f,
            type = NodeType.RESTRICTED
        ),
        MapNode(
            id = "B_ELEK_ODA3",
            nameTr = "Elektrik Odası 3",
            nameEn = "Electric Room 3",
            floor = -1,
            rawX = 138017.3307f,
            rawY = -44535.8080f,
            type = NodeType.RESTRICTED
        ),
        MapNode(
            id = "B_KLPODA_DEPO",
            nameTr = "Kulüp Odası Depo",
            nameEn = "Club Room Storage",
            floor = -1,
            rawX = 138215.2400f,
            rawY = -45014.5876f,
            type = NodeType.RESTRICTED
        ),
        MapNode(
            id = "B_HIZMETLI_ODA",
            nameTr = "Hizmetli Odası",
            nameEn = "Administrative Management and Staff Rooms",
            floor = -1,
            rawX = 138077.8670f,
            rawY = -45500.5805f,
            type = NodeType.RESTRICTED
        ),
        MapNode(
            id = "B_IDARIAMIR_ODA",
            nameTr = "İdari Amir Odası",
            nameEn = "Administrative Manager Rooms",
            floor = -1,
            rawX = 138284.0136f,
            rawY = -45769.5576f,
            type = NodeType.RESTRICTED
        ),
        MapNode(
            id = "B_ELEK_ODA4",
            nameTr = "Elektrik Odası 4",
            nameEn = "Electric Room 4",
            floor = -1,
            rawX = 137584.1613f,
            rawY = -44765.1725f,
            type = NodeType.RESTRICTED
        ),
        //CONNECTOR
        MapNode(
            id = "B_SOLKOR_MERD",
            nameTr = "Merdiven(Sol)",
            nameEn = "Stairs",
            floor = -1,
            rawX = 132928.8807f,
            rawY = -42808.6733f,
            type = NodeType.CONNECTOR
        ),
        MapNode(
            id = "B_SAGKOR_MERD",
            nameTr = "Merdiven(Sağ)",
            nameEn = "Stairs",
            floor = -1,
            rawX = 138909.8161f,
            rawY = -43648.9376f,
            type = NodeType.CONNECTOR
        ),
        MapNode(
            id = "B_SOL_ASAN",
            nameTr = "Asansör(Sol)",
            nameEn = "Elevator",
            floor = -1,
            rawX = 134237.612f,
            rawY = -44464.612f,
            type = NodeType.CONNECTOR
        ),
        MapNode(
            id = "B_SAG_ASAN",
            nameTr = "Asansör(Sağ)",
            nameEn = "Elevator",
            floor = -1,
            rawX = 137652.044f,
            rawY = -44464.547f,
            type = NodeType.CONNECTOR
        ),
        MapNode(
            id = "B_ORTASOLKOR_MERD",
            nameTr = "Merdiven(Orta-Sol)",
            nameEn = "Stairs",
            floor = -1,
            rawX = 134484.4550f,
            rawY = -44418.8349f,
            type = NodeType.CONNECTOR
        ),
        MapNode(
            id = "B_ORTASAGKOR_MERD",
            nameTr = "Merdiven(Orta-Sağ)",
            nameEn = "Stairs",
            floor = -1,
            rawX = 137405.4653f,
            rawY = -44418.8663f,
            type = NodeType.CONNECTOR
        ),
        //ROOMS
        MapNode(
            id = "B_BLGSYR_LAB1",
            nameTr = "Bilgisayar Laboratuvarı",
            nameEn = "Computer Lab",
            floor = -1,
            rawX = 132657.4542f,
            rawY = -43075.9190f,
            type = NodeType.ROOM
        ),
        MapNode(
            id = "B_BLGSYR_LAB2",
            nameTr = "Bilgisayar Laboratuvarı 2",
            nameEn = "Computer Lab 2",
            floor = -1,
            rawX = 132720.2614f,
            rawY = -43263.8881f,
            type = NodeType.ROOM
        ),
        MapNode(
            id = "B_BLMKRG_KLB",
            nameTr = "Bilimkurgu Kulübü",
            nameEn = "Science Fiction Club",
            floor = -1,
            rawX = 133106.3271f,
            rawY = -42943.3052f,
            type = NodeType.ROOM
        ),
        MapNode(
            id = "B_OGRBRL_KLB",
            nameTr = "Öğrenci Birliği Kulübü",
            nameEn = "Student Union Club",
            floor = -1,
            rawX = 135310.0839f,
            rawY = -44313.0074f,
            type = NodeType.ROOM
        ),
        MapNode(
            id = "B_GNCYTR_KLB",
            nameTr = "Genç Yatırımcılar Kulübü",
            nameEn = "Young Investors Club",
            floor = -1,
            rawX = 135513.2985f,
            rawY = -44295.3446f,
            type = NodeType.ROOM
        ),
        MapNode(
            id = "B_EDBYT_KLB",
            nameTr = "Edebiyat Kulübü",
            nameEn = "Literature Club",
            floor = -1,
            rawX = 136367.8858f,
            rawY = -44301.7188f,
            type = NodeType.ROOM
        ),
        MapNode(
            id = "B_FOTOKOPİ_ODASI",
            nameTr = "Fotokopi Odası",
            nameEn = "Photocopy Room",
            floor = -1,
            rawX = 136909.6095f,
            rawY = -44344.0071f,
            type = NodeType.ROOM
        ),
        MapNode(
            id = "B_GZLSNT_KLB",
            nameTr = "Güzel Sanatlar Kulübü",
            nameEn = "Fine Arts Club",
            floor = -1,
            rawX = 135329.2273f,
            rawY = -44629.4645f,
            type = NodeType.ROOM
        ),
        MapNode(
            id = "B_DNS_KLB",
            nameTr = "Dans Kulübü",
            nameEn = "Dance Club",
            floor = -1,
            rawX = 135541.2773f,
            rawY = -44616.2175f,
            type = NodeType.ROOM
        ),
        MapNode(
            id = "B_SPR_KLB",
            nameTr = "Spor Kulübü",
            nameEn = "Sports Club",
            floor = -1,
            rawX = 136349.6279f,
            rawY = -44615.4148f,
            type = NodeType.ROOM
        ),
        MapNode(
            id = "B_ULRSILSK_KLB",
            nameTr = "Uluslararası İlişkiler Kulübü",
            nameEn = "International Relations Club",
            floor = -1,
            rawX = 136548.791f,
            rawY = -44602.023f,
            type = NodeType.ROOM
        ),
        MapNode(
            id = "B_FTRFÇLK_KLB",
            nameTr = "Fotoğrafçılık Kulübü",
            nameEn = "Photography Club",
            floor = -1,
            rawX = 138403.8750f,
            rawY = -45592.0160f,
            type = NodeType.ROOM
        ),
        MapNode(
            id = "B_HUK_KLB",
            nameTr = "Hukuk Kulübü",
            nameEn = "Law Club",
            floor = -1,
            rawX = 138467.8469f,
            rawY = -45422.7544f,
            type = NodeType.ROOM
        ),
        MapNode(
            id = "B_SYLDYNDST_KLB",
            nameTr = "Sosyal Dayanışma ve Destek Kulübü",
            nameEn = "Social Solidarity and Support Club",
            floor = -1,
            rawX = 138594.9036f,
            rawY = -45027.1492f,
            type = NodeType.ROOM
        ),
        MapNode(
            id = "B_ADK",
            nameTr = "ADK",
            nameEn = "ADK",
            floor = -1,
            rawX = 138727.6837f,
            rawY = -44628.1675f,
            type = NodeType.ROOM
        ),
        MapNode(
            id = "B_DNS_SALON",
            nameTr = "Dans Salonu",
            nameEn = "Dance Hall",
            floor = -1,
            rawX = 138981.7593f,
            rawY = -43875.6776f,
            type = NodeType.ROOM
        ),
        MapNode(
            id = "B_TYTR_KLB",
            nameTr = "Tiyatro Kulübü",
            nameEn = "Theater Club",
            floor = -1,
            rawX = 138564.2612f,
            rawY = -43746.2690f,
            type = NodeType.ROOM
        ),
        //CORRIDOR burda kaldım
        MapNode(
            id = "B_SOL_KORIDOR_BASI",
            nameTr = "Sol Koridor Başı",
            nameEn = "Left Corridor Start",
            floor = -1,
            rawX = 132945.084f,
            rawY = -42869.410f,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "B_SOL_KORIDOR_2",
            nameTr = "Sol Koridor 2",
            nameEn = "Left Corridor 2",
            floor = -1,
            rawX = 132987.138f,
            rawY = -43019.890f,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "B_SOL_KORIDOR_3",
            nameTr = "Sol Koridor 3 (B01-B03 Önü)",
            nameEn = "Left Corridor 3",
            floor = -1,
            rawX = 133029.225f,
            rawY = -43170.365f,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "B_SOL_KORIDOR_4",
            nameTr = "Sol Koridor 4",
            nameEn = "Left Corridor 4",
            floor = -1,
            rawX = 133239.592f,
            rawY = -43922.754f,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "B_SOL_KORIDOR_5",
            nameTr = "Sol Koridor 5 (WC - B05 Önü)",
            nameEn = "Left Corridor 5",
            floor = -1,
            rawX = 133357.409f,
            rawY = -44344.079f,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "B_SOL_ANA_KAVSAK",
            nameTr = "Sol Ana Kavşak (B10 Koridor)",
            nameEn = "Left Main Junction",
            floor = -1,
            rawX = 133486.3816f,
            rawY = -44803.9524f,
            type = NodeType.CORRIDOR
        ),MapNode(
            id = "B_ORTA_KORIDOR_1",
            nameTr = "Orta Koridor 1",
            nameEn = "Middle Corridor 1",
            floor = -1,
            rawX = 133901.655f,
            rawY = -44692.947f,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "B_ORTA_KORIDOR_2",
            nameTr = "Orta Koridor 2 (M2 Merdiven Önü)",
            nameEn = "Middle Corridor 2",
            floor = -1,
            rawX = 134267.933f,
            rawY = -44612.830f,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "B_ORTA_KORIDOR_3",
            nameTr = "Orta Koridor 3",
            nameEn = "Middle Corridor 3",
            floor = -1,
            rawX = 134513.907f,
            rawY = -44568.191f,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "B_ORTA_KORIDOR_4",
            nameTr = "Orta Koridor 4 (B16 - Öğrenci Birliği Önü)",
            nameEn = "Middle Corridor 4",
            floor = -1,
            rawX = 135327.822f,
            rawY = -44471.647f,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "B_ORTA_KORIDOR_5",
            nameTr = "Orta Koridor 5 (B17 - Genç Yatırımcılar Önü)",
            nameEn = "Middle Corridor 5",
            floor = -1,
            rawX = 135541.200f,
            rawY = -44459.081f,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "B_ORTA_KORIDOR_6",
            nameTr = "Orta Koridor 6 (B19 - B15 Önü)",
            nameEn = "Middle Corridor 6",
            floor = -1,
            rawX = 136382.212f,
            rawY = -44460.717f,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "B_ORTA_KORIDOR_7",
            nameTr = "Orta Koridor 7 (M3 Merdiven Solu)",
            nameEn = "Middle Corridor 7",
            floor = -1,
            rawX = 136880.575f,
            rawY = -44500.184f,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "B_ORTA_KORIDOR_8",
            nameTr = "Orta Koridor 8 (M3 Merdiven Önü)",
            nameEn = "Middle Corridor 8",
            floor = -1,
            rawX = 137078.016f,
            rawY = -44523.813f,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "B_ORTA_KORIDOR_9",
            nameTr = "Orta Koridor 9",
            nameEn = "Middle Corridor 9",
            floor = -1,
            rawX = 137591.139f,
            rawY = -44606.875f,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "B_ORTA_KORIDOR_10",
            nameTr = "Orta Koridor 10 ",
            nameEn = "Middle Corridor 10",
            floor = -1,
            rawX = 137988.115f,
            rawY = -44692.947f,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "B_SAG_ANA_KAVSAK",
            nameTr = "Sağ Ana Kavşak ",
            nameEn = "Right Main Junction",
            floor = -1,
            rawX = 138525.520f,
            rawY = -44829.973f,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "B_SAG_UST_KORIDOR_1",
            nameTr = "Sağ Üst Koridor 1 (Merdiven Önü)",
            nameEn = "Right Upper Corridor 1",
            floor = -1,
            rawX = 138883.126f,
            rawY = -43730.387f,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "B_SAG_UST_KORIDOR_2",
            nameTr = "Sağ Üst Koridor 2 (B22 Dans Salonu Önü)",
            nameEn = "Right Upper Corridor 2",
            floor = -1,
            rawX = 138844.508f,
            rawY = -43849.315f,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "B_SAG_UST_KORIDOR_3",
            nameTr = "Sağ Üst Koridor 3",
            nameEn = "Right Upper Corridor 3",
            floor = -1,
            rawX = 138796.171f,
            rawY = -43997.894f,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "B_SAG_UST_KORIDOR_4",
            nameTr = "Sağ Üst Koridor 4 (B26 Önü)",
            nameEn = "Right Upper Corridor 4",
            floor = -1,
            rawX = 138680.187f,
            rawY = -44354.485f,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "B_SAG_ALT_KORIDOR_1",
            nameTr = "Sağ Alt Koridor 1 (B28-A Önü)",
            nameEn = "Right Lower Corridor 1",
            floor = -1,
            rawX = 138467.561f,
            rawY = -45008.302f,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "B_SAG_ALT_KORIDOR_2",
            nameTr = "Sağ Alt Koridor 2 (B28-A Sosyal Destek)",
            nameEn = "Right Lower Corridor 2",
            floor = -1,
            rawX = 138448.220f,
            rawY = -45067.733f,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "B_SAG_ALT_KORIDOR_3",
            nameTr = "Sağ Alt Koridor 3 (B28 Hukuk Kulübü Önü)",
            nameEn = "Right Lower Corridor 3",
            floor = -1,
            rawX = 138341.891f,
            rawY = -45394.608f,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "B_SAG_ALT_KORIDOR_4",
            nameTr = "Sağ Alt Koridor 4",
            nameEn = "Right Lower Corridor 4",
            floor = -1,
            rawX = 138293.553f,
            rawY = -45543.187f,
            type = NodeType.CORRIDOR
        )

    )
    private fun calculateWeightMeters(a: MapNode, b: MapNode): Float {
        return hypot((b.rawX - a.rawX).toDouble(), (b.rawY - a.rawY).toDouble()).toFloat() / 100f
    }
    val basementEdges: List<MapEdge> by lazy {
        val nodeMap = basementNodes.associateBy { node -> node.id }
        val connections = listOf(
            "B_SOL_KORIDOR_BASI" to "B_SOL_KORIDOR_2",
            "B_SOL_KORIDOR_2" to "B_SOL_KORIDOR_3",
            "B_SOL_KORIDOR_3" to "B_SOL_KORIDOR_4",
            "B_SOL_KORIDOR_4" to "B_SOL_KORIDOR_5",
            "B_SOL_KORIDOR_5" to "B_SOL_ANA_KAVSAK",

            "B_SOL_ANA_KAVSAK" to "B_ORTA_KORIDOR_1",
            "B_ORTA_KORIDOR_1" to "B_ORTA_KORIDOR_2",
            "B_ORTA_KORIDOR_2" to "B_ORTA_KORIDOR_3",
            "B_ORTA_KORIDOR_3" to "B_ORTA_KORIDOR_4",
            "B_ORTA_KORIDOR_4" to "B_ORTA_KORIDOR_5",
            "B_ORTA_KORIDOR_5" to "B_ORTA_KORIDOR_6",
            "B_ORTA_KORIDOR_6" to "B_ORTA_KORIDOR_7",
            "B_ORTA_KORIDOR_7" to "B_ORTA_KORIDOR_8",
            "B_ORTA_KORIDOR_8" to "B_ORTA_KORIDOR_9",
            "B_ORTA_KORIDOR_9" to "B_ORTA_KORIDOR_10",
            "B_ORTA_KORIDOR_10" to "B_SAG_ANA_KAVSAK",

            "B_SAG_ANA_KAVSAK" to "B_SAG_UST_KORIDOR_4",
            "B_SAG_UST_KORIDOR_4" to "B_SAG_UST_KORIDOR_3",
            "B_SAG_UST_KORIDOR_3" to "B_SAG_UST_KORIDOR_2",
            "B_SAG_UST_KORIDOR_2" to "B_SAG_UST_KORIDOR_1",
            "B_SAG_ANA_KAVSAK" to "B_SAG_ALT_KORIDOR_1",
            "B_SAG_ALT_KORIDOR_1" to "B_SAG_ALT_KORIDOR_2",
            "B_SAG_ALT_KORIDOR_2" to "B_SAG_ALT_KORIDOR_3",
            "B_SAG_ALT_KORIDOR_3" to "B_SAG_ALT_KORIDOR_4",

            "B_SOLKOR_MERD" to "B_SOL_KORIDOR_BASI",
            "B_BLMKRG_KLB" to "B_SOL_KORIDOR_2",
            "B_BLGSYR_LAB1" to "B_SOL_KORIDOR_2",
            "B_KAZAN_DAİRESİ" to "B_SOL_KORIDOR_3",
            "B_BLGSYR_LAB2" to "B_SOL_KORIDOR_3",
            "B_SOL_KADIN_WC" to "B_SOL_KORIDOR_4",
            "B_ELEK_ODA1" to "B_SOL_KORIDOR_4",
            "B_SOL_ERKEK_WC" to "B_SOL_KORIDOR_5",
            "B_MUTFAK_DEPO" to "B_SOL_KORIDOR_5",
            "B_KANTIN" to "B_SOL_ANA_KAVSAK",

            "B_ELEK_ODA2" to "B_ORTA_KORIDOR_1",
            "B_SOL_ASAN" to "B_ORTA_KORIDOR_2",
            "B_ORTASOLKOR_MERD" to "B_ORTA_KORIDOR_3",
            "B_OGRBRL_KLB" to "B_ORTA_KORIDOR_4",
            "B_GZLSNT_KLB" to "B_ORTA_KORIDOR_4",
            "B_GNCYTR_KLB" to "B_ORTA_KORIDOR_5",
            "B_DNS_KLB" to "B_ORTA_KORIDOR_5",
            "B_EDBYT_KLB" to "B_ORTA_KORIDOR_6",
            "B_SPR_KLB" to "B_ORTA_KORIDOR_6",
            "B_ULRSILSK_KLB" to "B_ORTA_KORIDOR_6",
            "B_FOTOKOPİ_ODASI" to "B_ORTA_KORIDOR_7",
            "B_ORTASAGKOR_MERD" to "B_ORTA_KORIDOR_8",
            "B_ELEK_ODA4" to "B_ORTA_KORIDOR_9",
            "B_SAG_ASAN" to "B_ORTA_KORIDOR_9",
            "B_ELEK_ODA3" to "B_ORTA_KORIDOR_10",

            "B_SAG_ERKEK_WC" to "B_SAG_UST_KORIDOR_4",
            "B_SAG_KADIN_WC" to "B_SAG_UST_KORIDOR_3",
            "B_TYTR_KLB" to "B_SAG_UST_KORIDOR_2",
            "B_DNS_SALON" to "B_SAG_UST_KORIDOR_2",
            "B_SAGKOR_MERD" to "B_SAG_UST_KORIDOR_1",
            "B_ADK" to "B_SAG_ANA_KAVSAK",
            "B_SYLDYNDST_KLB" to "B_SAG_ALT_KORIDOR_1",
            "B_KLPODA_DEPO" to "B_SAG_ALT_KORIDOR_2",
            "B_HUK_KLB" to "B_SAG_ALT_KORIDOR_3",
            "B_HIZMETLI_ODA" to "B_SAG_ALT_KORIDOR_3",
            "B_FTRFÇLK_KLB" to "B_SAG_ALT_KORIDOR_4",
            "B_IDARIAMIR_ODA" to "B_SAG_ALT_KORIDOR_4"
        )

        connections.flatMap { (fromId, toId) ->
            val fromNode = nodeMap.getValue(fromId)
            val toNode = nodeMap.getValue(toId)
            val distance = calculateWeightMeters(fromNode, toNode)
            listOf(
                MapEdge(fromNodeId = fromId, toNodeId = toId, weight = distance),
                MapEdge(fromNodeId = toId, toNodeId = fromId, weight = distance)
            )
        }
    }
    const val GROUND_IMAGE_WIDTH = 2000f
    const val GROUND_IMAGE_HEIGHT = 1415f
    const val GROUND_MIN_X = 130072.58f
    const val GROUND_MAX_X = 141984.31f
    const val GROUND_MIN_Y = -56339.97f
    const val GROUND_MAX_Y = -47976.31f

    val groundNodes = listOf(
        //FACILITY
        MapNode(
            id = "G_ANA_GIRIS_CIKIS_1",
            nameTr = "Ana Giriş/Çıkış 1",
            nameEn = "Main Entrance",
            rawX = 135628.7699f,
            rawY = -52774.0867f,
            floor = 0,
            type = NodeType.FACILITY
        ),
        MapNode(
            id = "G_ANA_GIRIS_CIKIS_2",
            nameTr = "Ana Giriş/Çıkış 2",
            nameEn = "Main Entrance",
            rawX = 136261.0884f,
            rawY = -52772.4558f,
            floor = 0,
            type = NodeType.FACILITY
        ),
        MapNode(
            id = "G_SOL_WC_ERKEK",
            nameTr = "Erkek WC(Sol)",
            nameEn = "WC",
            rawX = 133483.7164f,
            rawY = -52480.4433f,
            floor = 0,
            type = NodeType.FACILITY
        ),
        MapNode(
            id = "G_SOL_WC_KADIN",
            nameTr = "Kadın WC(Sol)",
            nameEn = "WC",
            rawX = 133371.4037f,
            rawY = -52077.2758f,
            floor = 0,
            type = NodeType.FACILITY
        ),
        MapNode(
            id = "G_SAG_WC_ERKEK",
            nameTr = "Erkek WC(Sağ)",
            nameEn = "WC",
            rawX = 138409.3429f,
            rawY = -52482.6225f,
            floor = 0,
            type = NodeType.FACILITY
        ),
        MapNode(
            id = "G_SAG_WC_KADIN",
            nameTr = "Kadın WC(Sağ)",
            nameEn = "WC",
            rawX = 138514.1717f,
            rawY = -52095.5437f,
            floor = 0,
            type = NodeType.FACILITY
        ),
        MapNode(
            id = "G_CIKIS_SOL",
            nameTr = "Çıkış(Sol)",
            nameEn = "Exit",
            rawX = 133754.5705f,
            rawY = -54072.7574f,
            floor = 0,
            type = NodeType.FACILITY
        ),
        MapNode(
            id = "G_CIKIS_SAG",
            nameTr = "Çıkış(Sağ)",
            nameEn = "Exit",
            rawX = 138136.0171f,
            rawY = -54071.8063f,
            floor = 0,
            type = NodeType.FACILITY
        ),
        // RESTRICTED
        MapNode(
            id = "G_ELEK_ODA1",
            nameTr = "Elektrik Odası 1",
            nameEn = "Electric Room 1",
            floor = 0,
            rawX = 133871.0575f,
            rawY = -52705.4799f,
            type = NodeType.RESTRICTED
        ),
        MapNode(
            id = "G_ELEK_ODA2",
            nameTr = "Elektrik Odası 2",
            nameEn = "Electric Room 2",
            floor = 0,
            rawX = 138016.9056f,
            rawY = -52708.1461f,
            type = NodeType.RESTRICTED
        ),
        //CONNECTOR
        MapNode(
            id = "G_SOLKOR_MERD",
            nameTr = "Merdiven(Sol)",
            nameEn = "Left Stairs",
            floor = 0,
            rawX = 132928.4360f,
            rawY = -50979.8797f,
            type = NodeType.CONNECTOR
        ),
        MapNode(
            id = "G_SAGKOR_MERD",
            nameTr = "Merdiven(Sağ)",
            nameEn = "Right Stairs",
            floor = 0,
            rawX = 138903.4285f,
            rawY = -51841.9669f,
            type = NodeType.CONNECTOR
        ),
        MapNode(
            id = "G_ORTASOLKOR_MERD",
            nameTr = "Merdiven(Orta-Sol)",
            nameEn = "Mid-Left Stairs",
            floor = 0,
            rawX = 134792.6686f,
            rawY = -52547.0042f,
            type = NodeType.CONNECTOR
        ),
        MapNode(
            id = "G_ORTASAGKOR_MERD",
            nameTr = "Merdiven(Orta-Sağ)",
            nameEn = "Mid-Right Stairs",
            floor = 0,
            rawX = 137097.2071f,
            rawY = -52546.9510f,
            type = NodeType.CONNECTOR
        ),
        MapNode(
            id = "G_SOL_ASAN",
            nameTr = "Asansör(Sol)",
            nameEn = "Left Elevator",
            floor = 0,
            rawX = 134237.726f,
            rawY = -52634.585f,
            type = NodeType.CONNECTOR
        ),
        //ROOMS
        MapNode(
            id = "G_Z07",
            nameTr = "Z07",
            nameEn = "Z07",
            floor = 0,
            rawX = 133376.9771f,
            rawY = -53429.9043f,
            type = NodeType.ROOM
        ),
        MapNode(
            id = "G_Z08",
            nameTr = "Z08",
            nameEn = "Z08",
            floor = 0,
            rawX = 133680.1978f,
            rawY = -53218.0733f,
            type = NodeType.ROOM
        ),
        MapNode(
            id = "G_Z03",
            nameTr = "Z03",
            nameEn = "Z03",
            floor = 0,
            rawX = 133277.1364f,
            rawY = -53120.4744f,
            type = NodeType.ROOM
        ),
        MapNode(
            id = "G_Z02",
            nameTr = "Z02",
            nameEn = "Z02",
            floor = 0,
            rawX = 133285.6328f,
            rawY = -51813.3532f,
            type = NodeType.ROOM
        ),
        MapNode(
            id = "G_Z01",
            nameTr = "Z01",
            nameEn = "Z01",
            floor = 0,
            rawX = 132905.0841f,
            rawY = -51974.6324f,
            type = NodeType.ROOM
        ),
        MapNode(
            id = "G_Z10A",
            nameTr = "Z10A",
            nameEn = "Z10A",
            floor = 0,
            rawX = 135040.7324f,
            rawY = -52512.4006f,
            type = NodeType.ROOM
        ),
        MapNode(
            id = "G_Z10B",
            nameTr = "Z10B",
            nameEn = "Z10B",
            floor = 0,
            rawX = 136848.9859f,
            rawY = -52513.5407f,
            type = NodeType.ROOM
        ),
        MapNode(
            id = "G_Z16",
            nameTr = "Z16",
            nameEn = "Z16",
            floor = 0,
            rawX = 138211.5393f,
            rawY = -53218.4312f,
            type = NodeType.ROOM
        ),
        MapNode(
            id = "G_Z17",
            nameTr = "Z17",
            nameEn = "Z17",
            floor = 0,
            rawX = 138399.1958f,
            rawY = -53776.5705f,
            type = NodeType.ROOM
        ),
        MapNode(
            id = "G_Z12",
            nameTr = "Z12",
            nameEn = "Z12",
            floor = 0,
            rawX = 138727.5532f,
            rawY = -52768.5394f,
            type = NodeType.ROOM
        ),
        MapNode(
            id = "G_Z11",
            nameTr = "Z11(Mahkeme Salonu)",
            nameEn = "Z11",
            floor = 0,
            rawX = 138561.3590f,
            rawY = -51919.6982f,
            type = NodeType.ROOM
        ),
        //CORRIDOR
        MapNode(
            id = "G_SOLKOR_1",
            nameTr = "Koridor1",
            nameEn = "Corridor",
            rawX = 132953.495f,
            rawY = -51069.494f,
            floor = 0,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "G_SOLKOR_2",
            nameTr = "Koridor2",
            nameEn = "Corridor",
            rawX = 133172.306f,
            rawY = -51851.990f,
            floor = 0,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "G_SOLKOR_3",
            nameTr = "Koridor3",
            nameEn = "Corridor",
            rawX = 133239.592f,
            rawY = -52092.729f,
            floor = 0,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "G_SOLKOR_4",
            nameTr = "Koridor4",
            nameEn = "Corridor",
            rawX = 133357.409f,
            rawY = -52514.054f,
            floor = 0,
            type = NodeType.CORRIDOR
        ),

        MapNode(
            id = "G_SOLKOR_5",
            nameTr = "Koridor5",
            nameEn = "Corridor",
            rawX = 133484.716f,
            rawY = -52974.648f,
            floor = 0,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "G_SOLKOR_6",
            nameTr = "Koridor6",
            nameEn = "Corridor",
            rawX = 133508.868f,
            rawY = -53055.811f,
            floor = 0,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "G_SOLKOR_7",
            nameTr = "Koridor7",
            nameEn = "Corridor",
            rawX = 133559.398f,
            rawY = -53236.398f,
            floor = 0,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "G_SOLKOR_8",
            nameTr = "Koridor8",
            nameEn = "Corridor",
            rawX = 133601.419f,
            rawY = -53386.876f,
            floor = 0,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "G_SOLKOR_9",
            nameTr = "Koridor9",
            nameEn = "Corridor",
            rawX = 133769.766f,
            rawY = -53988.785f,
            floor = 0,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "G_ORTAKOR_1",
            nameTr = "OrtaKoridor1",
            nameEn = "MiddleCorridor1",
            rawX = 133901.655f,
            rawY = -52862.986f,
            floor = 0,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "G_ORTAKOR_2",
            nameTr = "OrtaKoridor2",
            nameEn = "MiddleCorridor2",
            rawX = 134267.933f,
            rawY = -52782.805f,
            floor = 0,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "G_ORTAKOR_3",
            nameTr = "OrtaKoridor3",
            nameEn = "MiddleCorridor3",
            rawX = 134792.019f,
            rawY = -52696.406f,
            floor = 0,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "G_ORTAKOR_4",
            nameTr = "OrtaKoridor4",
            nameEn = "MiddleCorridor4",
            rawX = 135067.447f,
            rawY = -52664.007f,
            floor = 0,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "G_ORTAKOR_5",
            nameTr = "OrtaKoridor5",
            nameEn = "MiddleCorridor5",
            rawX = 135632.442f,
            rawY = -52625.323f,
            floor = 0,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "G_ORTAKOR_6",
            nameTr = "OrtaKoridor6",
            nameEn = "MiddleCorridor6",
            rawX = 136257.327f,
            rawY = -52625.323f,
            floor = 0,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "G_ORTAKOR_7",
            nameTr = "OrtaKoridor7",
            nameEn = "MiddleCorridor7",
            rawX = 136849.485f,
            rawY = -52666.886f,
            floor = 0,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "G_ORTAKOR_8",
            nameTr = "OrtaKoridor8",
            nameEn = "MiddleCorridor8",
            rawX = 137058.282f,
            rawY = -52691.236f,
            floor = 0,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "G_ORTAKOR_9",
            nameTr = "OrtaKoridor9",
            nameEn = "MiddleCorridor9",
            rawX = 137621.836f,
            rawY = -52782.805f,
            floor = 0,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "G_ORTAKOR_10",
            nameTr = "OrtaKoridor10",
            nameEn = "MiddleCorridor10",
            rawX = 137988.115f,
            rawY = -52862.986f,
            floor = 0,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "G_SAGKOR_1",
            nameTr = "SagKoridor1",
            nameEn = "RightCorridor1",
            rawX = 138844.508f,
            rawY = -52019.290f,
            floor = 0,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "G_SAGKOR_2",
            nameTr = "SagKoridor2",
            nameEn = "RightCorridor2",
            rawX = 138786.517f,
            rawY = -52197.585f,
            floor = 0,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "G_SAGKOR_3",
            nameTr = "SagKoridor3",
            nameEn = "RightCorridor3",
            rawX = 138670.533f,
            rawY = -52554.176f,
            floor = 0,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "G_SAGKOR_4",
            nameTr = "SagKoridor4",
            nameEn = "RightCorridor4",
            rawX = 138612.541f,
            rawY = -52732.471f,
            floor = 0,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "G_SAGKOR_5",
            nameTr = "SagKoridor5",
            nameEn = "RightCorridor5",
            rawX = 138525.520f,
            rawY = -52999.981f,
            floor = 0,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "G_SAGKOR_6",
            nameTr = "SagKoridor6",
            nameEn = "RightCorridor6",
            rawX = 138428.879f,
            rawY = -53297.139f,
            floor = 0,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "G_SAGKOR_7",
            nameTr = "SagKoridor7",
            nameEn = "RightCorridor7",
            rawX = 138283.899f,
            rawY = -53742.878f,
            floor = 0,
            type = NodeType.CORRIDOR
        ),
        MapNode(
            id = "G_SAGKOR_8",
            nameTr = "SagKoridor8",
            nameEn = "RightCorridor8",
            rawX = 138187.224f,
            rawY = -54040.102f,
            floor = 0,
            type = NodeType.CORRIDOR
        )
    )
    val groundEdges = listOf(

        MapEdge("G_SOLKOR_1", "G_SOLKOR_2", 1f),
        MapEdge("G_SOLKOR_2", "G_SOLKOR_3", 1f),
        MapEdge("G_SOLKOR_3", "G_SOLKOR_4", 1f),
        MapEdge("G_SOLKOR_4", "G_SOLKOR_5", 1f),
        MapEdge("G_SOLKOR_5", "G_SOLKOR_6", 1f),
        MapEdge("G_SOLKOR_6", "G_SOLKOR_7", 1f),
        MapEdge("G_SOLKOR_7", "G_SOLKOR_8", 1f),
        MapEdge("G_SOLKOR_8", "G_SOLKOR_9", 1f),


        MapEdge("G_ORTAKOR_1", "G_ORTAKOR_2", 1f),
        MapEdge("G_ORTAKOR_2", "G_ORTAKOR_3", 1f),
        MapEdge("G_ORTAKOR_3", "G_ORTAKOR_4", 1f),
        MapEdge("G_ORTAKOR_4", "G_ORTAKOR_5", 1f),
        MapEdge("G_ORTAKOR_5", "G_ORTAKOR_6", 1f),
        MapEdge("G_ORTAKOR_6", "G_ORTAKOR_7", 1f),
        MapEdge("G_ORTAKOR_7", "G_ORTAKOR_8", 1f),
        MapEdge("G_ORTAKOR_8", "G_ORTAKOR_9", 1f),
        MapEdge("G_ORTAKOR_9", "G_ORTAKOR_10", 1f),


        MapEdge("G_SAGKOR_1", "G_SAGKOR_2", 1f),
        MapEdge("G_SAGKOR_2", "G_SAGKOR_3", 1f),
        MapEdge("G_SAGKOR_3", "G_SAGKOR_4", 1f),
        MapEdge("G_SAGKOR_4", "G_SAGKOR_5", 1f),
        MapEdge("G_SAGKOR_5", "G_SAGKOR_6", 1f),
        MapEdge("G_SAGKOR_6", "G_SAGKOR_7", 1f),
        MapEdge("G_SAGKOR_7", "G_SAGKOR_8", 1f),


        MapEdge("G_SOLKOR_5", "G_ORTAKOR_1", 1f),
        MapEdge("G_ORTAKOR_10", "G_SAGKOR_5", 1f),


        MapEdge("G_ANA_GIRIS_CIKIS_1", "G_ORTAKOR_5", 1f),
        MapEdge("G_ANA_GIRIS_CIKIS_2", "G_ORTAKOR_6", 1f),
        MapEdge("G_SOL_WC_ERKEK", "G_SOLKOR_4", 1f),
        MapEdge("G_SOL_WC_KADIN", "G_SOLKOR_3", 1f),
        MapEdge("G_SAG_WC_ERKEK", "G_SAGKOR_3", 1f),
        MapEdge("G_SAG_WC_KADIN", "G_SAGKOR_2", 1f),
        MapEdge("G_CIKIS_SOL", "G_SOLKOR_9", 1f),
        MapEdge("G_CIKIS_SAG", "G_SAGKOR_8", 1f),


        MapEdge("G_ELEK_ODA1", "G_ORTAKOR_1", 1f),
        MapEdge("G_ELEK_ODA2", "G_ORTAKOR_10", 1f),


        MapEdge("G_SOLKOR_MERD", "G_SOLKOR_1", 1f),
        MapEdge("G_SAGKOR_MERD", "G_SAGKOR_1", 1f),
        MapEdge("G_ORTASOLKOR_MERD", "G_ORTAKOR_3", 1f),
        MapEdge("G_ORTASAGKOR_MERD", "G_ORTAKOR_8", 1f),
        MapEdge("G_SOL_ASAN", "G_ORTAKOR_2", 1f),


        MapEdge("G_Z01", "G_SOLKOR_2", 1f),
        MapEdge("G_Z02", "G_SOLKOR_2", 1f),
        MapEdge("G_Z03", "G_SOLKOR_6", 1f),
        MapEdge("G_Z07", "G_SOLKOR_8", 1f),
        MapEdge("G_Z08", "G_SOLKOR_7", 1f),
        MapEdge("G_Z10A", "G_ORTAKOR_4", 1f),
        MapEdge("G_Z10B", "G_ORTAKOR_7", 1f),
        MapEdge("G_Z11", "G_SAGKOR_1", 1f),
        MapEdge("G_Z12", "G_SAGKOR_4", 1f),
        MapEdge("G_Z16", "G_SAGKOR_6", 1f),
        MapEdge("G_Z17", "G_SAGKOR_7", 1f)
    )
    //sadece -1 ve 0 için
    // --- KATLAR ARASI GEÇİŞLER (-1 <-> 0) ---
    val crossFloorEdges = listOf(
        MapEdge("B_SOL_ASAN", "G_SOL_ASAN", 300f),
        MapEdge("G_SOL_ASAN", "B_SOL_ASAN", 300f),

        MapEdge("B_SOLKOR_MERD", "G_SOLKOR_MERD", 500f),
        MapEdge("G_SOLKOR_MERD", "B_SOLKOR_MERD", 500f),

        MapEdge("B_SAGKOR_MERD", "G_SAGKOR_MERD", 500f),
        MapEdge("G_SAGKOR_MERD", "B_SAGKOR_MERD", 500f),

        MapEdge("B_ORTASOLKOR_MERD", "G_ORTASOLKOR_MERD", 500f),
        MapEdge("G_ORTASOLKOR_MERD", "B_ORTASOLKOR_MERD", 500f),

        MapEdge("B_ORTASAGKOR_MERD", "G_ORTASAGKOR_MERD", 500f),
        MapEdge("G_ORTASAGKOR_MERD", "B_ORTASAGKOR_MERD", 500f)
    )

    // --- TÜM KATLAR BİRLEŞİK ---
    val allNodes: List<MapNode> get() = basementNodes + groundNodes
    val allEdges: List<MapEdge>
        get() = withRealDistances(basementEdges, basementNodes) +
                withRealDistances(groundEdges, groundNodes) +
                crossFloorEdges
    // İki düğüm arasındaki gerçek Öklid mesafesini hesaplar
    private fun calculateDistance(
        fromId: String,
        toId: String,
        nodeList: List<MapNode>
    ): Float {
        val fromNode = nodeList.find { it.id == fromId } ?: return 1f
        val toNode = nodeList.find { it.id == toId } ?: return 1f
        val dx = toNode.rawX - fromNode.rawX
        val dy = toNode.rawY - fromNode.rawY
        return kotlin.math.hypot(dx, dy)
    }

    private fun withRealDistances(
        edges: List<MapEdge>,
        nodeList: List<MapNode>
    ): List<MapEdge> {
        return edges.map { edge ->
            edge.copy(weight = calculateDistance(edge.fromNodeId, edge.toNodeId, nodeList))
        }
    }
}