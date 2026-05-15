package com.kutirakone.core.analytics

import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AnalyticsHelper @Inject constructor(
    private val firebaseAnalytics: FirebaseAnalytics
) {
    fun logListingUploaded(materialType: String) {
        val bundle = Bundle().apply { putString("material_type", materialType) }
        firebaseAnalytics.logEvent("listing_uploaded", bundle)
    }
    fun logSwapProposed() {
        firebaseAnalytics.logEvent("swap_proposed", null)
    }
    fun logSearchPerformed(materialType: String?) {
        val bundle = Bundle().apply { putString("material_type", materialType ?: "ALL") }
        firebaseAnalytics.logEvent("search_performed", bundle)
    }
    fun logMapOpened() {
        firebaseAnalytics.logEvent("map_opened", null)
    }
    fun logIdeaGenerated(materialType: String) {
        val bundle = Bundle().apply { putString("material_type", materialType) }
        firebaseAnalytics.logEvent("idea_generated", bundle)
    }
}
