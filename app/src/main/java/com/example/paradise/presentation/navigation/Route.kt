package com.example.paradise.presentation.navigation

import kotlinx.serialization.Serializable


@Serializable
sealed class Route {



    @Serializable data object LoginScreen : Route()
    @Serializable data object SignUpScreen : Route()
    @Serializable data object ForgotPasswordScreen : Route()
    @Serializable
    object BillingScreen : Route()

    @Serializable
    object MenuScreen : Route()

    @Serializable
    object ReportScreen : Route()

    @Serializable
    object UdhaarScreen : Route()

    @Serializable
    object StockScreen : Route()

    @Serializable
    object ExpenseScreen:Route()

}