package com.astra.launcher.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class CurseForgeProject(val id:Long,val name:String,val summary:String,val downloadCount:Long,val websiteUrl:String,val logoUrl:String?)

object CurseForgeApi {
    private const val BASE="https://api.curseforge.com/v1"
    const val MINECRAFT_GAME_ID=432
    const val MOD_CLASS_ID=6
    const val MODPACK_CLASS_ID=4471

    suspend fun search(apiKey:String,query:String,classId:Int=MOD_CLASS_ID,gameVersion:String?=null,pageSize:Int=20):List<CurseForgeProject> = withContext(Dispatchers.IO) {
        require(apiKey.isNotBlank()) { "Configure your CurseForge API key in ASTRA settings." }
        val params=mutableListOf("gameId=$MINECRAFT_GAME_ID","classId=$classId","searchFilter="+URLEncoder.encode(query.trim(),"UTF-8"),"pageSize=${pageSize.coerceIn(1,50)}")
        if(!gameVersion.isNullOrBlank()) params += "gameVersion="+URLEncoder.encode(gameVersion,"UTF-8")
        val c=URL("$BASE/mods?${params.joinToString("&")}").openConnection() as HttpURLConnection
        try {
            c.connectTimeout=15000; c.readTimeout=20000
            c.setRequestProperty("x-api-key",apiKey)
            c.setRequestProperty("Accept","application/json")
            val code=c.responseCode
            val body=(if(code in 200..299)c.inputStream else c.errorStream)?.bufferedReader()?.use{it.readText()}.orEmpty()
            check(code in 200..299) { "CurseForge API HTTP $code: ${body.take(180)}" }
            val a=JSONObject(body).optJSONArray("data") ?: return@withContext emptyList()
            (0 until a.length()).mapNotNull { i -> a.optJSONObject(i)?.let { p ->
                CurseForgeProject(p.optLong("id"),p.optString("name"),p.optString("summary"),p.optLong("downloadCount"),p.optJSONObject("links")?.optString("websiteUrl").orEmpty(),p.optJSONObject("logo")?.optString("url")?.takeIf { it.isNotBlank() && it!="null" })
            } }
        } finally { c.disconnect() }
    }
}
