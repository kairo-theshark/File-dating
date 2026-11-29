package dev.kairo.filedating.domain.model

/**
 * Top-level storage cleanup categories presented on the home and deck screens.
 */
enum class CategoryType(val label: String) {
    PHOTOS("Фото"),
    VIDEOS("Видео"),
    FILES("Файлы"),
    APPS("Приложения"),
    FAVORITES("Любимое"),
}
