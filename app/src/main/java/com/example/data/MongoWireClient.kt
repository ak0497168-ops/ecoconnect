package com.example.data

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Mac
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

/**
 * Pure-Kotlin MongoDB Wire Protocol (OP_MSG + BSON + SCRAM-SHA-1 over TLS) client
 * for direct Android connectivity to MongoDB Atlas (yt-backend.ddm7gm5.mongodb.net).
 */
object MongoWireClient {
    private val SHARD_HOSTS = listOf(
        "ac-mgtiizm-shard-00-02.ddm7gm5.mongodb.net",
        "ac-mgtiizm-shard-00-00.ddm7gm5.mongodb.net",
        "ac-mgtiizm-shard-00-01.ddm7gm5.mongodb.net"
    )
    private const val PORT = 27017
    private const val USERNAME = "yt"
    private const val PASSWORD = "mA67qTIjK5DsOvag"
    private const val DB_NAME = "ecoconnect"

    @Volatile
    private var preferredPrimaryHost: String = SHARD_HOSTS.first()

    private var requestIdCounter = 100

    @Synchronized
    private fun nextRequestId(): Int = ++requestIdCounter

    fun find(collection: String, filter: JSONObject = JSONObject(), limit: Int = 100): JSONArray {
        val cmd = LinkedHashMap<String, Any?>().apply {
            put("find", collection)
            put("filter", jsonToMap(filter))
            put("limit", limit)
            put("\$db", DB_NAME)
        }
        val response = executeCommandOnPrimary(cmd) ?: return JSONArray()
        val cursor = response.optJSONObject("cursor") ?: return JSONArray()
        return cursor.optJSONArray("firstBatch") ?: JSONArray()
    }

    fun insertOne(collection: String, document: JSONObject): Boolean {
        val cmd = LinkedHashMap<String, Any?>().apply {
            put("insert", collection)
            put("documents", listOf(jsonToMap(document)))
            put("\$db", DB_NAME)
        }
        val response = executeCommandOnPrimary(cmd) ?: return false
        return response.optDouble("ok", 0.0) == 1.0
    }

    fun updateOne(collection: String, filter: JSONObject, updateSet: JSONObject, upsert: Boolean = true): Boolean {
        val updateSpec = LinkedHashMap<String, Any?>().apply {
            put("q", jsonToMap(filter))
            put("u", mapOf("\$set" to jsonToMap(updateSet)))
            put("upsert", upsert)
            put("multi", false)
        }
        val cmd = LinkedHashMap<String, Any?>().apply {
            put("update", collection)
            put("updates", listOf(updateSpec))
            put("\$db", DB_NAME)
        }
        val response = executeCommandOnPrimary(cmd) ?: return false
        return response.optDouble("ok", 0.0) == 1.0
    }

    fun deleteMany(collection: String, filter: JSONObject): Boolean {
        val deleteSpec = LinkedHashMap<String, Any?>().apply {
            put("q", jsonToMap(filter))
            put("limit", 0)
        }
        val cmd = LinkedHashMap<String, Any?>().apply {
            put("delete", collection)
            put("deletes", listOf(deleteSpec))
            put("\$db", DB_NAME)
        }
        val response = executeCommandOnPrimary(cmd) ?: return false
        return response.optDouble("ok", 0.0) == 1.0
    }

    private fun executeCommandOnPrimary(command: LinkedHashMap<String, Any?>): JSONObject? {
        val hostsOrder = listOf(preferredPrimaryHost) + SHARD_HOSTS.filter { it != preferredPrimaryHost }
        for (host in hostsOrder) {
            var socket: SSLSocket? = null
            try {
                socket = (SSLSocketFactory.getDefault().createSocket(host, PORT) as SSLSocket).apply {
                    soTimeout = 8000
                    startHandshake()
                }
                val input = DataInputStream(socket.inputStream)
                val output = socket.outputStream

                // Check if primary using hello
                val helloCmd = LinkedHashMap<String, Any?>().apply {
                    put("hello", 1)
                    put("\$db", "admin")
                }
                sendOpMsg(output, helloCmd)
                val helloResp = readOpMsg(input)
                val isWritablePrimary = helloResp.optBoolean("isWritablePrimary", false) ||
                    helloResp.optBoolean("ismaster", false)
                if (!isWritablePrimary) {
                    val primaryStr = helloResp.optString("primary", "")
                    if (primaryStr.contains(":")) {
                        preferredPrimaryHost = primaryStr.substringBefore(":")
                    }
                    socket.close()
                    continue
                }
                preferredPrimaryHost = host

                // Authenticate via SCRAM-SHA-1
                if (!authenticateScramSha1(input, output)) {
                    socket.close()
                    continue
                }

                // Send actual command
                sendOpMsg(output, command)
                val cmdResp = readOpMsg(input)
                socket.close()
                return cmdResp
            } catch (_: Exception) {
                try {
                    socket?.close()
                } catch (_: Exception) {}
            }
        }
        return null
    }

    private fun authenticateScramSha1(input: DataInputStream, output: java.io.OutputStream): Boolean {
        val randomBytes = ByteArray(18)
        SecureRandom().nextBytes(randomBytes)
        val clientNonce = Base64.encodeToString(randomBytes, Base64.NO_WRAP)
        val clientFirstBare = "n=$USERNAME,r=$clientNonce"
        val clientFirstMsg = "n,,$clientFirstBare".toByteArray(Charsets.UTF_8)

        val saslStart = LinkedHashMap<String, Any?>().apply {
            put("saslStart", 1)
            put("mechanism", "SCRAM-SHA-1")
            put("payload", clientFirstMsg)
            put("autoAuthorize", 1)
            put("\$db", "admin")
        }
        sendOpMsg(output, saslStart)
        val startResp = readOpMsg(input)
        if (startResp.optDouble("ok", 0.0) != 1.0) return false

        val conversationId = startResp.optInt("conversationId", 1)
        val serverFirstB64 = startResp.optString("payload", "")
        val serverFirstBytes = Base64.decode(serverFirstB64, Base64.DEFAULT)
        val serverFirstStr = String(serverFirstBytes, Charsets.UTF_8)

        val params = serverFirstStr.split(",").associate {
            val idx = it.indexOf('=')
            it.substring(0, idx) to it.substring(idx + 1)
        }
        val r = params["r"] ?: return false
        val sB64 = params["s"] ?: return false
        val iterations = params["i"]?.toIntOrNull() ?: return false
        val salt = Base64.decode(sB64, Base64.DEFAULT)

        // MongoDB password digest: MD5("username:mongo:password") lowercase hex
        val md5 = MessageDigest.getInstance("MD5")
        val digestBytes = md5.digest("$USERNAME:mongo:$PASSWORD".toByteArray(Charsets.UTF_8))
        val hexPassword = digestBytes.joinToString("") { "%02x".format(it) }

        val spec = PBEKeySpec(hexPassword.toCharArray(), salt, iterations, 160)
        val saltedPassword = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded

        val clientKey = hmacSha1(saltedPassword, "Client Key".toByteArray(Charsets.UTF_8))
        val storedKey = MessageDigest.getInstance("SHA-1").digest(clientKey)
        val clientFinalWithoutProof = "c=biws,r=$r"
        val authMessage = "$clientFirstBare,$serverFirstStr,$clientFinalWithoutProof"
        val clientSignature = hmacSha1(storedKey, authMessage.toByteArray(Charsets.UTF_8))
        val clientProof = ByteArray(clientKey.size) { i -> (clientKey[i].toInt() xor clientSignature[i].toInt()).toByte() }
        val proofB64 = Base64.encodeToString(clientProof, Base64.NO_WRAP)
        val clientFinalMsg = "$clientFinalWithoutProof,p=$proofB64".toByteArray(Charsets.UTF_8)

        val saslContinue1 = LinkedHashMap<String, Any?>().apply {
            put("saslContinue", 1)
            put("conversationId", conversationId)
            put("payload", clientFinalMsg)
            put("\$db", "admin")
        }
        sendOpMsg(output, saslContinue1)
        val contResp1 = readOpMsg(input)
        if (contResp1.optDouble("ok", 0.0) != 1.0) return false

        if (!contResp1.optBoolean("done", false)) {
            val saslContinue2 = LinkedHashMap<String, Any?>().apply {
                put("saslContinue", 1)
                put("conversationId", conversationId)
                put("payload", ByteArray(0))
                put("\$db", "admin")
            }
            sendOpMsg(output, saslContinue2)
            val contResp2 = readOpMsg(input)
            return contResp2.optDouble("ok", 0.0) == 1.0
        }
        return true
    }

    private fun hmacSha1(key: ByteArray, data: ByteArray): ByteArray {
        val mac = Mac.getInstance("HmacSHA1")
        mac.init(SecretKeySpec(key, "HmacSHA1"))
        return mac.doFinal(data)
    }

    private fun sendOpMsg(output: java.io.OutputStream, doc: Map<String, Any?>) {
        val bsonBytes = encodeBsonDocument(doc)
        val totalLength = 16 + 4 + 1 + bsonBytes.size
        val buf = ByteBuffer.allocate(totalLength).order(ByteOrder.LITTLE_ENDIAN)
        buf.putInt(totalLength)
        buf.putInt(nextRequestId())
        buf.putInt(0)
        buf.putInt(2013) // OP_MSG
        buf.putInt(0)    // flagBits
        buf.put(0.toByte()) // section kind 0: body
        buf.put(bsonBytes)
        output.write(buf.array())
        output.flush()
    }

    private fun readOpMsg(input: DataInputStream): JSONObject {
        val headerBytes = ByteArray(16)
        input.readFully(headerBytes)
        val headerBuf = ByteBuffer.wrap(headerBytes).order(ByteOrder.LITTLE_ENDIAN)
        val totalLen = headerBuf.int
        val remainingLen = totalLen - 16
        val bodyBytes = ByteArray(remainingLen)
        input.readFully(bodyBytes)

        val buf = ByteBuffer.wrap(bodyBytes).order(ByteOrder.LITTLE_ENDIAN)
        buf.int // flagBits
        val sectionKind = buf.get().toInt()
        return if (sectionKind == 0) {
            decodeBsonDocument(buf)
        } else {
            JSONObject()
        }
    }

    // ============================================================
    // MINIMAL BSON ENCODER & DECODER
    // ============================================================

    private fun encodeBsonDocument(map: Map<String, Any?>): ByteArray {
        val bodyOut = ByteArrayOutputStream()
        for ((key, value) in map) {
            writeBsonElement(bodyOut, key, value)
        }
        bodyOut.write(0) // trailing EOO byte
        val bodyBytes = bodyOut.toByteArray()
        val totalSize = 4 + bodyBytes.size
        return ByteBuffer.allocate(totalSize).order(ByteOrder.LITTLE_ENDIAN)
            .putInt(totalSize)
            .put(bodyBytes)
            .array()
    }

    @Suppress("UNCHECKED_CAST")
    private fun writeBsonElement(out: ByteArrayOutputStream, name: String, value: Any?) {
        when (value) {
            null -> {
                out.write(0x0A)
                writeCString(out, name)
            }
            is Boolean -> {
                out.write(0x08)
                writeCString(out, name)
                out.write(if (value) 1 else 0)
            }
            is Int -> {
                out.write(0x10)
                writeCString(out, name)
                out.write(ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(value).array())
            }
            is Long -> {
                out.write(0x12)
                writeCString(out, name)
                out.write(ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(value).array())
            }
            is Double -> {
                out.write(0x01)
                writeCString(out, name)
                out.write(ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putDouble(value).array())
            }
            is Float -> {
                out.write(0x01)
                writeCString(out, name)
                out.write(ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putDouble(value.toDouble()).array())
            }
            is String -> {
                out.write(0x02)
                writeCString(out, name)
                val strBytes = value.toByteArray(Charsets.UTF_8)
                out.write(ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(strBytes.size + 1).array())
                out.write(strBytes)
                out.write(0)
            }
            is ByteArray -> {
                out.write(0x05)
                writeCString(out, name)
                out.write(ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(value.size).array())
                out.write(0) // subtype 0 (generic binary)
                out.write(value)
            }
            is Map<*, *> -> {
                out.write(0x03)
                writeCString(out, name)
                out.write(encodeBsonDocument(value as Map<String, Any?>))
            }
            is List<*> -> {
                out.write(0x04)
                writeCString(out, name)
                val indexedMap = LinkedHashMap<String, Any?>()
                value.forEachIndexed { idx, item -> indexedMap[idx.toString()] = item }
                out.write(encodeBsonDocument(indexedMap))
            }
            else -> {
                writeBsonElement(out, name, value.toString())
            }
        }
    }

    private fun writeCString(out: ByteArrayOutputStream, str: String) {
        out.write(str.toByteArray(Charsets.UTF_8))
        out.write(0)
    }

    private fun decodeBsonDocument(buf: ByteBuffer): JSONObject {
        val startPos = buf.position()
        val docSize = buf.int
        val endPos = startPos + docSize
        val json = JSONObject()

        while (buf.position() < endPos - 1) {
            val type = buf.get().toInt() and 0xFF
            if (type == 0) break
            val name = readCString(buf)
            val value = readBsonValue(type, buf)
            json.put(name, value)
        }
        buf.position(endPos)
        return json
    }

    private fun readBsonValue(type: Int, buf: ByteBuffer): Any? {
        return when (type) {
            0x01 -> buf.double
            0x02 -> {
                val len = buf.int
                val bytes = ByteArray(len - 1)
                buf.get(bytes)
                buf.get() // trailing null
                String(bytes, Charsets.UTF_8)
            }
            0x03 -> decodeBsonDocument(buf)
            0x04 -> {
                val doc = decodeBsonDocument(buf)
                val arr = JSONArray()
                var i = 0
                while (doc.has(i.toString())) {
                    arr.put(doc.get(i.toString()))
                    i++
                }
                arr
            }
            0x05 -> {
                val len = buf.int
                buf.get() // subtype
                val bytes = ByteArray(len)
                buf.get(bytes)
                Base64.encodeToString(bytes, Base64.NO_WRAP)
            }
            0x07 -> {
                val oid = ByteArray(12)
                buf.get(oid)
                oid.joinToString("") { "%02x".format(it) }
            }
            0x08 -> buf.get().toInt() != 0
            0x09 -> buf.long
            0x0A -> JSONObject.NULL
            0x10 -> buf.int
            0x11 -> buf.long
            0x12 -> buf.long
            else -> null
        }
    }

    private fun readCString(buf: ByteBuffer): String {
        val out = ByteArrayOutputStream()
        while (true) {
            val b = buf.get().toInt()
            if (b == 0) break
            out.write(b)
        }
        return String(out.toByteArray(), Charsets.UTF_8)
    }

    private fun jsonToMap(json: JSONObject): LinkedHashMap<String, Any?> {
        val map = LinkedHashMap<String, Any?>()
        val keys = json.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val v = json.get(k)
            map[k] = when (v) {
                is JSONObject -> jsonToMap(v)
                is JSONArray -> jsonArrayToList(v)
                JSONObject.NULL -> null
                else -> v
            }
        }
        return map
    }

    private fun jsonArrayToList(arr: JSONArray): List<Any?> {
        val list = mutableListOf<Any?>()
        for (i in 0 until arr.length()) {
            val v = arr.get(i)
            list.add(
                when (v) {
                    is JSONObject -> jsonToMap(v)
                    is JSONArray -> jsonArrayToList(v)
                    JSONObject.NULL -> null
                    else -> v
                }
            )
        }
        return list
    }
}
