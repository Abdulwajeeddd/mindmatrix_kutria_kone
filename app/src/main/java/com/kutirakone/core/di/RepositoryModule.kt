package com.kutirakone.core.di
import com.kutirakone.data.repository.ListingRepositoryImpl
import com.kutirakone.domain.repository.ListingRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

import com.kutirakone.data.repository.SwapRepositoryImpl
import com.kutirakone.domain.repository.SwapRepository

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindListingRepository(impl: ListingRepositoryImpl): ListingRepository
    
    @Binds
    abstract fun bindSwapRepository(impl: SwapRepositoryImpl): SwapRepository
}
