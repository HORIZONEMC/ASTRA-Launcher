package com.astra.launcher.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class ModrinthProject(val id:String,val slug:String,val title:String,val description:String,val downloads:Long,val iconUrl:String?)
data class ModrinthVersion(val id:String,val name:String,val versionNumber:String,val gameVersions:List<String>,val loaders:List<String>,val downloadUrl:String?)

object ModrinthApi {
    private const val BASE = "https://api.modrinth.com/v2"

    suspend fun search(query:String, limit:Int=20, projectType:String="mod"):List<ModrinthProject> = withContext(Dispatchers.IO) {
        val q=URLEncoder.encode(query.trim(),"UTF-8")
        val type=URLEncoder.encode(projectType,"UTF-8")
        val json=JSONObject(get("$BASE/search?query=$q&facets=%5B%5B%22project_type%3A$type%22%5D%5D&limit=${limit.coerceIn(1,100)}"))
        val hits=json.optJSONArray("hits") ?: return@withContext emptyList()
        (0 until hits.length()).mapNotNull { i -> hits.optJSONObject(i)?.let { p ->
            ModrinthProject(p.optString("project_id"),p.optString("slug"),p.optString("title"),p.optString("description"),p.optLong("downloads"),p.optString("icon_url").takeIf { it.isNotBlank() && it!="null" })
        } }
    }

    suspend fun versions(projectId:String, gameVersion:String?=null, loader:String?=null):List<ModrinthVersion> = withContext(Dispatchers.IO) {
        val params=mutableListOf<String>()
        if (!gameVersion.isNullOrBlank()) params += "game_versions="+URLEncoder.encode("[\"$gameVersion\"]","UTF-8")
        if (!loader.isNullOrBlank()) params += "loaders="+URLEncoder.encode("[\"$loader\"]","UTF-8")
        val suffix=if(params.isEmpty()) "" else "?"+params.joinToString("&")
        val array=JSONArray(get("$BASE/project/${URLEncoder.encode(projectId,"UTF-8")}/version$suffix"))
        (0 until array.length()).mapNotNull { i -> array.optJSONObject(i)?.let { v ->
            val fs=v.optJSONArray("files")
            val primary=(0 until (fs?.length() ?: 0)).mapNotNull { fs?.optJSONObject(it) }.firstOrNull { it.optBoolean("primary") } ?: fs?.optJSONObject(0)
            ModrinthVersion(v.optString("id"),v.optString("name"),v.optString("version_number"),v.optJSONArray("game_versions").strings(),v.optJSONArray("loaders").strings(),primary?.optString("url")?.takeIf { it.isNotBlank() && it!="null" })
        } }
    }

    private fun get(url:String):String {
        val c=URL(url).openConnection() as HttpURLConnection
        try {
            c.connectTimeout=15000; c.readTimeout=20000
            c.setRequestProperty("User-Agent","ASTRA-Launcher/0.1.0 (Android)")
            val code=c.responseCode
            val body=(if(code in 200..299)c.inputStream else c.errorStream)?.bufferedReader()?.use{it.readText()}.orEmpty()
            check(code in 200..299) { "Modrinth API HTTP $code: ${body.take(180)}" }
            return body
        } finally { c.disconnect() }
    }
}

private fun JSONArray?.strings():List<String> = if(this==null) emptyList() else (0 until length()).mapNotNull { optString(it).takeIf(String::isNotBlank) }
