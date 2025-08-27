package com.example.manga_app.ImageChapter_Data

import com.google.gson.annotations.SerializedName

data class Respone(
    @SerializedName("status"  ) var status  : String? = null,
    @SerializedName("message" ) var message : String? = null,
    @SerializedName("data"    ) var data    : Data?   = Data()
)
