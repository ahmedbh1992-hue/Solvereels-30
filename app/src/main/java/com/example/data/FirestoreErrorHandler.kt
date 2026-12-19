package com.example.data

import android.util.Log
import org.json.JSONObject

enum class OperationType {
    CREATE,
    UPDATE,
    DELETE,
    LIST,
    GET,
    WRITE
}

fun handleFirestoreError(
    exception: Exception,
    operationType: OperationType,
    path: String
) {
    val payload = JSONObject().apply {
        put("error", exception.localizedMessage ?: exception.toString())
        put("operationType", operationType.name.lowercase())
        put("path", path)
    }.toString()
    Log.e("FirestoreError", "Firestore Error: $payload", exception)
}
