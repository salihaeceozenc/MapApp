package com.example.mapapp.ui

import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapapp.R
import com.example.mapapp.model.HukukFloorData
import com.example.mapapp.model.MapNode
import com.example.mapapp.model.NodeType
import com.example.mapapp.navigation.DijkstraRouter
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.platform.LocalContext
import com.example.mapapp.sensor.PdrManager
import com.example.mapapp.navigation.MapMatcher
@Composable
fun MapScreen() {
    val nodes = HukukFloorData.allNodes
    val edges = HukukFloorData.allEdges
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    var headingDegrees by remember { mutableFloatStateOf(0f) }
    val searchableNodes = remember(nodes) {
        nodes.filter { it.type != NodeType.CORRIDOR }
            .sortedWith(compareBy({ it.floor }, { it.nameTr }))
    }

    var startNode by remember {
        mutableStateOf(searchableNodes.find { it.id == "B_KANTIN" } ?: searchableNodes.firstOrNull())
    }
    var endNode by remember {
        mutableStateOf(searchableNodes.find { it.id == "G_Z01" } ?: searchableNodes.getOrNull(1))
    }

    var startQuery by remember { mutableStateOf(startNode?.nameTr ?: "") }
    var endQuery by remember { mutableStateOf(endNode?.nameTr ?: "") }

    var showStartSuggestions by remember { mutableStateOf(false) }
    var showEndSuggestions by remember { mutableStateOf(false) }

    var pathNodes by remember {
        mutableStateOf(
            if (startNode != null && endNode != null) {
                DijkstraRouter.findShortestPath(
                    startId = startNode!!.id,
                    targetId = endNode!!.id,
                    nodes = nodes,
                    edges = edges
                )
            } else {
                emptyList()
            }
        )
    }

    var currentStepIndex by remember { mutableIntStateOf(0) }
    val focusNode = pathNodes.getOrNull(currentStepIndex)
    val snappedPos = focusNode?.let { node ->
        MapMatcher.snapToPath(
            currentX = node.rawX,
            currentY = node.rawY,
            pathNodes = pathNodes
        )
    }
    val hasArrived = pathNodes.size >= 2 && currentStepIndex >= pathNodes.lastIndex
    DisposableEffect(context, pathNodes) {
        val pdrManager = PdrManager(
            context = context,
            onStep = {
                if (pathNodes.size >= 2 && currentStepIndex < pathNodes.lastIndex) {
                    currentStepIndex++
                }
            },
            onHeadingChanged = { degrees ->
                headingDegrees = degrees
            }
        )
        pdrManager.start()
        onDispose {
            pdrManager.stop()
        }
    }
    // Ekranda gösterilen aktif kat (-1 veya 0)
    var selectedFloor by remember { mutableIntStateOf(focusNode?.floor ?: -1) }

    // Kullanıcı rota üzerinde kat değiştirdiğinde haritayı otomatik o kata geçir
    LaunchedEffect(focusNode?.floor) {
        focusNode?.floor?.let { selectedFloor = it }
    }

    // Aktif kata göre görsel ve AutoCAD sınırları
    val floorImageRes = if (selectedFloor == 0) R.drawable.floor_0 else R.drawable.floor_basement
    val minX = if (selectedFloor == 0) HukukFloorData.GROUND_MIN_X else HukukFloorData.MIN_X
    val maxX = if (selectedFloor == 0) HukukFloorData.GROUND_MAX_X else HukukFloorData.MAX_X
    val minY = if (selectedFloor == 0) HukukFloorData.GROUND_MIN_Y else HukukFloorData.MIN_Y
    val maxY = if (selectedFloor == 0) HukukFloorData.GROUND_MAX_Y else HukukFloorData.MAX_Y
    val imageRatio = if (selectedFloor == 0) {
        HukukFloorData.GROUND_IMAGE_WIDTH / HukukFloorData.GROUND_IMAGE_HEIGHT
    } else {
        HukukFloorData.IMAGE_WIDTH / HukukFloorData.IMAGE_HEIGHT
    }

    // Geçilen kısmı atıp sadece KALAN ve AKTİF KATTA olan rotayı çiz
    val remainingPathOnFloor = remember(pathNodes, currentStepIndex, selectedFloor) {
        if (currentStepIndex < pathNodes.size) {
            pathNodes
                .subList(currentStepIndex, pathNodes.size)
                .takeWhile { it.floor == selectedFloor }
        } else {
            emptyList()
        }
    }

    val instructionText = remember(pathNodes, currentStepIndex) {
        getTurnInstruction(pathNodes, currentStepIndex)
    }

    val navScale = 4.8f

    val filteredStartNodes = remember(startQuery, searchableNodes) {
        if (startQuery.isBlank()) searchableNodes
        else searchableNodes.filter {
            it.nameTr.contains(startQuery, ignoreCase = true) ||
                    it.nameEn.contains(startQuery, ignoreCase = true) ||
                    it.id.contains(startQuery, ignoreCase = true)
        }
    }

    val filteredEndNodes = remember(endQuery, searchableNodes) {
        if (endQuery.isBlank()) searchableNodes
        else searchableNodes.filter {
            it.nameTr.contains(endQuery, ignoreCase = true) ||
                    it.nameEn.contains(endQuery, ignoreCase = true) ||
                    it.id.contains(endQuery, ignoreCase = true)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F6FA))
    ) {
        // 1. OTOMATİK ODAKLANAN VE KAYAN HARİTA KATMANI
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds(),
            contentAlignment = Alignment.Center
        ) {
            val density = LocalDensity.current
            val mapWidthPx = with(density) { maxWidth.toPx() }
            val mapHeightPx = mapWidthPx / imageRatio

            val targetOffset = if (focusNode != null && focusNode.floor == selectedFloor) {
                val normX = focusNode.normalizedX(minX, maxX)
                val normY = focusNode.normalizedY(minY, maxY)
                Offset(
                    x = (0.5f - normX) * mapWidthPx * navScale,
                    y = (0.5f - normY) * mapHeightPx * navScale
                )
            } else {
                Offset.Zero
            }

            val animatedOffset by animateOffsetAsState(
                targetValue = targetOffset,
                animationSpec = tween(durationMillis = 500),
                label = "cameraPan"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(imageRatio)
                    .graphicsLayer(
                        scaleX = navScale,
                        scaleY = navScale,
                        translationX = animatedOffset.x,
                        translationY = animatedOffset.y
                    )
            ) {
                Image(
                    painter = painterResource(id = floorImageRes),
                    contentDescription = "Kat Planı",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds
                )

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height

                    // SADECE KALAN VE BU KATTA OLAN ROTA ÇİZİMİ
                    if (remainingPathOnFloor.size >= 2) {
                        val path = Path()
                        val firstNode = remainingPathOnFloor.first()
                        path.moveTo(
                            x = firstNode.normalizedX(minX, maxX) * width,
                            y = firstNode.normalizedY(minY, maxY) * height
                        )
                        for (index in 1 until remainingPathOnFloor.size) {
                            val node = remainingPathOnFloor[index]
                            path.lineTo(
                                x = node.normalizedX(minX, maxX) * width,
                                y = node.normalizedY(minY, maxY) * height
                            )
                        }
                        drawPath(
                            path = path,
                            color = Color(0xFF1E88E5),
                            style = Stroke(
                                width = 3f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }

                    // Hedef bu kattaysa Kırmızı nokta çiz
                    val end = pathNodes.lastOrNull()
                    if (end != null && end.floor == selectedFloor) {
                        val endOffset = Offset(
                            x = end.normalizedX(minX, maxX) * width,
                            y = end.normalizedY(minY, maxY) * height
                        )
                        drawCircle(color = Color.White, radius = 5f, center = endOffset)
                        drawCircle(color = Color(0xFFE53935), radius = 3.5f, center = endOffset)
                    }

                    // Kullanıcı bu kattaysa Yeşil nokta çiz
                    if (focusNode != null && focusNode.floor == selectedFloor) {
                        val (snappedX, snappedY) = MapMatcher.snapToPath(
                            currentX = focusNode.rawX,
                            currentY = focusNode.rawY,
                            pathNodes = pathNodes
                        )

                        val normX = ((snappedX - minX) / (maxX - minX)).coerceIn(0f, 1f)
                        val normY = (1f - ((snappedY - minY) / (maxY - minY))).coerceIn(0f, 1f)

                        val userOffset = Offset(
                            x = normX * width,
                            y = normY * height
                        )
                        drawCircle(color = Color(0xFF1E88E5).copy(alpha = 0.25f), radius = 9f, center = userOffset)
                        drawCircle(color = Color.White, radius = 5f, center = userOffset)
                        drawCircle(color = Color(0xFF43A047), radius = 3.5f, center = userOffset)
                    }
                }
            }
        }

        // 2. ÜST BAR + YÖNLENDİRME BANDI
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 44.dp, start = 20.dp, end = 20.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val floorTitle = if (selectedFloor == 0) "Zemin Kat (0)" else "Kat -1"
                    Text(
                        text = "Hukuk Fakültesi • $floorTitle • Yön: ${headingDegrees.roundToInt()}°",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1A2B4C)
                    )
                }
            }

            if (pathNodes.size >= 2 && !hasArrived) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF1A2B4C),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = instructionText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                    )
                }
            }
        }

        // 3. SAĞ TARAFTA KAT DEĞİŞTİRME BUTONLARI (0 ve -1)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(0, -1).forEach { floor ->
                val isSelected = selectedFloor == floor
                Surface(
                    shape = CircleShape,
                    color = if (isSelected) Color(0xFF1A2B4C) else Color.White,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .size(44.dp)
                        .clickable { selectedFloor = floor }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (floor == 0) "0" else "-1",
                            color = if (isSelected) Color.White else Color(0xFF1A2B4C),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        // 4. ALT ARAMA VE ROTA KARTI (Varılmadıysa)
        if (!hasArrived) {
            Surface(
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = Color.White,
                shadowElevation = 10.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column {
                        OutlinedTextField(
                            value = startQuery,
                            onValueChange = {
                                startQuery = it
                                showStartSuggestions = true
                                showEndSuggestions = false
                            },
                            label = { Text("Başlangıç (ör. Kantin, Z01)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF1A2B4C),
                                unfocusedBorderColor = Color(0xFFD0D5DD)
                            )
                        )

                        if (showStartSuggestions && filteredStartNodes.isNotEmpty()) {
                            SuggestionList(
                                items = filteredStartNodes,
                                onSelect = { node ->
                                    startNode = node
                                    startQuery = node.nameTr
                                    showStartSuggestions = false
                                    focusManager.clearFocus()
                                }
                            )
                        }
                    }

                    Column {
                        OutlinedTextField(
                            value = endQuery,
                            onValueChange = {
                                endQuery = it
                                showEndSuggestions = true
                                showStartSuggestions = false
                            },
                            label = { Text("Hedef (ör. Z11, Dans, Asansör)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFE55934),
                                unfocusedBorderColor = Color(0xFFF5B7A6),
                                focusedContainerColor = Color(0xFFFFF8F6),
                                unfocusedContainerColor = Color(0xFFFFF8F6)
                            )
                        )

                        if (showEndSuggestions && filteredEndNodes.isNotEmpty()) {
                            SuggestionList(
                                items = filteredEndNodes,
                                onSelect = { node ->
                                    endNode = node
                                    endQuery = node.nameTr
                                    showEndSuggestions = false
                                    focusManager.clearFocus()
                                }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                showStartSuggestions = false
                                showEndSuggestions = false
                                focusManager.clearFocus()
                                val s = startNode
                                val e = endNode
                                if (s != null && e != null) {
                                    pathNodes = DijkstraRouter.findShortestPath(
                                        startId = s.id,
                                        targetId = e.id,
                                        nodes = nodes,
                                        edges = edges
                                    )
                                    currentStepIndex = 0
                                    selectedFloor = s.floor
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFE55934)
                            )
                        ) {
                            Text("Rotayı Çiz", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                        }

                        Button(
                            onClick = {
                                if (currentStepIndex < pathNodes.lastIndex) {
                                    currentStepIndex++
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF1A2B4C)
                            )
                        ) {
                            Text("Adım At (Test)", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                        }
                    }
                }
            }
        }

        // 5. "VARDINIZ!" KARTI
        if (hasArrived) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 12.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(20.dp)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF43A047), shape = CircleShape)
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("✓", fontSize = 26.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    Text(
                        text = "Vardınız!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A2B4C)
                    )

                    Text(
                        text = "${pathNodes.last().nameTr} noktasına ulaştınız.",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )

                    Button(
                        onClick = {
                            currentStepIndex = 0
                            pathNodes = emptyList()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1A2B4C)
                        )
                    ) {
                        Text("Yeni Rota Oluştur", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                    }
                }
            }
        }
    }
}

private fun getTurnInstruction(pathNodes: List<MapNode>, currentIndex: Int): String {
    if (pathNodes.size < 2 || currentIndex >= pathNodes.lastIndex) return "Hedefe ulaştınız"

    val currCheck = pathNodes[currentIndex]
    val nextCheck = pathNodes[currentIndex + 1]
    if (currCheck.floor != nextCheck.floor) {
        val action = if (nextCheck.floor > currCheck.floor) "çık" else "in"
        val floorName = if (nextCheck.floor == 0) "Zemin Kat (0)" else "Kat ${nextCheck.floor}"
        return "${currCheck.nameTr} ile $floorName katına $action"
    }

    val unitToMeter = 100f
    var totalDistanceUnits = 0.0
    var i = currentIndex

    while (i < pathNodes.lastIndex) {
        val curr = pathNodes[i]
        val next = pathNodes[i + 1]

        if (curr.floor != next.floor) {
            val dist = (totalDistanceUnits / unitToMeter).roundToInt().coerceAtLeast(1)
            val floorName = if (next.floor == 0) "Zemin Kat (0)" else "Kat ${next.floor}"
            return "$dist m sonra ${curr.nameTr} ile $floorName katına geç"
        }

        val dx1 = (next.rawX - curr.rawX).toDouble()
        val dy1 = (next.rawY - curr.rawY).toDouble()
        totalDistanceUnits += hypot(dx1, dy1)

        if (i + 1 >= pathNodes.lastIndex) {
            val dist = (totalDistanceUnits / unitToMeter).roundToInt().coerceAtLeast(1)
            return "$dist m düz ilerle → Hedef: ${next.nameTr}"
        }

        val afterNext = pathNodes[i + 2]
        if (next.floor != afterNext.floor) {
            val dist = (totalDistanceUnits / unitToMeter).roundToInt().coerceAtLeast(1)
            val floorName = if (afterNext.floor == 0) "Zemin Kat (0)" else "Kat ${afterNext.floor}"
            return "$dist m sonra ${next.nameTr} ile $floorName katına geç"
        }

        val dx2 = (afterNext.rawX - next.rawX).toDouble()
        val dy2 = (afterNext.rawY - next.rawY).toDouble()

        val angle1 = Math.toDegrees(atan2(dy1, dx1))
        val angle2 = Math.toDegrees(atan2(dy2, dx2))

        var diff = angle2 - angle1
        while (diff > 180) diff -= 360
        while (diff < -180) diff += 360

        if (diff < -25.0) {
            val dist = (totalDistanceUnits / unitToMeter).roundToInt().coerceAtLeast(1)
            return "$dist m sonra sağa dön"
        } else if (diff > 25.0) {
            val dist = (totalDistanceUnits / unitToMeter).roundToInt().coerceAtLeast(1)
            return "$dist m sonra sola dön"
        }

        i++
    }

    val dist = (totalDistanceUnits / unitToMeter).roundToInt().coerceAtLeast(1)
    return "$dist m düz ilerle"
}

@Composable
private fun SuggestionList(
    items: List<MapNode>,
    onSelect: (MapNode) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
            .heightIn(max = 180.dp)
    ) {
        LazyColumn {
            items(items, key = { it.id }) { node ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(node) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = node.nameTr,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF1A2B4C)
                    )
                    val tag = when (node.type) {
                        NodeType.RESTRICTED -> "Kısıtlı • Kat ${node.floor}"
                        NodeType.CONNECTOR -> "Geçiş • Kat ${node.floor}"
                        else -> "Kat ${node.floor}"
                    }
                    Text(
                        text = tag,
                        fontSize = 11.sp,
                        color = if (node.type == NodeType.RESTRICTED) Color(0xFFD84315) else Color.Gray
                    )
                }
                HorizontalDivider(color = Color(0xFFEEEEEE))
            }
        }
    }
}