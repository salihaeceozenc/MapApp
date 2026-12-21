package com.example.mapapp.model

enum class NodeType {
    ROOM,
    FACILITY,
    RESTRICTED,
    CONNECTOR,
    CORRIDOR
}
data class MapNode(
    val id: String,
    val nameTr: String,
    val nameEn: String,
    val floor: Int,
    val rawX: Float,
    val rawY: Float,
    val type: NodeType
){
    fun normalizedX(minX: Float, maxX: Float): Float =
        (rawX - minX) / (maxX - minX)
    fun normalizedY(minY: Float, maxY: Float): Float =
        (maxY - rawY) / (maxY - minY)
}