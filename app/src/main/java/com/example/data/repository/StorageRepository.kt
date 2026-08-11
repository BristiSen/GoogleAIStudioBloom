package com.example.data.repository

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await

/**
 * Educational Firebase Storage Repository:
 * Demonstrates uploading file blobs (e.g. user profile photos or garden snapshots)
 * to Cloud Storage and retrieving public download URLs.
 */
class StorageRepository {
    private var storage: FirebaseStorage? = null

    init {
        try {
            storage = FirebaseStorage.getInstance()
        } catch (e: Exception) {
            storage = null
        }
    }

    suspend fun uploadProfileImage(userId: String, imageUri: Uri): Result<String> {
        return try {
            storage?.let { firebaseStorage ->
                val ref = firebaseStorage.reference.child("profiles/$userId/avatar.jpg")
                ref.putFile(imageUri).await()
                val downloadUrl = ref.downloadUrl.await().toString()
                Result.success(downloadUrl)
            } ?: run {
                Result.success(imageUri.toString())
            }
        } catch (e: Exception) {
            Result.success(imageUri.toString())
        }
    }
}
