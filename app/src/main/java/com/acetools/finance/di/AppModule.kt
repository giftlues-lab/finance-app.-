// AppModule.kt — заготовка Hilt-модуля для ручного предоставления зависимостей.
// На текущем этапе модуль пуст: он нужен как «каркас», чтобы позже добавлять сюда
// @Provides/@Binds-методы (например, для Room database, DataStore, репозиториев,
// Retrofit/OkHttp и т.п.), не меняя структуру пакета di/.
//
// Пакет di (dependency injection) — стандартное место для Hilt-модулей.

package com.acetools.finance.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// @Module — помечает класс как Hilt/Dagger-модуль.
// Внутри такого класса размещаются методы @Provides (создают объект вручную)
// и @Binds (связывают интерфейс с реализацией).
// Сейчас методов нет — модуль объявлен, но ничего не предоставляет;
// это валидно: Hilt просто зарегистрирует пустой модуль в графе.
@Module

// @InstallIn(SingletonComponent::class) — указывает, в какой компонент Hilt
// установить этот модуль.
// SingletonComponent — корневой компонент, живущий столько же, сколько процесс
// приложения. Зависимости, предоставленные здесь (без скоупа или с @Singleton),
// доступны во всём приложении: в Activity, ViewModel, других модулях и т.д.
// Альтернативы (для справки):
//   • ActivityRetainedComponent — живёт дольше Activity (переживает поворот экрана);
//   • ViewModelComponent       — скоуп ViewModel;
//   • ActivityComponent        — скоуп Activity;
//   • FragmentComponent        — скоуп Fragment.
@InstallIn(SingletonComponent::class)

// object, а не class — потому что Hilt-модули обычно объявляют как object:
// это даёт статические методы @Provides/@JvmStatic и не требует инстанцирования.
// Пустое тело `object AppModule` без фигурных скобок — синтаксически корректно
// в Kotlin (аналогично пустому классу).
object AppModule