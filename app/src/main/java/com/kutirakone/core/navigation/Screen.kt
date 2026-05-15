package com.kutirakone.core.navigation

sealed class Screen(val route: String) {
    object PhoneEntry : Screen("phone_entry")
    object OtpVerify : Screen("otp_verify/{phoneNumber}/{verificationId}") {
        fun createRoute(phoneNumber: String, verificationId: String) =
            "otp_verify/$phoneNumber/$verificationId"
    }
    object Home   : Screen("home")
    object Map    : Screen("map")
    object Upload : Screen("upload")
    object SwapList   : Screen("swap_list")
    object SwapDetail : Screen("swap_detail/{swapId}") {
        fun createRoute(swapId: String) = "swap_detail/$swapId"
    }
    object Ideas : Screen("ideas")
    object Notifications : Screen("notifications")
}
