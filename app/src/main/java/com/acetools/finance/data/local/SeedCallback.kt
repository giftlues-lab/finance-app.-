// SeedCallback — заполняет БД стартовыми данными при первом создании.
// Использует raw SQL (execSQL) — сид срабатывает гарантированно в onCreate до любых запросов.

package com.acetools.finance.data.local

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

class SeedCallback : RoomDatabase.Callback() {

    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        seed(db)
    }

    private fun seed(db: SupportSQLiteDatabase) {

        // --- Стартовый счёт ---
        // Золотой цвет (0xFFF2C94C), иконка payments.
        // Пока один счёт «Наличные». Остальные пользователь добавит позже.
        db.execSQL(
            """
            INSERT INTO accounts (name, initialBalance, currency, color, icon, sortOrder, isArchived)
            VALUES ('Наличные', 0, 'RUB', ${0xFFF2C94C}, 'payments', 0, 0)
            """.trimIndent()
        )

        // --- Стартовые категории ДОХОДОВ (синие, как в CoinKeeper) ---
        // На старте только одна категория — «Зарплата».
        // Остальные пользователь добавит вручную (кнопка «+» на этапе 7–8).
        val incomeColor = 0xFF2F80ED
        db.execSQL(
            """
            INSERT INTO categories (name, type, color, icon, sortOrder, isArchived)
            VALUES ('Зарплата', 'INCOME', $incomeColor, 'work', 0, 0)
            """.trimIndent()
        )

        // --- Стартовые категории РАСХОДОВ ---
        // 10 категорий, разные цвета (зелёный/бирюзовый/оранжевый/красный/серый),
        // как в CoinKeeper.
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