package com.example.manga_app.ImageChapter_Data

import com.google.gson.annotations.SerializedName

data class Data(
    @SerializedName("domain_cdn" ) var domainCdn : String? = null,
    @SerializedName("item"       ) var item      : Item?   = Item()
)
