package com.example.manga_app.ImageChapter_Data

import com.google.gson.annotations.SerializedName

data class ChapterImage(
    @SerializedName("image_page" ) var imagePage : Int?    = null,
    @SerializedName("image_file" ) var imageFile : String? = null
)
