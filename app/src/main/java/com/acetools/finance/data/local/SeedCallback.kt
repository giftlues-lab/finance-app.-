// SeedCallback — заполняет БД стартовыми данными при первом создании.
// Использует raw SQL (execSQL), чтобы не было циклической зависимости
// между Callback и DAO, и сид гарантированно выполнялся в onCreate до любых запросов.

package com.acetools.finance.data.local

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import java.time.LocalDate

class SeedCallback : RoomDatabase.Callback() {

    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        seed(db)
    }

    private fun seed(db: SupportSQLiteDatabase) {
        val today = LocalDate.now().toEpochDay()

        // --- Стартовый счёт ---
        // Золотой цвет (0xFFF2C94C), иконка payments
        db.execSQL(
            """
            INSERT INTO accounts (name, initialBalance, currency, color, icon, sortOrder, isArchived)
            VALUES ('Наличные', 0, 'RUB', ${0xFFF2C94C}, 'payments', 0, 0)
            """.trimIndent()
        )

        // --- Стартовые категории ДОХОДОВ (синие, как в CoinKeeper) ---
        val incomeColor = 0xFF2F80ED
        val incomeCategories = listOf(
            Triple("Зарплата", "work", 0),
            Triple("Инвестиции", "trending_up", 1),
            Triple("Подарок", "card_giftcard", 2)
        )
        incomeCategories.forEach { (name, icon, order) ->
            db.execSQL(
                """
                INSERT INTO categories (name, type, color, icon, sortOrder, isArchived)
                VALUES ('$name', 'INCOME', $incomeColor, '$icon', $order, 0)
                """.trimIndent()
            )
        }

        // --- Стартовые категории РАСХОДОВ (как в CoinKeeper: зелёные, оранжевые, красные, серые) ---
        val expenseCategories = listOf(
            ExpenseSeed("Продукты", "shopping_cart", 0, 0xFF2E7D6B),
            ExpenseSeed("Кафе", "local_cafe", 1, 0xFF27AE60),
            ExpenseSeed("Транспорт", "directions_bus", 2, 0xFF2E7D6B),
            ExpenseSeed("Жильё", "home", 3, 0xFF27AE60),
            ExpenseSeed("Бензин", "local_gas_station", 4, 0xFF2E7D6B),
            ExpenseSeed("Одежда", "checkroom", 5, 0xFFF2994A),
            ExpenseSeed("Развлечения", "movie", 6, 0xFFEB5757),
            ExpenseSeed("Здоровье", "medical_services", 7, 0xFF27AE60),
            ExpenseSeed("Связь", "phone_android", 8, 0xFF2E7D6B),
            ExpenseSeed("Прочее", "category", 9, 0xFF828282)
        )
        expenseCategories.forEach { c ->
            db.execSQL(
                """
                INSERT INTO categories (name, type, color, icon, sortOrder, isArchived)
                VALUES ('${c.name}', 'EXPENSE', ${c.color}, '${c.icon}', ${c.order}, 0)
                """.trimIndent()
            )
        }
    }

    // Вспомогательный data-класс для читаемости списка расходных категорий
    private data class ExpenseSeed(
        val name: String,
        val icon: String,
        val order: Int,
        val color: Long
    )
}