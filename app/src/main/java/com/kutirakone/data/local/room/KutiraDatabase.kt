package com.kutirakone.data.local.room
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.kutirakone.data.local.room.entity.ListingEntity
import com.kutirakone.data.local.room.entity.PendingUploadEntity

@Database(entities = [ListingEntity::class, PendingUploadEntity::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class KutiraDatabase : RoomDatabase() {
    abstract fun listingDao(): ListingDao
    abstract fun pendingUploadDao(): PendingUploadDao
}
