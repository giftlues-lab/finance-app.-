// IconMapper — преобразует строковый ключ иконки из БД в ImageVector.
// Ключи задаются при сиде (SeedCallback) и хранятся в БД как String.
// Это позволяет менять иконки без миграций БД.
// Используем Icons.Rounded — скруглённые, читаемые внутри цветного круга (как в CoinKeeper).

package com.acetools.finance.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.vector.ImageVector

object IconMapper {

    // Основной метод: ключ из БД -> ImageVector.
    // Если ключ не распознан — возвращаем fallback (Category).
    fun get(iconKey: String): ImageVector {
        return when (iconKey.lowercase()) {
            // --- Счета ---
            "payments" -> Icons.Rounded.Payments
            "credit_card" -> Icons.Rounded.CreditCard
            "savings" -> Icons.Rounded.Savings

            // --- Доходы ---
            "work" -> Icons.Rounded.Work
            "trending_up" -> Icons.Rounded.TrendingUp
            "card_giftcard" -> Icons.Rounded.CardGiftcard

            // --- Расходы ---
            "shopping_cart" -> Icons.Rounded.ShoppingCart
            "local_cafe" -> Icons.Rounded.LocalCafe
            "directions_bus" -> Icons.Rounded.DirectionsBus
            "home" -> Icons.Rounded.Home
            "local_gas_station" -> Icons.Rounded.LocalGasStation
            "checkroom" -> Icons.Rounded.Checkroom
            "movie" -> Icons.Rounded.Movie
            "medical_services" -> Icons.Rounded.MedicalServices
            "phone_android" -> Icons.Rounded.PhoneAndroid

            // --- Fallback ---
            else -> Icons.Rounded.Category
        }
    }
}