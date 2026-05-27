import kotlinx.serialization.Serializable

@Serializable
data class GeoLocation(
    val type: String = "Point",
    val coordinates: List<Double> // [longitude, latitude]
)

@Serializable
data class PaketnikLog(
    val id: String? = null,
    val userId: String,
    val paketnikId: String,
    val timestamp: Long,
    val status: String,
    val lokacija: GeoLocation // Dodana lokacija
)