package com.example.manga_app.MangaDetails_Data

import com.google.gson.annotations.SerializedName

data class Params (
    @SerializedName("slug"            ) var slug          : String? = null,
    @SerializedName("crawl_check_url" ) var crawlCheckUrl : String? = null
)