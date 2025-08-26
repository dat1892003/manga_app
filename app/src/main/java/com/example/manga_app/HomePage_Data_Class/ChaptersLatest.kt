package com.example.manga_app.HomePage_Data_Class
import com.google.gson.annotations.SerializedName

data class ChaptersLatest(
    @SerializedName("filename"         ) var filename       : String? = null,
    @SerializedName("chapter_name"     ) var chapterName    : String? = null,
    @SerializedName("chapter_title"    ) var chapterTitle   : String? = null,
    @SerializedName("chapter_api_data" ) var chapterApiData : String? = null
)
