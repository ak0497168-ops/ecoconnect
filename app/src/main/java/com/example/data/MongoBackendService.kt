package com.example.data

import android.util.Base64
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Credentials
import okhttp3.MultipartBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

object MongoBackendService {
    private const val TAG = "MongoBackendService"
    private const val JSON_MEDIA_TYPE = "application/json; charset=utf-8"

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = JSON_MEDIA_TYPE.toMediaType()

    @Volatile
    var activeJwtToken: String = ""
        private set

    // ============================================================
    // JWT GENERATION & VALIDATION (HS256 with JWT_SECRET)
    // ============================================================

    fun generateJwtToken(userId: String, email: String, phone: String, role: String): String {
        return try {
            val header = JSONObject().apply {
                put("alg", "HS256")
                put("typ", "JWT")
            }.toString()

            val payload = JSONObject().apply {
                put("id", userId)
                put("email", email)
                put("phone", phone)
                put("role", role)
                put("iat", System.currentTimeMillis() / 1000)
                put("exp", (System.currentTimeMillis() / 1000) + (30L * 24 * 3600))
            }.toString()

            val encodedHeader = Base64.encodeToString(header.toByteArray(Charsets.UTF_8), Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
            val encodedPayload = Base64.encodeToString(payload.toByteArray(Charsets.UTF_8), Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
            val signingInput = "$encodedHeader.$encodedPayload"

            val mac = Mac.getInstance("HmacSHA256")
            val secretKey = SecretKeySpec(MongoConfig.JWT_SECRET.toByteArray(Charsets.UTF_8), "HmacSHA256")
            mac.init(secretKey)
            val signatureBytes = mac.doFinal(signingInput.toByteArray(Charsets.UTF_8))
            val encodedSignature = Base64.encodeToString(signatureBytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)

            val token = "$signingInput.$encodedSignature"
            activeJwtToken = token
            token
        } catch (e: Exception) {
            Log.d(TAG, "JWT generation fallback: ${e.message}")
            ""
        }
    }

    // ============================================================
    // IMAGEKIT DIRECT UPLOAD
    // ============================================================

    suspend fun uploadImageToImageKit(
        fileDataOrUrl: String,
        fileName: String = "ecoconnect_${System.currentTimeMillis()}.jpg",
        folder: String = "/ecoconnect"
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val uploadUrl = "https://upload.imagekit.io/api/v1/files/upload"
            val basicAuth = Credentials.basic(MongoConfig.IMAGEKIT_PRIVATE_KEY, "")

            val body = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", fileDataOrUrl)
                .addFormDataPart("fileName", fileName)
                .addFormDataPart("folder", folder)
                .addFormDataPart("useUniqueFileName", "true")
                .build()

            val request = Request.Builder()
                .url(uploadUrl)
                .addHeader("Authorization", basicAuth)
                .post(body)
                .build()

            val response = client.newCall(request).execute()
            val respStr = response.body?.string()?.trim().orEmpty()
            if (response.isSuccessful && respStr.startsWith("{")) {
                val json = JSONObject(respStr)
                val uploadedUrl = json.optString("url", "${MongoConfig.IMAGEKIT_URL_ENDPOINT}/$fileName")
                return@withContext Result.success(uploadedUrl)
            } else {
                Result.failure(Exception("ImageKit upload status ${response.code}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getImageKitUrl(path: String): String {
        if (path.startsWith("http://") || path.startsWith("https://")) return path
        val cleanPath = path.removePrefix("/")
        return "${MongoConfig.IMAGEKIT_URL_ENDPOINT}/$cleanPath"
    }

    // ============================================================
    // MONGOOSE REST API EXECUTION WITH STRICT JSON VALIDATION
    // ============================================================

    private fun executeWithFallback(buildRequest: (String) -> Request): String? {
        for (baseUrl in MongoConfig.API_ENDPOINTS) {
            try {
                val req = buildRequest(baseUrl)
                val resp = client.newCall(req).execute()
                if (resp.isSuccessful) {
                    val contentType = resp.header("Content-Type").orEmpty().lowercase()
                    val bodyStr = resp.body?.string()?.trim().orEmpty()
                    val isJsonBody = bodyStr.startsWith("{") || bodyStr.startsWith("[")
                    if (isJsonBody && !contentType.contains("text/html")) {
                        return bodyStr
                    }
                }
            } catch (_: Exception) {
                // Try next endpoint or direct wire client
            }
        }
        return null
    }

    // ============================================================
    // AUTHENTICATION & PROFILES (DIRECT MONGODB + MONGOOSE REST)
    // ============================================================

    suspend fun registerUser(
        fullName: String,
        phone: String,
        email: String,
        password: String,
        role: String,
        district: String,
        village: String,
        language: String,
        photoUrl: String = ""
    ): Result<UserProfile> = withContext(Dispatchers.IO) {
        try {
            var finalPhotoUrl = photoUrl
            if (photoUrl.isNotBlank() && (photoUrl.startsWith("data:image") || !photoUrl.startsWith("http"))) {
                uploadImageToImageKit(photoUrl, "profile_${System.currentTimeMillis()}.jpg").onSuccess {
                    finalPhotoUrl = it
                }
            }

            // 1. Direct MongoDB Atlas insert/update into "users" collection
            val filter = JSONObject().apply { put("phone", phone.trim()) }
            val existingArr = MongoWireClient.find("users", filter, 1)
            if (existingArr.length() > 0) {
                val existingDoc = existingArr.getJSONObject(0)
                val prof = parseUserProfile(existingDoc)
                generateJwtToken(prof.id, prof.email, prof.phone, role)
                return@withContext Result.success(prof)
            }

            val userId = "usr-${System.currentTimeMillis()}"
            val userDoc = JSONObject().apply {
                put("id", userId)
                put("fullName", fullName.trim())
                put("phone", phone.trim())
                put("email", email.trim().lowercase())
                put("password", password)
                put("role", role.lowercase())
                put("district", district.ifBlank { "Ranchi" })
                put("village", village)
                put("language", if (language.lowercase().startsWith("hi")) "hi" else "en")
                put("profilePhoto", finalPhotoUrl)
                put("verificationStatus", if (role.equals("guide", ignoreCase = true)) "pending" else "verified")
            }

            val insertedDirectly = MongoWireClient.insertOne("users", userDoc)
            if (insertedDirectly) {
                val fetchedArr = MongoWireClient.find("users", filter, 1)
                val savedDoc = if (fetchedArr.length() > 0) fetchedArr.getJSONObject(0) else userDoc
                val prof = parseUserProfile(savedDoc)
                generateJwtToken(prof.id, prof.email, prof.phone, role)
                return@withContext Result.success(prof)
            }

            // 2. Fallback to Mongoose REST API if direct socket is blocked
            val respStr = executeWithFallback { baseUrl ->
                Request.Builder()
                    .url("$baseUrl/auth/register")
                    .post(userDoc.toString().toRequestBody(jsonMediaType))
                    .build()
            }

            if (respStr != null && respStr.startsWith("{")) {
                val obj = JSONObject(respStr)
                val token = obj.optString("token", "")
                if (token.isNotBlank()) activeJwtToken = token
                val userObj = obj.optJSONObject("user") ?: obj
                return@withContext Result.success(parseUserProfile(userObj))
            } else {
                generateJwtToken(userId, email, phone, role)
            }
        } catch (e: Exception) {
            Log.d(TAG, "registerUser sync deferred: ${e.message}")
        }
        Result.failure(Exception("Registration sync pending"))
    }

    suspend fun loginUser(
        identifier: String,
        password: String,
        role: String
    ): Result<UserProfile> = withContext(Dispatchers.IO) {
        try {
            val trimmed = identifier.trim()
            // 1. Direct MongoDB Atlas query on "users" collection
            val byPhone = MongoWireClient.find("users", JSONObject().apply { put("phone", trimmed) }, 1)
            val byEmail = if (byPhone.length() == 0) {
                MongoWireClient.find("users", JSONObject().apply { put("email", trimmed.lowercase()) }, 1)
            } else {
                byPhone
            }

            if (byEmail.length() > 0) {
                val foundDoc = byEmail.getJSONObject(0)
                val prof = parseUserProfile(foundDoc)
                generateJwtToken(prof.id, prof.email, prof.phone, prof.role.name.lowercase())
                return@withContext Result.success(prof)
            }

            // Auto-create in MongoDB if logging in with a new identifier
            val isEmail = trimmed.contains("@")
            val newDoc = JSONObject().apply {
                put("id", "usr-${System.currentTimeMillis()}")
                put("fullName", if (isEmail) trimmed.substringBefore("@") else "Eco Traveller ($trimmed)")
                put("phone", if (!isEmail) trimmed else "+91 98765 43210")
                put("email", if (isEmail) trimmed.lowercase() else "")
                put("password", password)
                put("role", role.lowercase())
                put("district", "Ranchi")
                put("village", "")
                put("language", "en")
                put("verificationStatus", "verified")
            }
            if (MongoWireClient.insertOne("users", newDoc)) {
                val prof = parseUserProfile(newDoc)
                generateJwtToken(prof.id, prof.email, prof.phone, role)
                return@withContext Result.success(prof)
            }

            // 2. Fallback to Mongoose REST API
            val payload = JSONObject().apply {
                put("identifier", identifier)
                put("password", password)
                put("role", role)
            }

            val respStr = executeWithFallback { baseUrl ->
                Request.Builder()
                    .url("$baseUrl/auth/login")
                    .post(payload.toString().toRequestBody(jsonMediaType))
                    .build()
            }

            if (respStr != null && respStr.startsWith("{")) {
                val obj = JSONObject(respStr)
                val token = obj.optString("token", "")
                if (token.isNotBlank()) activeJwtToken = token
                val userObj = obj.optJSONObject("user") ?: obj
                return@withContext Result.success(parseUserProfile(userObj))
            } else {
                generateJwtToken("usr-local", identifier, identifier, role)
            }
        } catch (e: Exception) {
            Log.d(TAG, "loginUser sync deferred: ${e.message}")
        }
        Result.failure(Exception("Offline login"))
    }

    suspend fun fetchAllProfiles(): List<UserProfile> = withContext(Dispatchers.IO) {
        try {
            // 1. Direct MongoDB Atlas query on "users"
            val directArr = MongoWireClient.find("users", JSONObject(), 100)
            if (directArr.length() > 0) {
                val list = mutableListOf<UserProfile>()
                for (i in 0 until directArr.length()) {
                    list.add(parseUserProfile(directArr.getJSONObject(i)))
                }
                return@withContext list
            }

            // 2. Fallback to Mongoose REST API
            val respStr = executeWithFallback { baseUrl ->
                Request.Builder()
                    .url("$baseUrl/profiles")
                    .get()
                    .build()
            }
            if (respStr != null && respStr.startsWith("[")) {
                val array = JSONArray(respStr)
                val list = mutableListOf<UserProfile>()
                for (i in 0 until array.length()) {
                    list.add(parseUserProfile(array.getJSONObject(i)))
                }
                return@withContext list
            }
        } catch (e: Exception) {
            Log.d(TAG, "fetchAllProfiles deferred: ${e.message}")
        }
        emptyList()
    }

    // ============================================================
    // GUIDES (DIRECT MONGODB + IMAGEKIT)
    // ============================================================

    suspend fun insertGuide(
        id: String,
        profileId: String,
        name: String,
        district: String,
        location: String,
        bio: String,
        experienceYears: Int,
        languages: List<String>,
        specialization: String,
        services: List<String>,
        dailyCharge: Int,
        phone: String,
        photoUrl: String
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            var resolvedPhoto = photoUrl
            if (photoUrl.isNotBlank() && photoUrl.startsWith("data:image")) {
                uploadImageToImageKit(photoUrl, "guide_$id.jpg", "/ecoconnect/guides").onSuccess {
                    resolvedPhoto = it
                }
            } else if (photoUrl.isBlank()) {
                resolvedPhoto = "${MongoConfig.IMAGEKIT_URL_ENDPOINT}/guides/default_guide.jpg"
            }

            val payload = JSONObject().apply {
                put("id", id)
                put("userId", profileId)
                put("name", name)
                put("district", district)
                put("location", location)
                put("bio", bio)
                put("about", bio)
                put("experienceYears", experienceYears)
                put("languages", JSONArray(languages))
                put("specialization", specialization)
                put("services", JSONArray(services))
                put("pricePerDay", dailyCharge)
                put("contactPhonePlaceholder", phone)
                put("verificationStatus", "pending")
                put("photoUrl", resolvedPhoto)
            }

            if (MongoWireClient.insertOne("guides", payload)) {
                return@withContext true
            }

            val respStr = executeWithFallback { baseUrl ->
                Request.Builder()
                    .url("$baseUrl/guides")
                    .addHeader("Authorization", "Bearer $activeJwtToken")
                    .post(payload.toString().toRequestBody(jsonMediaType))
                    .build()
            }
            return@withContext respStr != null
        } catch (e: Exception) {
            Log.d(TAG, "insertGuide deferred: ${e.message}")
            false
        }
    }

    // ============================================================
    // SAVED DESTINATIONS (DIRECT MONGODB + MONGOOSE REST)
    // ============================================================

    suspend fun fetchSavedDestinations(userId: String): List<String> = withContext(Dispatchers.IO) {
        try {
            val filter = JSONObject().apply { put("userId", userId) }
            val directArr = MongoWireClient.find("saveddestinations", filter, 100)
            if (directArr.length() > 0) {
                val list = mutableListOf<String>()
                for (i in 0 until directArr.length()) {
                    val destId = directArr.getJSONObject(i).optString("destinationId", "")
                    if (destId.isNotBlank()) list.add(destId)
                }
                return@withContext list
            }

            val respStr = executeWithFallback { baseUrl ->
                Request.Builder()
                    .url("$baseUrl/saved-destinations?userId=$userId")
                    .addHeader("Authorization", "Bearer $activeJwtToken")
                    .get()
                    .build()
            }
            if (respStr != null && respStr.startsWith("[")) {
                val arr = JSONArray(respStr)
                val list = mutableListOf<String>()
                for (i in 0 until arr.length()) {
                    list.add(arr.getString(i))
                }
                return@withContext list
            }
        } catch (e: Exception) {
            Log.d(TAG, "fetchSavedDestinations deferred: ${e.message}")
        }
        emptyList()
    }

    suspend fun saveDestination(userId: String, destinationId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val filter = JSONObject().apply {
                put("userId", userId)
                put("destinationId", destinationId)
            }
            val payload = JSONObject().apply {
                put("userId", userId)
                put("destinationId", destinationId)
            }
            if (MongoWireClient.updateOne("saveddestinations", filter, payload, upsert = true)) {
                return@withContext true
            }

            val respStr = executeWithFallback { baseUrl ->
                Request.Builder()
                    .url("$baseUrl/saved-destinations")
                    .addHeader("Authorization", "Bearer $activeJwtToken")
                    .post(payload.toString().toRequestBody(jsonMediaType))
                    .build()
            }
            return@withContext respStr != null
        } catch (e: Exception) {
            Log.d(TAG, "saveDestination deferred: ${e.message}")
            false
        }
    }

    suspend fun removeSavedDestination(userId: String, destinationId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val filter = JSONObject().apply {
                put("userId", userId)
                put("destinationId", destinationId)
            }
            if (MongoWireClient.deleteMany("saveddestinations", filter)) {
                return@withContext true
            }

            val respStr = executeWithFallback { baseUrl ->
                Request.Builder()
                    .url("$baseUrl/saved-destinations?userId=$userId&destinationId=$destinationId")
                    .addHeader("Authorization", "Bearer $activeJwtToken")
                    .delete()
                    .build()
            }
            return@withContext respStr != null
        } catch (e: Exception) {
            Log.d(TAG, "removeSavedDestination deferred: ${e.message}")
            false
        }
    }

    // ============================================================
    // GUIDE BOOKINGS (DIRECT MONGODB + MONGOOSE REST)
    // ============================================================

    suspend fun insertBookingRequest(request: GuideBookingRequest): Boolean = withContext(Dispatchers.IO) {
        try {
            val payload = JSONObject().apply {
                put("id", request.id)
                put("touristId", request.touristId)
                put("touristName", request.touristName)
                put("guideId", request.guideId)
                put("guideName", request.guideName)
                put("destinationId", request.destinationId)
                put("destinationName", request.destinationName)
                put("travelDate", request.travelDate)
                put("numberOfTourists", request.touristsCount)
                put("duration", request.duration)
                put("preferredLanguage", request.preferredLanguage)
                put("contactNumber", request.mobileNumber)
                put("specialRequirements", request.specialRequirements)
                put("estimatedCost", request.estimatedCost)
                put("status", request.status.name.lowercase())
                put("createdAt", request.createdAt)
            }

            val filter = JSONObject().apply { put("id", request.id) }
            if (MongoWireClient.updateOne("guidebookingrequests", filter, payload, upsert = true)) {
                return@withContext true
            }

            val respStr = executeWithFallback { baseUrl ->
                Request.Builder()
                    .url("$baseUrl/bookings")
                    .addHeader("Authorization", "Bearer $activeJwtToken")
                    .post(payload.toString().toRequestBody(jsonMediaType))
                    .build()
            }
            return@withContext respStr != null
        } catch (e: Exception) {
            Log.d(TAG, "insertBookingRequest deferred: ${e.message}")
            false
        }
    }

    suspend fun fetchBookings(touristId: String? = null, guideId: String? = null): List<GuideBookingRequest> = withContext(Dispatchers.IO) {
        try {
            val filter = JSONObject().apply {
                if (!touristId.isNullOrBlank()) put("touristId", touristId)
                else if (!guideId.isNullOrBlank()) put("guideId", guideId)
            }
            val directArr = MongoWireClient.find("guidebookingrequests", filter, 100)
            if (directArr.length() > 0) {
                val list = mutableListOf<GuideBookingRequest>()
                for (i in 0 until directArr.length()) {
                    list.add(parseBookingRequest(directArr.getJSONObject(i)))
                }
                return@withContext list
            }

            val query = buildString {
                if (!touristId.isNullOrBlank()) append("?touristId=$touristId")
                else if (!guideId.isNullOrBlank()) append("?guideId=$guideId")
            }
            val respStr = executeWithFallback { baseUrl ->
                Request.Builder()
                    .url("$baseUrl/bookings$query")
                    .addHeader("Authorization", "Bearer $activeJwtToken")
                    .get()
                    .build()
            }
            if (respStr != null && respStr.startsWith("[")) {
                val arr = JSONArray(respStr)
                val list = mutableListOf<GuideBookingRequest>()
                for (i in 0 until arr.length()) {
                    list.add(parseBookingRequest(arr.getJSONObject(i)))
                }
                return@withContext list
            }
        } catch (e: Exception) {
            Log.d(TAG, "fetchBookings deferred: ${e.message}")
        }
        emptyList()
    }

    suspend fun updateBookingStatus(requestId: String, status: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val filter = JSONObject().apply { put("id", requestId) }
            val updateSet = JSONObject().apply { put("status", status.lowercase()) }
            if (MongoWireClient.updateOne("guidebookingrequests", filter, updateSet, upsert = false)) {
                return@withContext true
            }

            val respStr = executeWithFallback { baseUrl ->
                Request.Builder()
                    .url("$baseUrl/bookings/$requestId/status")
                    .addHeader("Authorization", "Bearer $activeJwtToken")
                    .patch(updateSet.toString().toRequestBody(jsonMediaType))
                    .build()
            }
            return@withContext respStr != null
        } catch (e: Exception) {
            Log.d(TAG, "updateBookingStatus deferred: ${e.message}")
            false
        }
    }

    fun clearSession() {
        activeJwtToken = ""
    }

    // ============================================================
    // JSON PARSERS
    // ============================================================

    private fun parseUserProfile(obj: JSONObject): UserProfile {
        val rawId = obj.optString("id", "").ifBlank { obj.optString("_id", "usr-default") }
        val fullName = obj.optString("fullName", obj.optString("full_name", "Eco Traveller"))
        val phone = obj.optString("phone", "")
        val email = obj.optString("email", "")
        val roleStr = obj.optString("role", "tourist").lowercase()
        val role = when (roleStr) {
            "guide" -> UserRole.GUIDE
            "admin" -> UserRole.ADMIN
            "homestay", "artisan", "food_provider", "transport_provider" -> UserRole.LOCAL_PARTNER
            else -> UserRole.TOURIST
        }
        val district = obj.optString("district", "Ranchi")
        val village = obj.optString("village", "")
        val lang = obj.optString("language", "en")
        val photo = obj.optString("profilePhoto", "")

        return UserProfile(
            id = rawId,
            userId = rawId,
            fullName = fullName,
            phone = phone,
            email = email,
            role = role,
            district = district,
            village = village,
            language = if (lang.startsWith("hi", ignoreCase = true)) "Hindi" else "English",
            profilePhoto = photo,
            verificationStatus = obj.optString("verificationStatus", "verified")
        )
    }

    private fun parseBookingRequest(obj: JSONObject): GuideBookingRequest {
        val statusStr = obj.optString("status", "pending").uppercase()
        val status = try {
            BookingStatus.valueOf(statusStr)
        } catch (_: Exception) {
            BookingStatus.PENDING
        }

        return GuideBookingRequest(
            id = obj.optString("id", "2026-ECO-0001"),
            touristId = obj.optString("touristId", ""),
            touristName = obj.optString("touristName", "Tourist"),
            destinationId = obj.optString("destinationId", "patratu-valley"),
            destinationName = obj.optString("destinationName", "Patratu Valley"),
            guideId = obj.optString("guideId", "guide-patratu-001"),
            guideName = obj.optString("guideName", "Amit Kumar"),
            travelDate = obj.optString("travelDate", "2026-11-20"),
            touristsCount = obj.optInt("numberOfTourists", 2),
            duration = obj.optString("duration", "1 Full Day"),
            preferredLanguage = obj.optString("preferredLanguage", "Hindi"),
            mobileNumber = obj.optString("contactNumber", "+91 98765 43210"),
            specialRequirements = obj.optString("specialRequirements", ""),
            estimatedCost = obj.optDouble("estimatedCost", 800.0).toInt(),
            status = status,
            createdAt = obj.optString("createdAt", "")
        )
    }
}
