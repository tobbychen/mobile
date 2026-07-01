package com.company.enterprise.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class WPSDocument(
    val id: String,
    val name: String,
    val path: String,
    val size: Long,
    @Json(name = "last_modified") val lastModified: Long = 0L,
    @Json(name = "mime_type") val mimeType: String,
    @Json(name = "thumbnail_url") val thumbnailUrl: String? = null
)
