package com.example.weatherapplication.data.model

data class CitySeed(
    val cityId: String,
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
)

object DefaultCitySeeds {
    val items = listOf(
        CitySeed("cape-town-za", "Cape Town", "ZA", -33.9249, 18.4241),
        CitySeed("lagos-ng", "Lagos", "NG", 6.5244, 3.3792),
        CitySeed("london-gb", "London", "GB", 51.5072, -0.1276),
        CitySeed("mumbai-in", "Mumbai", "IN", 19.0760, 72.8777),
        CitySeed("nairobi-ke", "Nairobi", "KE", -1.2864, 36.8172),
        CitySeed("new-york-us", "New York", "US", 40.7128, -74.0060),
        CitySeed("reykjavik-is", "Reykjavik", "IS", 64.1466, -21.9426),
        CitySeed("sao-paulo-br", "Sao Paulo", "BR", -23.5505, -46.6333),
        CitySeed("sydney-au", "Sydney", "AU", -33.8688, 151.2093),
        CitySeed("tokyo-jp", "Tokyo", "JP", 35.6762, 139.6503),
    )
}
