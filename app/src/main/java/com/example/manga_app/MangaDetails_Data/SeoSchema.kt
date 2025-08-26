package com.example.manga_app.MangaDetails_Data

import com.google.gson.annotations.SerializedName

data class SeoSchema (
    @SerializedName("@context" ) var context : String? = null,
    @SerializedName("@type"    ) var type    : String? = null,
    @SerializedName("name"     ) var name     : String? = null,
    @SerializedName("url"      ) var url      : String? = null,
    @SerializedName("image"    ) var image    : String? = null,
    @SerializedName("director" ) var director : String? = null
)