package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CormorantGaramondFamily
import com.example.ui.theme.CreamHeadline
import com.example.ui.theme.CreamText
import com.example.ui.theme.GoldMutedInk
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.LineGoldSoft
import com.example.ui.theme.LineWarm
import com.example.ui.theme.LocalLexiaIsDark
import com.example.ui.theme.Navy900
import com.example.ui.theme.Navy950

enum class LexiaPhotoSlot(
    @DrawableRes val dayDrawableRes: Int,
    @DrawableRes val nightDrawableRes: Int,
    val contentDescription: String
) {
    AUTH_BACKDROP(
        dayDrawableRes = R.drawable.bg_day_courthouse,
        nightDrawableRes = R.drawable.bg_night_aerial_skyline,
        contentDescription = "Arquitectura institucional de LexiaPy"
    ),
    CHAT_DESK(
        dayDrawableRes = R.drawable.bg_day_office_wood,
        nightDrawableRes = R.drawable.bg_night_executive_office,
        contentDescription = "Despacho jurídico ejecutivo de LexiaPy"
    ),
    LAWS_LIBRARY(
        dayDrawableRes = R.drawable.bg_day_library_arch,
        nightDrawableRes = R.drawable.bg_night_waterfront_district,
        contentDescription = "Biblioteca normativa y entorno jurídico"
    ),
    CASES_BOARDROOM(
        dayDrawableRes = R.drawable.bg_day_boardroom,
        nightDrawableRes = R.drawable.bg_night_boardroom,
        contentDescription = "Sala de estrategia legal y gestión de expedientes"
    ),
    CALENDAR_HALL(
        dayDrawableRes = R.drawable.bg_day_reception,
        nightDrawableRes = R.drawable.bg_night_waterfront_district,
        contentDescription = "Agenda institucional y plazos judiciales"
    ),
    ANALYTICS_JUSTICE(
        dayDrawableRes = R.drawable.bg_day_justice_hall,
        nightDrawableRes = R.drawable.bg_night_aerial_skyline,
        contentDescription = "Analítica ejecutiva e identidad institucional"
    ),
    SHOWCASE_READING(
        dayDrawableRes = R.drawable.bg_day_library_lamp,
        nightDrawableRes = R.drawable.bg_night_boardroom,
        contentDescription = "Sala de lectura y precedentes"
    )
}

@Composable
fun LexiaCardBorder(isHighlighted: Boolean = false): BorderStroke {
    val isDark = LocalLexiaIsDark.current
    val color = when {
        isHighlighted -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.72f)
        isDark -> LineGoldSoft
        else -> LineWarm
    }
    return BorderStroke(1.dp, color)
}

@Composable
fun LexiaThemedPhotoBackdrop(
    slot: LexiaPhotoSlot,
    modifier: Modifier = Modifier
) {
    val isDark = LocalLexiaIsDark.current
    Crossfade(
        targetState = isDark,
        animationSpec = tween(durationMillis = 420),
        label = "photo_theme_crossfade_${slot.name}",
        modifier = modifier
    ) { dark ->
        val resId = if (dark) slot.nightDrawableRes else slot.dayDrawableRes
        Image(
            painter = painterResource(id = resId),
            contentDescription = slot.contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun InstitutionalPhotoBanner(
    slot: LexiaPhotoSlot,
    eyebrow: String,
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    minHeight: Dp = 112.dp,
    trailingAction: (@Composable () -> Unit)? = null
) {
    val isDark = LocalLexiaIsDark.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (isDark) GoldSoft.copy(alpha = 0.28f) else LineWarm
        ),
        shadowElevation = 4.dp,
        color = Navy900,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
        ) {
            LexiaThemedPhotoBackdrop(
                slot = slot,
                modifier = Modifier.matchParentSize()
            )
            // Corporate deep navy horizontal & bottom scrim for full legibility
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Navy950.copy(alpha = 0.94f),
                                Navy900.copy(alpha = 0.78f),
                                Navy900.copy(alpha = 0.42f)
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Navy950.copy(alpha = 0.28f),
                                Color.Transparent,
                                Navy950.copy(alpha = 0.76f)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = eyebrow.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.8.sp,
                        color = GoldSoft,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = title,
                        fontFamily = CormorantGaramondFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 22.sp,
                        lineHeight = 25.sp,
                        color = CreamHeadline,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = subtitle,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = CreamText.copy(alpha = 0.86f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (trailingAction != null) {
                    Spacer(modifier = Modifier.padding(start = 10.dp))
                    trailingAction()
                }
            }
        }
    }
}

@Composable
fun EnvironmentPhotoCard(
    slot: LexiaPhotoSlot,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    height: Dp = 128.dp
) {
    val isDark = LocalLexiaIsDark.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (isDark) GoldSoft.copy(alpha = 0.24f) else LineWarm
        ),
        color = Navy900,
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            LexiaThemedPhotoBackdrop(
                slot = slot,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Navy950.copy(alpha = 0.45f),
                                Navy950.copy(alpha = 0.90f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = title,
                    fontFamily = CormorantGaramondFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = CreamHeadline,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = CreamText.copy(alpha = 0.82f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun LexiaEyebrowLabel(text: String, modifier: Modifier = Modifier) {
    val isDark = LocalLexiaIsDark.current
    Text(
        text = text.uppercase(),
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.8.sp,
        color = if (isDark) GoldSoft else GoldMutedInk,
        modifier = modifier
    )
}
