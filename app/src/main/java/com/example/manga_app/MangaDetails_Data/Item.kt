package com.example.manga_app.MangaDetails_Data

import com.google.gson.annotations.SerializedName

data class Item(
    @SerializedName("_id"          ) var Id          : String?             = null,
    @SerializedName("name"         ) var name        : String?             = null,
    @SerializedName("slug"         ) var slug        : String?             = null,
    @SerializedName("origin_name"  ) var originName  : ArrayList<String>   = arrayListOf(),
    @SerializedName("content"      ) var content     : String?             = null,
    @SerializedName("status"       ) var status      : String?             = null,
    @SerializedName("thumb_url"    ) var thumbUrl    : String?             = null,
    @SerializedName("sub_docquyen" ) var subDocquyen : Boolean?            = null,
    @SerializedName("author"       ) var author      : ArrayList<String>   = arrayListOf(),
    @SerializedName("category"     ) var category    : ArrayList<Category> = arrayListOf(),
    @SerializedName("chapters"     ) var chapters    : ArrayList<Chapters> = arrayListOf(),
    @SerializedName("updatedAt"    ) var updatedAt   : String?             = null
)
