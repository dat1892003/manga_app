package com.example.manga_app.HomePage_Data_Class

import com.google.gson.annotations.SerializedName

data class DataTruyen(
    @SerializedName("status"  ) var status  : String? = null,
    @SerializedName("message" ) var message : String? = null,
    @SerializedName("data"    ) var data    : Data?   = Data()
)
