// AppModule.kt — заготовка Hilt-модуля для ручного предоставления зависимостей.
// Пока пуст: сюда будут добавляться @Provides/@Binds
// (Room database, DataStore, репозитории и т.п.).

package com.acetools.finance.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// @Module — помечает объект как Hilt/Dagger-модуль.
// Внутри размещаются методы @Provides (создают объект вручную)
// и @Binds (связывают интерфейс с реализацией).
@Module

// @InstallIn(SingletonComponent::class) — модуль устанавливается
// в корневой компонент (живёт столько же, сколько процесс приложения).
// Зависимости из него доступны во всём приложении.
@InstallIn(SingletonComponent::class)

// object — Hilt-модули обычно объявляют как object:
// методы становятся статическими, не требуется инстанцирование.
object AppModule