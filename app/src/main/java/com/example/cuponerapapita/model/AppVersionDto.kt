package com.example.cuponerapapita.model

data class AppVersionDto(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val notas: String? = ""
)