package com.ibrahim.applemusicclone.data.remote.dto

data class AppleMusicChartsResponse(
    val results: AppleMusicChartsResultsDto?
)

data class AppleMusicChartsResultsDto(
    val albums: List<ChartSectionDto> = emptyList(),
    val songs: List<ChartSectionDto> = emptyList()
)

data class ChartSectionDto(
    val data: List<ChartDataDto> = emptyList()
)

data class ChartDataDto(
    val id: String,
    val attributes: ChartAttributesDto?
)

data class ChartAttributesDto(
    val name: String?,
    val artistName: String?,
    val artwork: ArtworkDto?,
    val releaseDate: String?,
    val previews: List<PreviewDto> = emptyList()
)