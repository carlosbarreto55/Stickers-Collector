package com.example.fwc_2026.data.local

import com.google.gson.annotations.SerializedName

data class AlbumConfig(
    @SerializedName("album_name") val albumName: String,
    @SerializedName("total_stickers") val totalStickers: Int,
    @SerializedName("stickers_per_team") val stickersPerTeam: Int,
    @SerializedName("special_sections") val specialSections: List<SpecialSectionConfig>,
    @SerializedName("teams") val teams: List<TeamConfig>
)

data class SpecialSectionConfig(
    @SerializedName("code") val code: String,
    @SerializedName("name") val name: String,
    @SerializedName("count") val count: Int
)

data class TeamConfig(
    @SerializedName("code") val code: String,
    @SerializedName("name") val name: String
)
