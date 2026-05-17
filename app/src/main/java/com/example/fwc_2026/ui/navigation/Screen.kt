package com.example.fwc_2026.ui.navigation

sealed class Screen(val route: String) {
    data object AllCards : Screen("all_cards")
    data object MissingCards : Screen("missing_cards")
    data object RepeatedCards : Screen("repeated_cards")
}
