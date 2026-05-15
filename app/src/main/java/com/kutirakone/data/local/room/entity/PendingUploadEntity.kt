package com.kutirakone.data.local.room.entity
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pending_uploads")
data class PendingUploadEntity(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0,
    val serializedListing: String,
    val imageUrisJson: String
)
