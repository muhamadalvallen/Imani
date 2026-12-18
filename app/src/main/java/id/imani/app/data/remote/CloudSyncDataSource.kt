package id.imani.app.data.remote

/**
 * Cloud boundary for the local-first repository layer.
 *
 * Implement the Firebase Firestore adapter after a Firebase project is created,
 * google-services.json is added, and per-user Security Rules are tested.
 */
interface CloudSyncDataSource {
    suspend fun upsertUserDocument(
        userId: String,
        collectionName: String,
        documentId: String,
        fields: Map<String, Any?>
    )

    suspend fun deleteUserDocument(
        userId: String,
        collectionName: String,
        documentId: String
    )
}
