package com.astra.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AstraBg = Color(0xFF080711)
private val AstraPanel = Color(0xFF141022)
private val AstraPurple = Color(0xFF8B35FF)
private val AstraViolet = Color(0xFFB45CFF)
private val AstraText = Color(0xFFF5F0FF)
private val AstraMuted = Color(0xFFAAA1C2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        setContent { AstraApp() }
    }
}

@Composable
private fun AstraApp() {
    var selected by remember { mutableStateOf("Home") }
    var lowEnd by remember { mutableStateOf(true) }
    val navItems = listOf(
        "Home" to Icons.Default.Home,
        "Play" to Icons.Default.PlayArrow,
        "Versions" to Icons.Default.ViewList,
        "Mods" to Icons.Default.Extension,
        "Modpacks" to Icons.Default.Inventory2,
        "Settings" to Icons.Default.Settings
    )

    MaterialTheme(colorScheme = darkColorScheme(
        background = AstraBg,
        surface = AstraPanel,
        primary = AstraPurple,
        onBackground = AstraText,
        onSurface = AstraText
    )) {
        Row(
            Modifier.fillMaxSize().background(AstraBg).padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                Modifier.width(150.dp).fillMaxHeight()
                    .background(AstraPanel, RoundedCornerShape(18.dp)).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("✦ ASTRA", color = AstraViolet, fontSize = 25.sp, fontWeight = FontWeight.Black)
                Text("MINECRAFT LAUNCHER", color = AstraMuted, fontSize = 9.sp)
                Spacer(Modifier.height(12.dp))
                navItems.forEach { (name, icon) ->
                    NavigationItem(name, icon, selected == name) { selected = name }
                }
                Spacer(Modifier.weight(1f))
                Text("LOW-END FIRST", color = AstraViolet, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text("Preview build • 0.1.0", color = AstraMuted, fontSize = 10.sp)
            }

            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(selected.uppercase(), color = AstraText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("A lighter way to play.", color = AstraMuted, fontSize = 12.sp)
                    }
                    Text("ASTRA  /  MOBILE JAVA", color = AstraViolet, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1.7f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            Modifier.fillMaxWidth().weight(1f)
                                .background(
                                    Brush.linearGradient(listOf(Color(0xFF32105F), Color(0xFF11182F), Color(0xFF090812))),
                                    RoundedCornerShape(20.dp)
                                ).padding(20.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("ASTRA LAUNCHER", color = AstraViolet, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("Explore. Build. Survive.", color = AstraText, fontSize = 27.sp, fontWeight = FontWeight.Black)
                                Text("Minecraft Java • Lightweight Android launcher", color = AstraMuted, fontSize = 12.sp)
                                Spacer(Modifier.height(4.dp))
                                Button(
                                    onClick = { selected = "Play" },
                                    colors = ButtonDefaults.buttonColors(containerColor = AstraPurple),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("PLAY", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            InfoCard("GAME VERSION", "1.21.x", Modifier.weight(1f))
                            InfoCard("LOADER", "Fabric", Modifier.weight(1f))
                            InfoCard("DEVICE PROFILE", "Low-end", Modifier.weight(1f))
                        }
                    }

                    Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Card(colors = CardDefaults.cardColors(containerColor = AstraPanel), shape = RoundedCornerShape(18.dp)) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("PERFORMANCE", color = AstraViolet, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("RAM profile", color = AstraMuted, fontSize = 11.sp)
                                Text("Auto detect • 3–6 GB devices", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                HorizontalDivider(color = Color(0xFF33264A))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("Low-End Mode", fontWeight = FontWeight.SemiBold)
                                        Text("Use lighter defaults", color = AstraMuted, fontSize = 10.sp)
                                    }
                                    Switch(checked = lowEnd, onCheckedChange = { lowEnd = it })
                                }
                            }
                        }
                        Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = AstraPanel), shape = RoundedCornerShape(18.dp)) {
                            Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("CONTENT HUB", color = AstraViolet, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Mods • Modpacks • Resource packs", color = AstraMuted, fontSize = 11.sp)
                                ContentRow("Modrinth", "Browse compatible content")
                                ContentRow("CurseForge", "Browse where downloads are permitted")
                                Spacer(Modifier.weight(1f))
                                Text("Store integration is planned for a later build.", color = AstraMuted, fontSize = 10.sp)
                            }
                        }
                    }
                }
                Text("Preview interface only — game launching and downloads are not connected yet.", color = AstraMuted, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun NavigationItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, active: Boolean, onClick: () -> Unit) {
    NavigationDrawerItem(
        label = { Text(label, fontSize = 12.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal) },
        selected = active,
        onClick = onClick,
        icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = Color(0xFF3B176E),
            selectedTextColor = AstraText,
            selectedIconColor = AstraViolet,
            unselectedTextColor = AstraMuted,
            unselectedIconColor = AstraMuted
        ),
        modifier = Modifier.height(42.dp)
    )
}

@Composable
private fun InfoCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = AstraPanel), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, color = AstraMuted, fontSize = 9.sp)
            Text(value, color = AstraText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ContentRow(title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Extension, contentDescription = null, tint = AstraViolet, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Column {
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = AstraMuted, fontSize = 9.sp)
        }
    }
}
