package com.example.manga_app.List_Manga_Type_Data_Class

import com.google.gson.annotations.SerializedName

data class Respone(
    @SerializedName("status"  ) var status  : String? = null,
    @SerializedName("message" ) var message : String? = null,
    @SerializedName("data"    ) var data    : Data?   = Data()
)
