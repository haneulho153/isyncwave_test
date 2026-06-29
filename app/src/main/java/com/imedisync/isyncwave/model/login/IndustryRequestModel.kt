package com.imedisync.isyncwave.model.login

import com.google.gson.annotations.SerializedName

data class IndustryRequestModel(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String
)