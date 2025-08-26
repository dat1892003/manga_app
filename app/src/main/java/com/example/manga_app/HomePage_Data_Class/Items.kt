package com.example.manga_app.HomePage_Data_Class

import com.google.gson.annotations.SerializedName

data class Items(
    @SerializedName("_id"            ) var Id             : String?                   = null,
    @SerializedName("name"           ) var name           : String?                   = null,
    @SerializedName("slug"           ) var slug           : String?                   = null,
    @SerializedName("origin_name"    ) var originName     : ArrayList<String>         = arrayListOf(),
    @SerializedName("status"         ) var status         : String?                   = null,
    @SerializedName("thumb_url"      ) var thumbUrl       : String?                   = null,
    @SerializedName("sub_docquyen"   ) var subDocquyen    : Boolean?                  = null,
    @SerializedName("category"       ) var category       : ArrayList<Category>       = arrayListOf(),
    @SerializedName("updatedAt"      ) var updatedAt      : String?                   = null,
    @SerializedName("chaptersLatest" ) var chaptersLatest : ArrayList<ChaptersLatest> = arrayListOf()
)
