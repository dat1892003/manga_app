package com.example.manga_app.MangaDetails_Data

import com.google.gson.annotations.SerializedName

data class Respone(
    @SerializedName("status"  ) var status  : String? = null,
    @SerializedName("message" ) var message : String? = null,
    @SerializedName("data"    ) var data    : Data?   = Data()
)
