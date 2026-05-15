package com.kutirakone.core.di
import android.content.Context
import androidx.room.Room
import com.kutirakone.data.local.room.KutiraDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides @Singleton
    fun provideDb(@ApplicationContext context: Context) = Room.databaseBuilder(
        context, KutiraDatabase::class.java, "kutira_db"
    ).fallbackToDestructiveMigration().build()
    @Provides @Singleton fun provideListingDao(db: KutiraDatabase) = db.listingDao()
    @Provides @Singleton fun providePendingUploadDao(db: KutiraDatabase) = db.pendingUploadDao()
}
