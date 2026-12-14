// AccountEntity — таблица счетов (наличные, карта, вклад и т.д.).
// Баланс счёта не хранится в таблице — он вычисляется как:
//   initialBalance + доходы - расходы + переводы_входящие - переводы_исходящие.
// Такой подход исключает рассинхрон и позволяет легко пересчитывать отчёты.

package com.acetools.finance.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class AccountEntity(
    // Автогенерируемый первичный ключ
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    // Название счёта (Наличные, Карта, Вклад...)
    val name: String,

    // Начальный баланс в минимальных единицах (копейки/центы).
    // Например, 100.50 ₽ хранится как 10050L.
    val initialBalance: Long = 0L,

    // Код валюты (ISO 4217). В MVP одна базовая валюта приложения.
    val currency: String = "RUB",

    // Цвет иконки счёта в ARGB (0xFFRRGGBB). По умолчанию золотой, как в CoinKeeper.
    val color: Long = 0xFFF2C94C,

    // Ключ иконки (маппится в ImageVector в UI, см. IconMapper на след. этапах)
    val icon: String = "payments",

    // Порядок сортировки в секции «Счета»
    val sortOrder: Int = 0,

    // Архивный счёт (скрыт из активного списка, но история сохраняется)
    val isArchived: Boolean = false
)