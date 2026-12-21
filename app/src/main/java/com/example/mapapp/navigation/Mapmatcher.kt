package com.example.mapapp.navigation

import com.example.mapapp.model.MapNode
import kotlin.math.hypot

object MapMatcher {

    // Verilen (rawX, rawY) koordinatını rota üzerindeki en yakın düğüme veya çizgiye oturtur
    fun snapToPath(
        currentX: Float,
        currentY: Float,
        pathNodes: List<MapNode>
    ): Pair<Float, Float> {
        if (pathNodes.isEmpty()) return currentX to currentY
        if (pathNodes.size == 1) return pathNodes[0].rawX to pathNodes[0].rawY

        var bestX = currentX
        var bestY = currentY
        var minDistance = Float.MAX_VALUE

        for (i in 0 until pathNodes.lastIndex) {
            val a = pathNodes[i]
            val b = pathNodes[i + 1]

            // Sadece aynı kattaki segmentleri kontrol et
            if (a.floor != b.floor) continue

            val projected = projectPointOnSegment(
                px = currentX,
                py = currentY,
                ax = a.rawX,
                ay = a.rawY,
                bx = b.rawX,
                by = b.rawY
            )

            val dist = hypot(currentX - projected.first, currentY - projected.second)
            if (dist < minDistance) {
                minDistance = dist
                bestX = projected.first
                bestY = projected.second
            }
        }

        return bestX to bestY
    }

    // Bir noktanın AB doğru parçası üzerindeki en yakın dik izdüşümünü bulur
    private fun projectPointOnSegment(
        px: Float, py: Float,
        ax: Float, ay: Float,
        bx: Float, by: Float
    ): Pair<Float, Float> {
        val abx = bx - ax
        val aby = by - ay
        val lengthSq = abx * abx + aby * aby
        if (lengthSq == 0f) return ax to ay

        // t değerini [0, 1] aralığına sıkıştırarak segmentin dışına çıkmasını engelle
        val t = (((px - ax) * abx + (py - ay) * aby) / lengthSq).coerceIn(0f, 1f)
        return (ax + t * abx) to (ay + t * aby)
    }
}