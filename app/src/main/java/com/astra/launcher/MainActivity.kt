package com.astra.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.ensureActive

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
    val context = androidx.compose.ui.platform.LocalContext.current
    val preferences = remember {
        context.getSharedPreferences("astra_launcher", android.content.Context.MODE_PRIVATE)
    }
    var showWelcome by remember {
        mutableStateOf(!preferences.getBoolean("welcome_credits_seen", false))
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = AstraBg,
        surface = AstraPanel,
        primary = AstraPurple,
        onBackground = AstraText,
        onSurface = AstraText
    )) {
        if (showWelcome) {
            WelcomeCreditsScreen {
                preferences.edit().putBoolean("welcome_credits_seen", true).apply()
                showWelcome = false
            }
        } else {
            AstraHomeScreen()
        }
    }
}

@Composable
private fun WelcomeCreditsScreen(onContinue: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(
            Brush.linearGradient(listOf(Color(0xFF080711), Color(0xFF21103D), Color(0xFF080711)))
        ).padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(0.78f),
            colors = CardDefaults.cardColors(containerColor = AstraPanel),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("✦ ASTRA", color = AstraViolet, fontSize = 34.sp, fontWeight = FontWeight.Black)
                Text("WELCOME TO ASTRA LAUNCHER", color = AstraText, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("A lighter way to play.", color = AstraMuted, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = Color(0xFF493064))
                Text("CREDITS", color = AstraViolet, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text("Created by HORIZONEMC", color = AstraText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text("Developed with assistance from ChatGPT", color = AstraMuted, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onContinue,
                    colors = ButtonDefaults.buttonColors(containerColor = AstraPurple),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("CONTINUE", fontWeight = FontWeight.Bold)
                }
                Text("Thank you for trying ASTRA.", color = AstraMuted, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun AstraHomeScreen() {
    var selected by remember { mutableStateOf("Home") }
    val context = androidx.compose.ui.platform.LocalContext.current
    val preferences = remember {
        context.getSharedPreferences("astra_launcher", android.content.Context.MODE_PRIVATE)
    }
    var lowEnd by remember {
        mutableStateOf(preferences.getBoolean("low_end_mode", true))
    }
    var selectedVersion by remember {
        mutableStateOf(preferences.getString("selected_game_version", "1.21.11") ?: "1.21.11")
    }
    val totalRamGb = remember {
        val activityManager = context.getSystemService(android.content.Context.ACTIVITY_SERVICE) as android.app.ActivityManager
        val memoryInfo = android.app.ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)
        (memoryInfo.totalMem / (1024L * 1024L * 1024L)).toInt().coerceAtLeast(1)
    }
    val deviceProfile = when {
        totalRamGb <= 4 -> "Low-end"
        totalRamGb <= 6 -> "Balanced"
        else -> "High-memory"
    }
    val navItems = listOf(
        "Home" to Icons.Default.Home,
        "Play" to Icons.Default.PlayArrow,
        "Versions" to Icons.Default.ViewList,
        "Mods" to Icons.Default.Extension,
        "Modpacks" to Icons.Default.Inventory2,
        "Settings" to Icons.Default.Settings
    )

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

            if (selected == "Versions") {
                VersionManagerScreen(
                    selectedVersion = selectedVersion,
                    onVersionSelected = { version ->
                        selectedVersion = version
                        preferences.edit().putString("selected_game_version", version).apply()
                    }
                )
            } else if (selected == "Play") {
                PlayModeScreen(selectedVersion = selectedVersion)
            } else {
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
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("ASTRA  /  JAVA EDITION", color = AstraViolet, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.weight(1f))
                                Surface(color = Color(0xFF38204F), shape = RoundedCornerShape(30.dp)) {
                                    Text("EARLY ACCESS", color = Color(0xFFD8B8FF), fontSize = 9.sp, fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                                }
                            }
                            Text("Your next\nMinecraft world.", color = AstraText, fontSize = 29.sp, lineHeight = 32.sp, fontWeight = FontWeight.Black)
                            Text("A lightweight Java launcher, built for Android.", color = AstraMuted, fontSize = 12.sp)
                            Spacer(Modifier.height(3.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(color = Color(0xFF171126), shape = RoundedCornerShape(10.dp)) {
                                    Row(Modifier.padding(horizontal = 11.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.SportsEsports, contentDescription = null, tint = AstraViolet, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(selectedVersion, color = AstraText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Button(
                                    onClick = { selected = "Versions" },
                                    colors = ButtonDefaults.buttonColors(containerColor = AstraPurple),
                                    shape = RoundedCornerShape(11.dp)
                                ) {
                                    Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("SET UP GAME", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                            Text("GAME LAUNCHING IS STILL IN DEVELOPMENT", color = Color(0xFFFFD28A), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        InfoCard("GAME VERSION", selectedVersion, Modifier.weight(1f))
                        InfoCard("LOADER", "Fabric", Modifier.weight(1f))
                        InfoCard("DEVICE PROFILE", deviceProfile, Modifier.weight(1f))
                    }
                }

                Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Card(colors = CardDefaults.cardColors(containerColor = AstraPanel), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("PERFORMANCE", color = AstraViolet, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("RAM profile", color = AstraMuted, fontSize = 11.sp)
                            Text("Detected device RAM • ~" + totalRamGb + " GB", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            HorizontalDivider(color = Color(0xFF33264A))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("Low-End Mode", fontWeight = FontWeight.SemiBold)
                                    Text("Use lighter defaults", color = AstraMuted, fontSize = 10.sp)
                                }
                                Switch(checked = lowEnd, onCheckedChange = { enabled ->
                                    lowEnd = enabled
                                    preferences.edit().putBoolean("low_end_mode", enabled).apply()
                                })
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
            }
            Text("ASTRA PREVIEW  •  Launcher setup is active; Minecraft launching is not ready yet.", color = AstraMuted, fontSize = 10.sp)
        }
    }
}

private data class MinecraftVersion(val id: String, val type: String, val metadataUrl: String)

@Composable
private fun VersionManagerScreen(
    selectedVersion: String,
    onVersionSelected: (String) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var versions by remember { mutableStateOf<List<MinecraftVersion>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("All") }
    var downloadingVersion by remember { mutableStateOf<String?>(null) }
    var downloadProgress by remember { mutableStateOf(0f) }
    var downloadStatus by remember { mutableStateOf("Ready") }
    var downloadJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var downloadedFiles by remember { mutableStateOf(setOf<String>()) }
    var installingLibraries by remember { mutableStateOf(false) }
    var libraryProgress by remember { mutableStateOf(0f) }
    var libraryStatus by remember { mutableStateOf("Libraries not installed") }
    var libraryJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var installingAssets by remember { mutableStateOf(false) }
    var assetProgress by remember { mutableStateOf(0f) }
    var assetStatus by remember { mutableStateOf("Assets not installed") }
    var assetJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    val categories = listOf("All", "Release", "Snapshot", "Beta", "Alpha")

    fun clientFile(id: String) = java.io.File(context.filesDir, "minecraft/versions/" + id + "/" + id + ".jar")

    LaunchedEffect(Unit) {
        downloadedFiles = versionsDirectoryIds(context)
        loading = true
        loadError = false
        try {
            versions = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                val connection = java.net.URL("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json").openConnection() as java.net.HttpURLConnection
                try {
                    connection.connectTimeout = 15000
                    connection.readTimeout = 20000
                    connection.setRequestProperty("User-Agent", "ASTRA-Launcher/0.1")
                    val body = connection.inputStream.bufferedReader().use { it.readText() }
                    val array = org.json.JSONObject(body).getJSONArray("versions")
                    buildList {
                        for (i in 0 until array.length()) {
                            val item = array.getJSONObject(i)
                            add(MinecraftVersion(item.getString("id"), item.getString("type"), item.getString("url")))
                        }
                    }
                } finally {
                    connection.disconnect()
                }
            }
        } catch (_: Exception) {
            loadError = true
        } finally {
            loading = false
        }
    }

    fun displayType(type: String): String = when (type) {
        "release" -> "Release"
        "snapshot" -> "Snapshot"
        "old_beta" -> "Beta"
        "old_alpha" -> "Alpha"
        else -> type
    }

    fun startClientDownload(version: MinecraftVersion) {
        if (downloadJob?.isActive == true) return
        onVersionSelected(version.id)
        downloadingVersion = version.id
        downloadProgress = 0f
        downloadStatus = "Preparing " + version.id + "..."
        downloadJob = scope.launch {
            val target = clientFile(version.id)
            val temp = java.io.File(target.parentFile, target.name + ".part")
            try {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    val metadataConnection = java.net.URL(version.metadataUrl).openConnection() as java.net.HttpURLConnection
                    val metadataText = try {
                        metadataConnection.connectTimeout = 15000
                        metadataConnection.readTimeout = 20000
                        metadataConnection.setRequestProperty("User-Agent", "ASTRA-Launcher/0.1")
                        metadataConnection.inputStream.bufferedReader().use { it.readText() }
                    } finally {
                        metadataConnection.disconnect()
                    }
                    val clientInfo = org.json.JSONObject(metadataText).getJSONObject("downloads").getJSONObject("client")
                    val clientUrl = clientInfo.getString("url")
                    val expectedSha1 = clientInfo.optString("sha1", "")
                    val expectedSize = clientInfo.optLong("size", -1L)
                    target.parentFile?.mkdirs()
                    val connection = java.net.URL(clientUrl).openConnection() as java.net.HttpURLConnection
                    try {
                        connection.connectTimeout = 15000
                        connection.readTimeout = 30000
                        connection.setRequestProperty("User-Agent", "ASTRA-Launcher/0.1")
                        val responseCode = connection.responseCode
                        if (responseCode !in 200..299) {
                            throw java.io.IOException("Minecraft download server returned HTTP " + responseCode)
                        }
                        val total = connection.contentLengthLong
                        connection.inputStream.use { input ->
                            temp.outputStream().buffered().use { output ->
                                val buffer = ByteArray(65536)
                                var received = 0L
                                while (true) {
                                    kotlin.coroutines.coroutineContext.ensureActive()
                                    val count = input.read(buffer)
                                    if (count < 0) break
                                    output.write(buffer, 0, count)
                                    received += count
                                    if (total > 0L && received % 262144L < count) {
                                        val fraction = (received.toFloat() / total).coerceIn(0f, 1f)
                                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                            downloadProgress = fraction
                                            downloadStatus = "Downloading " + version.id + ": " + (fraction * 100).toInt() + "%"
                                        }
                                    }
                                }
                            }
                        }
                        if (expectedSize > 0L && temp.length() != expectedSize) {
                            throw java.io.IOException("Downloaded file size does not match Mojang metadata")
                        }
                        if (expectedSha1.isNotBlank()) {
                            val digest = java.security.MessageDigest.getInstance("SHA-1")
                            temp.inputStream().buffered().use { fileInput ->
                                val hashBuffer = ByteArray(65536)
                                while (true) {
                                    kotlin.coroutines.coroutineContext.ensureActive()
                                    val hashCount = fileInput.read(hashBuffer)
                                    if (hashCount < 0) break
                                    digest.update(hashBuffer, 0, hashCount)
                                }
                            }
                            val actualSha1 = digest.digest().joinToString("") { byte -> "%02x".format(byte) }
                            if (!actualSha1.equals(expectedSha1, ignoreCase = true)) {
                                throw java.io.IOException("Client JAR checksum verification failed")
                            }
                        }
                    } finally {
                        connection.disconnect()
                    }
                    if (!temp.exists() || temp.length() == 0L) {
                        throw java.io.IOException("Downloaded client JAR is empty")
                    }
                    if (!temp.renameTo(target)) {
                        temp.copyTo(target, overwrite = true)
                        temp.delete()
                    }
                    if (!target.exists() || target.length() == 0L) {
                        throw java.io.IOException("Client JAR could not be saved")
                    }
                }
                downloadedFiles = downloadedFiles + version.id
                downloadProgress = 1f
                downloadStatus = "Client file saved for " + version.id
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                temp.delete()
                downloadStatus = "Download cancelled"
                throw cancelled
            } catch (error: Exception) {
                temp.delete()
                downloadStatus = "Download failed: " + (error.message ?: "network error")
            } finally {
                downloadingVersion = null
            }
        }
    }

    fun startLibraryInstall(version: MinecraftVersion) {
        if (installingLibraries || installingAssets || downloadingVersion != null) return
        onVersionSelected(version.id)
        installingLibraries = true
        libraryProgress = 0f
        libraryStatus = "Reading " + version.id + " metadata..."
        libraryJob = scope.launch {
            try {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    val metadataConnection = java.net.URL(version.metadataUrl).openConnection() as java.net.HttpURLConnection
                    val metadataText = try {
                        metadataConnection.connectTimeout = 15000
                        metadataConnection.readTimeout = 20000
                        metadataConnection.setRequestProperty("User-Agent", "ASTRA-Launcher/0.1")
                        if (metadataConnection.responseCode !in 200..299) throw java.io.IOException("Version metadata HTTP " + metadataConnection.responseCode)
                        metadataConnection.inputStream.bufferedReader().use { it.readText() }
                    } finally { metadataConnection.disconnect() }
                    val metadata = org.json.JSONObject(metadataText)
                    val libraries = metadata.optJSONArray("libraries") ?: org.json.JSONArray()
                    val allowed = mutableListOf<Pair<String, org.json.JSONObject>>()
                    for (i in 0 until libraries.length()) {
                        val library = libraries.getJSONObject(i)
                        val rules = library.optJSONArray("rules")
                        var permitted = rules == null
                        if (rules != null) {
                            for (j in 0 until rules.length()) {
                                val rule = rules.getJSONObject(j)
                                val os = rule.optJSONObject("os")
                                val osName = os?.optString("name", "") ?: ""
                                val arch = os?.optString("arch", "") ?: ""
                                val osMatches = osName.isBlank() || osName == "linux"
                                val archMatches = arch.isBlank() || arch == "aarch64" || arch == "arm64"
                                if (osMatches && archMatches) permitted = rule.optString("action") == "allow"
                            }
                        }
                        if (!permitted) continue
                        val artifact = library.optJSONObject("downloads")?.optJSONObject("artifact") ?: continue
                        val path = artifact.optString("path", "")
                        val url = artifact.optString("url", "")
                        if (path.isBlank() || url.isBlank() || path.startsWith("/") || path.split('/').any { it == ".." }) continue
                        allowed.add(path to artifact)
                    }
                    val librariesRoot = java.io.File(context.filesDir, "minecraft/libraries")
                    librariesRoot.mkdirs()
                    val total = allowed.size
                    var completed = 0
                    for ((relativePath, artifact) in allowed) {
                        kotlin.coroutines.coroutineContext.ensureActive()
                        val destination = java.io.File(librariesRoot, relativePath)
                        if (!destination.canonicalPath.startsWith(librariesRoot.canonicalPath + java.io.File.separator)) {
                            throw java.io.IOException("Unsafe library path rejected")
                        }
                        val expectedSize = artifact.optLong("size", -1L)
                        val expectedSha1 = artifact.optString("sha1", "")
                        val alreadyValid = destination.isFile && destination.length() > 0L &&
                            (expectedSize <= 0L || destination.length() == expectedSize) &&
                            (expectedSha1.isBlank() || sha1File(destination).equals(expectedSha1, true))
                        if (!alreadyValid) {
                            destination.parentFile?.mkdirs()
                            val temporary = java.io.File(destination.parentFile, destination.name + ".part")
                            val connection = java.net.URL(artifact.getString("url")).openConnection() as java.net.HttpURLConnection
                            try {
                                connection.connectTimeout = 15000
                                connection.readTimeout = 30000
                                connection.setRequestProperty("User-Agent", "ASTRA-Launcher/0.1")
                                if (connection.responseCode !in 200..299) throw java.io.IOException("Library download HTTP " + connection.responseCode)
                                connection.inputStream.use { input ->
                                    temporary.outputStream().buffered().use { output ->
                                        val buffer = ByteArray(32768)
                                        while (true) {
                                            kotlin.coroutines.coroutineContext.ensureActive()
                                            val count = input.read(buffer)
                                            if (count < 0) break
                                            output.write(buffer, 0, count)
                                        }
                                    }
                                }
                            } finally { connection.disconnect() }
                            if (!temporary.isFile || temporary.length() == 0L ||
                                (expectedSize > 0L && temporary.length() != expectedSize) ||
                                (expectedSha1.isNotBlank() && !sha1File(temporary).equals(expectedSha1, true))) {
                                temporary.delete()
                                throw java.io.IOException("Library verification failed: " + relativePath)
                            }
                            if (!temporary.renameTo(destination)) {
                                temporary.copyTo(destination, overwrite = true)
                                temporary.delete()
                            }
                        }
                        completed++
                        val progress = if (total == 0) 1f else completed.toFloat() / total
                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                            libraryProgress = progress
                            libraryStatus = "Libraries: " + completed + "/" + total
                        }
                    }
                    val versionDir = java.io.File(context.filesDir, "minecraft/versions/" + version.id)
                    versionDir.mkdirs()
                    java.io.File(versionDir, version.id + ".json").writeText(metadataText)
                }
                libraryProgress = 1f
                libraryStatus = "Libraries installed for " + version.id
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                libraryStatus = "Library installation cancelled"
                throw cancelled
            } catch (error: Exception) {
                libraryStatus = "Library install failed: " + (error.message ?: "unknown error")
            } finally {
                installingLibraries = false
            }
        }
    }

    fun startAssetInstall(version: MinecraftVersion) {
        if (installingAssets || installingLibraries || downloadingVersion != null) return
        onVersionSelected(version.id)
        installingAssets = true
        assetProgress = 0f
        assetStatus = "Reading asset index..."
        assetJob = scope.launch {
            try {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    val metadataConnection = java.net.URL(version.metadataUrl).openConnection() as java.net.HttpURLConnection
                    val metadataText = try {
                        metadataConnection.connectTimeout = 15000
                        metadataConnection.readTimeout = 20000
                        metadataConnection.setRequestProperty("User-Agent", "ASTRA-Launcher/0.1")
                        if (metadataConnection.responseCode !in 200..299) throw java.io.IOException("Version metadata HTTP " + metadataConnection.responseCode)
                        metadataConnection.inputStream.bufferedReader().use { it.readText() }
                    } finally { metadataConnection.disconnect() }
                    val metadata = org.json.JSONObject(metadataText)
                    val assetInfo = metadata.optJSONObject("assetIndex") ?: throw java.io.IOException("This version has no asset index")
                    val indexId = assetInfo.getString("id")
                    val indexUrl = assetInfo.getString("url")
                    val indexConnection = java.net.URL(indexUrl).openConnection() as java.net.HttpURLConnection
                    val indexText = try {
                        indexConnection.connectTimeout = 15000
                        indexConnection.readTimeout = 20000
                        indexConnection.setRequestProperty("User-Agent", "ASTRA-Launcher/0.1")
                        if (indexConnection.responseCode !in 200..299) throw java.io.IOException("Asset index HTTP " + indexConnection.responseCode)
                        indexConnection.inputStream.bufferedReader().use { it.readText() }
                    } finally { indexConnection.disconnect() }
                    val indexesRoot = java.io.File(context.filesDir, "minecraft/assets/indexes")
                    indexesRoot.mkdirs()
                    java.io.File(indexesRoot, indexId + ".json").writeText(indexText)
                    val objects = org.json.JSONObject(indexText).getJSONObject("objects")
                    val assetsRoot = java.io.File(context.filesDir, "minecraft/assets/objects")
                    assetsRoot.mkdirs()
                    val total = objects.length()
                    var completed = 0
                    val iterator = objects.keys()
                    while (iterator.hasNext()) {
                        kotlin.coroutines.coroutineContext.ensureActive()
                        val logicalName = iterator.next()
                        val item = objects.getJSONObject(logicalName)
                        val hash = item.getString("hash").lowercase()
                        if (!hash.matches(Regex("[0-9a-f]{40}"))) throw java.io.IOException("Invalid asset hash in index")
                        val size = item.optLong("size", -1L)
                        val folder = java.io.File(assetsRoot, hash.substring(0, 2))
                        folder.mkdirs()
                        val destination = java.io.File(folder, hash)
                        val valid = destination.isFile && destination.length() > 0L &&
                            (size < 0L || destination.length() == size) && sha1File(destination).equals(hash, true)
                        if (!valid) {
                            val temporary = java.io.File(folder, hash + ".part")
                            val connection = java.net.URL("https://resources.download.minecraft.net/" + hash.substring(0, 2) + "/" + hash)
                                .openConnection() as java.net.HttpURLConnection
                            try {
                                connection.connectTimeout = 15000
                                connection.readTimeout = 30000
                                connection.setRequestProperty("User-Agent", "ASTRA-Launcher/0.1")
                                if (connection.responseCode !in 200..299) throw java.io.IOException("Asset download HTTP " + connection.responseCode)
                                connection.inputStream.use { input ->
                                    temporary.outputStream().buffered().use { output ->
                                        val buffer = ByteArray(32768)
                                        while (true) {
                                            kotlin.coroutines.coroutineContext.ensureActive()
                                            val count = input.read(buffer)
                                            if (count < 0) break
                                            output.write(buffer, 0, count)
                                        }
                                    }
                                }
                            } finally { connection.disconnect() }
                            if (!temporary.isFile || temporary.length() == 0L ||
                                (size >= 0L && temporary.length() != size) || !sha1File(temporary).equals(hash, true)) {
                                temporary.delete()
                                throw java.io.IOException("Asset verification failed: " + logicalName)
                            }
                            if (!temporary.renameTo(destination)) {
                                temporary.copyTo(destination, overwrite = true)
                                temporary.delete()
                            }
                        }
                        completed++
                        if (completed % 10 == 0 || completed == total) {
                            val progress = if (total == 0) 1f else completed.toFloat() / total
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                assetProgress = progress
                                assetStatus = "Assets: " + completed + "/" + total
                            }
                        }
                    }
                    val versionDir = java.io.File(context.filesDir, "minecraft/versions/" + version.id)
                    versionDir.mkdirs()
                    java.io.File(versionDir, version.id + ".json").writeText(metadataText)
                }
                assetProgress = 1f
                assetStatus = "Assets installed for " + version.id
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                assetStatus = "Asset installation cancelled"
                throw cancelled
            } catch (error: Exception) {
                assetStatus = "Asset install failed: " + (error.message ?: "unknown error")
            } finally {
                installingAssets = false
            }
        }
    }

    val filtered = versions.filter { version ->
        version.id.contains(search.trim(), ignoreCase = true) &&
            (category == "All" || displayType(version.type) == category)
    }

    Card(
        modifier = Modifier.fillMaxWidth().fillMaxHeight(0.88f),
        colors = CardDefaults.cardColors(containerColor = AstraPanel),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("ALL MINECRAFT VERSIONS", color = AstraViolet, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("Official Mojang version manifest", color = AstraMuted, fontSize = 10.sp)
                }
                Text(versions.size.toString() + " versions", color = AstraMuted, fontSize = 10.sp)
            }
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Search version (e.g. 1.21.11)") },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AstraViolet, focusedLabelColor = AstraViolet)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                categories.forEach { item ->
                    FilterChip(selected = category == item, onClick = { category = item }, label = { Text(item, fontSize = 9.sp) })
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Selected: " + selectedVersion, color = AstraText, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                if (downloadingVersion != null) {
                    TextButton(onClick = { downloadJob?.cancel() }) {
                        Text("CANCEL", color = Color(0xFFFF8A8A), fontSize = 10.sp)
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    enabled = !installingLibraries && !installingAssets && downloadingVersion == null && !loading && versions.any { it.id == selectedVersion },
                    onClick = { versions.firstOrNull { it.id == selectedVersion }?.let { startLibraryInstall(it) } },
                    colors = ButtonDefaults.buttonColors(containerColor = AstraPurple)
                ) { Text("INSTALL LIBRARIES", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                if (installingLibraries) {
                    TextButton(onClick = { libraryJob?.cancel() }) { Text("CANCEL", color = Color(0xFFFF8A8A), fontSize = 10.sp) }
                }
            }
            if (installingLibraries || libraryStatus != "Libraries not installed") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(libraryStatus, color = AstraMuted, fontSize = 10.sp, maxLines = 2)
                    if (installingLibraries) LinearProgressIndicator(
                        progress = { libraryProgress },
                        modifier = Modifier.fillMaxWidth(),
                        color = AstraViolet,
                        trackColor = Color(0xFF33264A)
                    )
                }
            }
            val selectedAssetEntry = versions.firstOrNull { it.id == selectedVersion }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    enabled = selectedAssetEntry != null && !installingAssets && !installingLibraries && downloadingVersion == null,
                    onClick = { selectedAssetEntry?.let { startAssetInstall(it) } },
                    colors = ButtonDefaults.buttonColors(containerColor = AstraPurple),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.FolderDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(if (installingAssets) "INSTALLING ASSETS..." else "INSTALL ASSETS", fontSize = 10.sp)
                }
                if (installingAssets) {
                    TextButton(onClick = { assetJob?.cancel() }) { Text("CANCEL", color = Color(0xFFFF8A8A), fontSize = 10.sp) }
                }
            }
            if (installingAssets || assetStatus != "Assets not installed") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(assetStatus, color = AstraMuted, fontSize = 10.sp, maxLines = 2)
                    if (installingAssets) LinearProgressIndicator(
                        progress = { assetProgress },
                        modifier = Modifier.fillMaxWidth(),
                        color = AstraViolet,
                        trackColor = Color(0xFF33264A)
                    )
                }
            }
            if (downloadingVersion != null || downloadStatus != "Ready") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(downloadStatus, color = AstraMuted, fontSize = 10.sp, maxLines = 2)
                    if (downloadingVersion != null) {
                        LinearProgressIndicator(
                            progress = { downloadProgress },
                            modifier = Modifier.fillMaxWidth(),
                            color = AstraViolet,
                            trackColor = Color(0xFF33264A)
                        )
                    }
                }
            }
            val selectedEntry = versions.firstOrNull { it.id == selectedVersion }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    enabled = selectedEntry != null && !installingLibraries && !installingAssets && downloadingVersion == null,
                    onClick = { selectedEntry?.let { startLibraryInstall(it) } },
                    colors = ButtonDefaults.buttonColors(containerColor = AstraPurple),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(if (installingLibraries) "INSTALLING LIBRARIES..." else "INSTALL LIBRARIES", fontSize = 10.sp)
                }
                if (installingLibraries) {
                    TextButton(onClick = { libraryJob?.cancel() }) {
                        Text("CANCEL", color = Color(0xFFFF8A8A), fontSize = 10.sp)
                    }
                }
            }
            if (libraryStatus != "Libraries not installed") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(libraryStatus, color = AstraMuted, fontSize = 10.sp, maxLines = 2)
                    if (installingLibraries) {
                        LinearProgressIndicator(
                            progress = { libraryProgress },
                            modifier = Modifier.fillMaxWidth(),
                            color = AstraViolet,
                            trackColor = Color(0xFF33264A)
                        )
                    }
                }
            }
            when {
                loading -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AstraViolet)
                }
                loadError -> Column(Modifier.fillMaxWidth().weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text("Couldn't load the official version list.", color = AstraText)
                    Text("Check your internet connection and reopen Versions.", color = AstraMuted, fontSize = 10.sp)
                }
                filtered.isEmpty() -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text("No matching versions found.", color = AstraMuted)
                }
                else -> LazyColumn(Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(filtered, key = { it.id }) { version ->
                        val active = version.id == selectedVersion
                        val downloaded = version.id in downloadedFiles || clientFile(version.id).exists()
                        Row(
                            Modifier.fillMaxWidth()
                                .background(if (active) Color(0xFF2B1744) else Color(0xFF0D0A16), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(version.id, color = AstraText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(displayType(version.type) + if (downloaded) " • Client saved" else "", color = AstraMuted, fontSize = 9.sp)
                            }
                            if (!active) {
                                TextButton(onClick = { onVersionSelected(version.id) }) {
                                    Text("SELECT", color = AstraMuted, fontSize = 9.sp)
                                }
                            }
                            TextButton(enabled = downloadingVersion == null, onClick = { startClientDownload(version) }) {
                                Text(if (downloaded) "REDOWNLOAD" else "GET CLIENT", color = AstraViolet, fontSize = 9.sp)
                            }
                        }
                    }
                }
            }
            Text("Downloads the official client JAR into ASTRA private app storage. This is not yet a complete playable installation; libraries, assets and runtime are still required.", color = AstraMuted, fontSize = 9.sp)
        }
    }
}

private fun sha1File(file: java.io.File): String {
    val digest = java.security.MessageDigest.getInstance("SHA-1")
    file.inputStream().buffered().use { input ->
        val buffer = ByteArray(65536)
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            digest.update(buffer, 0, count)
        }
    }
    return digest.digest().joinToString("") { byte -> "%02x".format(byte) }
}

private fun versionsDirectoryIds(context: android.content.Context): Set<String> {
    val directory = java.io.File(context.filesDir, "minecraft/versions")
    return directory.listFiles()?.filter { folder ->
        folder.isDirectory && java.io.File(folder, folder.name + ".jar").exists()
    }?.map { it.name }?.toSet() ?: emptySet()
}

@Composable
private fun PlayModeScreen(selectedVersion: String) {
    var selectedMode by remember { mutableStateOf("Singleplayer") }
    val modes = listOf(
        Triple("Singleplayer", "Play your own worlds", Icons.Default.Person),
        Triple("Multiplayer", "Join Java servers with an IP address", Icons.Default.Groups),
        Triple("Realms", "Play on official Minecraft Realms", Icons.Default.Public)
    )
    Card(
        modifier = Modifier.fillMaxWidth().fillMaxHeight(0.88f),
        colors = CardDefaults.cardColors(containerColor = AstraPanel),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            Modifier.fillMaxSize().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("CHOOSE YOUR WAY TO PLAY", color = AstraViolet, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text("One launcher. Three ways to explore.", color = AstraText, fontSize = 22.sp, fontWeight = FontWeight.Black)
            Text("Selected Minecraft version: $selectedVersion", color = AstraMuted, fontSize = 11.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                modes.forEach { (name, subtitle, icon) ->
                    Card(
                        modifier = Modifier.weight(1f),
                        onClick = { selectedMode = name },
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedMode == name) Color(0xFF321957) else Color(0xFF0D0A16)
                        ),
                        border = if (selectedMode == name) androidx.compose.foundation.BorderStroke(1.dp, AstraViolet) else null,
                        shape = RoundedCornerShape(15.dp)
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(13.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(icon, contentDescription = null, tint = AstraViolet, modifier = Modifier.size(25.dp))
                            Text(name, color = AstraText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(subtitle, color = AstraMuted, fontSize = 10.sp, minLines = 2)
                            if (selectedMode == name) {
                                Text("SELECTED", color = AstraViolet, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            Card(
                modifier = Modifier.fillMaxWidth().weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0D0A16)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    Modifier.fillMaxSize().padding(15.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(selectedMode.uppercase(), color = AstraViolet, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(
                        when (selectedMode) {
                            "Singleplayer" -> "Your worlds will appear here. Create, manage and launch local Minecraft worlds."
                            "Multiplayer" -> "A server list with Add Server, Direct Connect, saved addresses and multiplayer status will live here."
                            else -> "Connect an official Microsoft account to view and join your Minecraft Java Realms."
                        },
                        color = AstraText,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.weight(1f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFFFFD28A), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("Game runtime and launch engine are still being built. These modes are UI previews, not playable yet.", color = Color(0xFFFFD28A), fontSize = 10.sp)
                    }
                }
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
