package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfile
import com.example.ui.theme.CormorantGaramondFamily
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldMutedInk
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.LineGoldSoft
import com.example.ui.theme.LineWarm
import com.example.ui.theme.LocalLexiaIsDark
import com.example.ui.theme.Navy700
import com.example.ui.theme.Navy900
import com.example.ui.theme.SidebarDark
import com.example.ui.theme.SidebarLight
import com.example.ui.theme.StatusResolved
import com.example.ui.theme.StatusResolvedBright
import com.example.ui.theme.StatusUrgent
import com.example.ui.theme.StatusUrgentBright
import com.example.ui.viewmodel.ScreenDestination

private data class NavTabMeta(
    val destination: ScreenDestination,
    val label: String,
    val icon: ImageVector,
    val contentDescription: String
)

private val LexiaNavTabs = listOf(
    NavTabMeta(ScreenDestination.CHAT, "Asistente IA", Icons.Default.Chat, "Asistente IA"),
    NavTabMeta(ScreenDestination.LAWS, "Leyes PY", Icons.Default.MenuBook, "Leyes"),
    NavTabMeta(ScreenDestination.CASES, "Expedientes", Icons.Default.Folder, "Expedientes"),
    NavTabMeta(ScreenDestination.CALENDAR, "Plazos", Icons.Default.CalendarMonth, "Plazos"),
    NavTabMeta(ScreenDestination.ANALYTICS, "Reportes", Icons.Default.Analytics, "Reportes")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LexiaTopBar(
    currentScreen: ScreenDestination,
    userProfile: UserProfile,
    isDarkTheme: Boolean,
    isVaultUnlocked: Boolean,
    onToggleProfile: () -> Unit,
    onToggleDarkTheme: () -> Unit,
    onOpenSecurity: () -> Unit
) {
    val isDark = LocalLexiaIsDark.current
    val borderColor = if (isDark) LineGoldSoft else LineWarm
    val goldAccent = if (isDark) GoldSoft else GoldMutedInk

    Column {
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Navy700, Navy900)
                                )
                            )
                            .border(
                                width = 1.dp,
                                color = GoldSoft.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(10.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Balance,
                            contentDescription = "LexiaPy Emblem",
                            tint = GoldSoft,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "LexiaPy",
                                fontFamily = CormorantGaramondFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = GoldPrimary.copy(alpha = if (isDark) 0.18f else 0.16f),
                                border = BorderStroke(0.8.dp, GoldPrimary.copy(alpha = 0.45f)),
                                modifier = Modifier.padding(top = 1.dp)
                            ) {
                                Text(
                                    text = "PARAGUAY",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp,
                                    color = goldAccent,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "${currentScreen.title} · ${userProfile.label}",
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            },
            actions = {
                // Profile switcher button
                Card(
                    onClick = onToggleProfile,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    border = BorderStroke(1.dp, borderColor),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .testTag("toggle_profile_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Cambiar Perfil",
                            tint = goldAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (userProfile == UserProfile.ABOGADO) "Abogado" else "Ciudadano",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Security vault status button
                IconButton(
                    onClick = onOpenSecurity,
                    modifier = Modifier.testTag("security_button")
                ) {
                    Icon(
                        imageVector = if (isVaultUnlocked) Icons.Default.LockOpen else Icons.Default.Lock,
                        contentDescription = "Bóveda de Seguridad",
                        tint = if (isVaultUnlocked) {
                            if (isDark) StatusResolvedBright else StatusResolved
                        } else {
                            if (isDark) StatusUrgentBright else StatusUrgent
                        }
                    )
                }

                // Dark/Light toggle (preserves single corporate selector)
                IconButton(
                    onClick = onToggleDarkTheme,
                    modifier = Modifier.testTag("theme_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = if (isDarkTheme) "Activar modo claro" else "Activar modo oscuro",
                        tint = if (isDarkTheme) GoldSoft else Navy900
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        )
        HorizontalDivider(thickness = 1.dp, color = borderColor)
    }
}

@Composable
fun LexiaBottomNavigationBar(
    currentScreen: ScreenDestination,
    onNavigate: (ScreenDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalLexiaIsDark.current
    val borderColor = if (isDark) LineGoldSoft else LineWarm
    val barBg = if (isDark) Navy900 else MaterialTheme.colorScheme.surface
    val activePill = GoldPrimary.copy(alpha = if (isDark) 0.22f else 0.24f)
    val activeColor = if (isDark) GoldSoft else Navy900
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier = modifier) {
        HorizontalDivider(thickness = 1.dp, color = borderColor)
        NavigationBar(
            containerColor = barBg,
            tonalElevation = 0.dp
        ) {
            LexiaNavTabs.forEach { tab ->
                val selected = currentScreen == tab.destination
                NavigationBarItem(
                    selected = selected,
                    onClick = { onNavigate(tab.destination) },
                    icon = { Icon(tab.icon, contentDescription = tab.contentDescription) },
                    label = {
                        Text(
                            text = tab.label,
                            fontSize = 10.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = activeColor,
                        selectedTextColor = activeColor,
                        unselectedIconColor = inactiveColor,
                        unselectedTextColor = inactiveColor,
                        indicatorColor = activePill
                    )
                )
            }
        }
    }
}

@Composable
fun LexiaNavigationRail(
    currentScreen: ScreenDestination,
    onNavigate: (ScreenDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalLexiaIsDark.current
    val railBg = if (isDark) SidebarDark else SidebarLight
    val borderColor = if (isDark) LineGoldSoft else LineWarm
    val activePill = GoldPrimary.copy(alpha = if (isDark) 0.22f else 0.26f)
    val activeColor = if (isDark) GoldSoft else Navy900
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant

    Row(modifier = modifier.fillMaxHeight()) {
        NavigationRail(
            containerColor = railBg,
            header = {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "PLATAFORMA",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp,
                    color = if (isDark) GoldSoft else GoldDeep,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        ) {
            Column(
                modifier = Modifier.padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                LexiaNavTabs.forEach { tab ->
                    val selected = currentScreen == tab.destination
                    NavigationRailItem(
                        selected = selected,
                        onClick = { onNavigate(tab.destination) },
                        icon = { Icon(tab.icon, contentDescription = tab.contentDescription) },
                        label = {
                            Text(
                                text = tab.label,
                                fontSize = 10.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = activeColor,
                            selectedTextColor = activeColor,
                            unselectedIconColor = inactiveColor,
                            unselectedTextColor = inactiveColor,
                            indicatorColor = activePill
                        )
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(borderColor)
        )
    }
}
