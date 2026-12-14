// AppModule — заготовка Hilt-модуля для ручного предоставления зависимостей.
// Пока пуст: сюда позже добавляются @Provides/@Binds (Room, DataStore, репозитории).

package com.acetools.finance.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// @Module — помечает класс как Hilt-модуль
@Module
// @InstallIn(SingletonComponent::class) — модуль живёт столько же, сколько процесс приложения
@InstallIn(SingletonComponent::class)
object AppModule