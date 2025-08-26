package com.example.manga_app.MangaDetails_Data

import com.google.gson.annotations.SerializedName

data class Chapters(
    @SerializedName("server_name" ) var serverName : String?               = null,
    @SerializedName("server_data" ) var serverData : ArrayList<ServerData> = arrayListOf()
)
