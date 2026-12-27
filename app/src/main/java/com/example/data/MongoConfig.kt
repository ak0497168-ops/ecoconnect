package com.example.data

object MongoConfig {
    const val MONGODB_URI: String = "mongodb+srv://yt:mA67qTIjK5DsOvag@yt-backend.ddm7gm5.mongodb.net/ecoconnect?retryWrites=true&w=majority"
    const val IMAGEKIT_URL_ENDPOINT: String = "https://ik.imagekit.io/xtleebdk5z"
    const val IMAGEKIT_PUBLIC_KEY: String = "public_ep8QSuNjewhrBgrvYoljQZlY+LQ="
    const val IMAGEKIT_PRIVATE_KEY: String = "private_RVZb3hJ8aLlxj6HitlumhQw6kyQ="
    const val JWT_SECRET: String = "20f4988563f21dca217d269b944baae6"

    val API_ENDPOINTS: List<String> = listOf(
        "http://10.0.2.2:3000/api",
        "http://10.0.2.2:8080/api",
        "http://localhost:3000/api",
        "http://localhost:8080/api",
        "https://ais-dev-u4lfalxwh4vjjuutrubt3a-836001898774.asia-southeast1.run.app/api"
    )

    const val APP_ID: String = "com.ecoconnect.jharkhand"
    const val APP_NAME: String = "EcoConnect"
    const val APP_DISPLAY_NAME: String = "EcoConnect Jharkhand"
}
