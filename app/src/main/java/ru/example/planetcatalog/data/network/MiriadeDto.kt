package ru.example.planetcatalog.data.network

import com.google.gson.annotations.SerializedName

data class PlanetModelDto(
    val ssoNum: Int? = null,
    val ssoName: String? = null,
    val ssoModelId: Int? = null,
    val ssoModelDbId: String? = null,
    @SerializedName("iauSpin_Wp (deg/d)") val rotationRate: Double? = null
)

data class MiriadeEphemerisResponse(
    val flag: Int? = null,
    val message: String? = null,
    val sso: MiriadeSsoDto? = null,
    val data: List<MiriadeDataDto> = emptyList()
)

data class MiriadeSsoDto(
    val parameters: MiriadeParametersDto? = null
)

data class MiriadeParametersDto(
    @SerializedName("physical_model") val physicalModel: String? = null,
    val diameter: Double? = null
)

data class MiriadeDataDto(
    @SerializedName("Date") val date: String? = null,
    @SerializedName("Dobs") val observerDistanceAu: Double? = null,
    @SerializedName("Dh") val heliocentricDistanceAu: Double? = null,
    @SerializedName("RV") val radialVelocity: Double? = null,
    @SerializedName("V Mag") val visualMagnitude: Double? = null
)
