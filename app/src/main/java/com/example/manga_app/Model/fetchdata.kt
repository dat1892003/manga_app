package com.example.manga_app.Model

import java.net.HttpURLConnection
import java.net.URL

class fetchdata {

    fun getJsonFromApi(apiUrl: String): String {
        val url = URL(apiUrl)
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connect()

        val inputStream = connection.inputStream
        val result = inputStream.bufferedReader().use { it.readText() }
        connection.disconnect()

        return result
    }

}