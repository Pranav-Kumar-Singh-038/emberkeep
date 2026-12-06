package com.habitrpg.buildlogic.model

import com.google.gson.annotations.SerializedName

data class emberkeepFlavor(
    @SerializedName("dimension") val dimension: String,
    @SerializedName("flavors") val flavors: List<Flavor>,
)
