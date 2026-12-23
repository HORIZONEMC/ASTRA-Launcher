package com.astra.launcher.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

data class FabricLoaderVersion(val version:String,val stable:Boolean)

object FabricMetaApi {
    suspend fun loaders(gameVersion:String):List<FabricLoaderVersion> = withContext(Dispatchers.IO) {
        val safe=gameVersion.replace("/","").replace("..","")
        val c=URL("https://meta.fabricmc.net/v2/versions/loader/$safe").openConnection() as HttpURLConnection
        try {
            c.connectTimeout=15000; c.readTimeout=20000
            c.setRequestProperty("User-Agent","ASTRA-Launcher/0.1.0")
            val code=c.responseCode
            val body=(if(code in 200..299)c.inputStream else c.errorStream)?.bufferedReader()?.use{it.readText()}.orEmpty()
            check(code in 200..299) { "Fabric Meta HTTP $code: ${body.take(180)}" }
            val a=JSONArray(body)
            (0 until a.length()).mapNotNull { i -> a.optJSONObject(i)?.optJSONObject("loader")?.let { FabricLoaderVersion(it.optString("version"),it.optBoolean("stable")) } }
        } finally { c.disconnect() }
    }
}
