package com.example.manga_app.List_Manga_Type_Data_Class

import com.google.gson.annotations.SerializedName

data class Data(
    @SerializedName("items" ) var items : ArrayList<Items> = arrayListOf()
)
