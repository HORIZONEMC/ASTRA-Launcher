package com.astra.launcher

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.astra.launcher.data.FabricLoaderVersion
import com.astra.launcher.data.FabricMetaApi
import com.astra.launcher.data.ModrinthApi
import com.astra.launcher.data.ModrinthProject
import com.astra.launcher.data.ModrinthVersion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun ModsBrowserScreen(selectedVersion: String) {
    var query by remember { mutableStateOf("") }
    var projects by remember { mutableStateOf<List<ModrinthProject>>(emptyList()) }
    var loaders by remember { mutableStateOf<List<FabricLoaderVersion>>(emptyList()) }
    var projectVersions by remember { mutableStateOf<List<ModrinthVersion>>(emptyList()) }
    var selectedProject by remember { mutableStateOf<ModrinthProject?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(selectedVersion) {
        try { loaders = FabricMetaApi.loaders(selectedVersion) }
        catch (_: Exception) { loaders = emptyList() }
    }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("MODRINTH MOD BROWSER", style = MaterialTheme.typography.titleMedium)
        Text("Minecraft $selectedVersion • Fabric loader metadata", style = MaterialTheme.typography.bodySmall)
        Text(
            if (loaders.isEmpty()) "Fabric loader list unavailable or still loading."
            else "Latest stable Fabric: " + (loaders.firstOrNull { it.stable }?.version ?: loaders.first().version),
            style = MaterialTheme.typography.bodySmall
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                modifier = Modifier.weight(1f), singleLine = true, label = { Text("Search mods") }
            )
            Button(enabled = query.isNotBlank() && !loading, onClick = {
                scope.launch {
                    loading = true; error = null; selectedProject = null; projectVersions = emptyList()
                    try { projects = ModrinthApi.search(query) }
                    catch (e: Exception) {
                        if (e is CancellationException) throw e
                        error = e.message ?: "Modrinth search failed"
                    } finally { loading = false }
                }
            }) { Text("SEARCH") }
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        if (loading) CircularProgressIndicator()
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(projects, key = { it.id }) { project ->
                Card(
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(project.title, style = MaterialTheme.typography.titleSmall)
                        Text(project.description, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                        Text("${project.downloads} downloads", style = MaterialTheme.typography.labelSmall)
                        Button(enabled = !loading, onClick = {
                            selectedProject = project
                            scope.launch {
                                loading = true; error = null
                                try {
                                    projectVersions = ModrinthApi.versions(project.id, gameVersion = selectedVersion, loader = "fabric")
                                } catch (e: Exception) {
                                    if (e is CancellationException) throw e
                                    error = e.message ?: "Could not load mod versions"
                                } finally { loading = false }
                            }
                        }) { Text(if (selectedProject?.id == project.id) "REFRESH VERSIONS" else "VIEW COMPATIBLE VERSIONS") }
                        if (selectedProject?.id == project.id) {
                            if (projectVersions.isEmpty()) {
                                Text("No compatible versions found yet.", style = MaterialTheme.typography.bodySmall)
                            } else {
                                projectVersions.take(5).forEach { version ->
                                    Text("${version.versionNumber} • ${version.loaders.joinToString()}", style = MaterialTheme.typography.bodySmall)
                                }
                                Text("Downloads are not installed by this browser yet.", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
