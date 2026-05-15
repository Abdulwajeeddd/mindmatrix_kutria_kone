package com.kutirakone.domain.usecase.listing

import com.kutirakone.domain.model.FabricListing
import com.kutirakone.domain.repository.ListingRepository
import javax.inject.Inject

sealed class ValidationException(message: String) : Exception(message) {
    object NoPhoto : ValidationException("At least one photo is required.")
    object InvalidSize : ValidationException("Length must be greater than 0.")
    object MissingMaterial : ValidationException("Material type must be set.")
}

class UploadListingUseCase @Inject constructor(
    private val repository: ListingRepository
) {
    suspend operator fun invoke(listing: FabricListing) {
        if (listing.photos.isEmpty()) throw ValidationException.NoPhoto
        if (listing.lengthMeters <= 0) throw ValidationException.InvalidSize
        repository.uploadListing(listing)
    }
}
