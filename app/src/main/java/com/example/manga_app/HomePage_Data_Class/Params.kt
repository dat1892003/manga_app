package com.example.manga_app.HomePage_Data_Class
import com.google.gson.annotations.SerializedName

data class Params (
    @SerializedName("type_slug"        ) var typeSlug         : String?           = null,
    @SerializedName("filterCategory"   ) var filterCategory   : ArrayList<String> = arrayListOf(),
    @SerializedName("sortField"        ) var sortField        : String?           = null,
    @SerializedName("pagination"       ) var pagination       : Pagination?       = Pagination(),
    @SerializedName("itemsUpdateInDay" ) var itemsUpdateInDay : Int?              = null
)