// IconMapper — ключ из БД → ImageVector.
// Этап 8: расширен до 30 иконок (используются в IconGrid диалога категории).
// Для расширения на внешние наборы (Font Awesome, Tabler, Feather)
// достаточно добавить новые ключи сюда — схема БД не меняется.

package com.acetools.finance.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalGroceryStore
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.vector.ImageVector

object IconMapper {

    fun get(iconKey: String): ImageVector {
        return when (iconKey.lowercase()) {
            // --- Счета ---
            "payments" -> Icons.Rounded.Payments
            "credit_card" -> Icons.Rounded.CreditCard
            "savings" -> Icons.Rounded.Savings
            "account_balance" -> Icons.Rounded.AccountBalance
            "wallet" -> Icons.Rounded.Wallet

            // --- Категории (30) ---
            "shopping_cart" -> Icons.Rounded.ShoppingCart
            "local_cafe" -> Icons.Rounded.LocalCafe
            "restaurant" -> Icons.Rounded.Restaurant
            "directions_bus" -> Icons.Rounded.DirectionsBus
            "directions_car" -> Icons.Rounded.DirectionsCar
            "local_gas_station" -> Icons.Rounded.LocalGasStation
            "home" -> Icons.Rounded.Home
            "build" -> Icons.Rounded.Build
            "medical_services" -> Icons.Rounded.MedicalServices
            "spa" -> Icons.Rounded.Spa
            "checkroom" -> Icons.Rounded.Checkroom
            "movie" -> Icons.Rounded.Movie
            "music_note" -> Icons.Rounded.MusicNote
            "sports_soccer" -> Icons.Rounded.SportsSoccer
            "fitness_center" -> Icons.Rounded.FitnessCenter
            "school" -> Icons.Rounded.School
            "flight" -> Icons.Rounded.Flight
            "pets" -> Icons.Rounded.Pets
            "phone_android" -> Icons.Rounded.PhoneAndroid
            "receipt_long" -> Icons.Rounded.ReceiptLong
            "card_giftcard" -> Icons.Rounded.CardGiftcard
            "work" -> Icons.Rounded.Work
            "trending_up" -> Icons.AutoMirrored.Rounded.TrendingUp
            "attach_money" -> Icons.Rounded.AttachMoney
            "business" -> Icons.Rounded.Business
            "monetization_on" -> Icons.Rounded.MonetizationOn
            "shopping_bag" -> Icons.Rounded.ShoppingBag
            "local_grocery_store" -> Icons.Rounded.LocalGroceryStore
            "category" -> Icons.Rounded.Category

            else -> Icons.Rounded.Category
        }
    }
}