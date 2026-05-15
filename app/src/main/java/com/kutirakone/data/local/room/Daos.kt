package com.kutirakone.data.local.room
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.kutirakone.data.local.room.entity.ListingEntity
import com.kutirakone.data.local.room.entity.PendingUploadEntity

@Dao
interface ListingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListings(listings: List<ListingEntity>)
    @Query("SELECT * FROM listings WHERE id = :id LIMIT 1")
    suspend fun getListingById(id: String): ListingEntity?
}

@Dao
interface PendingUploadDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(pendingUpload: PendingUploadEntity)
    @Query("SELECT * FROM pending_uploads")
    suspend fun getAll(): List<PendingUploadEntity>
    @Query("DELETE FROM pending_uploads WHERE localId = :id")
    suspend fun deleteById(id: Long)
}
