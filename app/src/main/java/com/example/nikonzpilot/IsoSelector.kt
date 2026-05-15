package com.example.nikonzpilot

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import kotlin.math.absoluteValue

val ISO_VALUES = listOf(
    "100", "125", "160", "200", "250", "320", "400", "500", "640", "800",
    "1000", "1250", "1600", "2000", "2500", "3200", "4000", "5000", "6400",
    "8000", "10000", "12800", "16000", "20000", "25600",
)

@Composable
fun IsoSelector(
    onIsoSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    isVertical: Boolean = true
) {
    val pagerState = rememberPagerState(pageCount = { ISO_VALUES.size })

    LaunchedEffect(pagerState.currentPage) {
        onIsoSelected(ISO_VALUES[pagerState.currentPage])
    }

    BoxWithConstraints(
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.3f)) // Translucide
    ) {
        val containerHeight = maxHeight
        val containerWidth = maxWidth
        
        // Viseur central
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = if (isVertical) size.height / 2 else size.width / 2
            val stroke = 2.dp.toPx()
            val accentColor = Color(0xFFFFB300)
            
            if (isVertical) {
                val lineLength = 30.dp.toPx()
                // On allonge un peu les traits pour le look
                drawLine(accentColor, Offset(0f, center), Offset(lineLength, center), stroke)
                drawLine(accentColor, Offset(size.width - lineLength, center), Offset(size.width, center), stroke)
            } else {
                val lineLength = 30.dp.toPx()
                drawLine(accentColor, Offset(center, 0f), Offset(center, lineLength), stroke)
                drawLine(accentColor, Offset(center, size.height - lineLength), Offset(center, size.height), stroke)
            }
        }

        if (isVertical) {
            val itemHeight = 60.dp
            val verticalPadding = (containerHeight - itemHeight) / 2
            
            VerticalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = verticalPadding),
                pageSize = PageSize.Fixed(itemHeight),
                horizontalAlignment = Alignment.CenterHorizontally,
                beyondViewportPageCount = 2
            ) { page ->
                IsoItem(page, pagerState, isVertical)
            }
        } else {
            val itemWidth = 90.dp
            val horizontalPadding = (containerWidth - itemWidth) / 2
            
            androidx.compose.foundation.pager.HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = horizontalPadding),
                pageSize = PageSize.Fixed(itemWidth),
                verticalAlignment = Alignment.CenterVertically,
                beyondViewportPageCount = 2
            ) { page ->
                IsoItem(page, pagerState, isVertical)
            }
        }
    }
}

@Composable
private fun IsoItem(page: Int, pagerState: androidx.compose.foundation.pager.PagerState, isVertical: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
                val scale = lerp(0.6f, 1.2f, 1f - pageOffset.coerceIn(0f, 1f))
                scaleX = scale
                scaleY = scale
                alpha = lerp(0.1f, 1f, 1f - pageOffset.coerceIn(0f, 1f))
                
                if (isVertical) {
                    rotationX = pageOffset * 40f
                } else {
                    rotationY = -pageOffset * 40f
                }
            },
        contentAlignment = Alignment.Center
    ) {
        val isSelected = pagerState.currentPage == page
        Text(
            text = ISO_VALUES[page],
            color = if (isSelected) Color(0xFFFFB300) else Color.White,
            fontSize = if (isSelected) 26.sp else 20.sp,
            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Light,
            letterSpacing = 1.sp
        )
    }
}
