package dev.kairo.filedating.domain.model

/**
 * Top-level storage cleanup categories presented on the deck screen.
 */
enum class CategoryType(val label: String) {
    PHOTOS("Фото"),
    VIDEOS("Видео"),
    FILES("Файлы"),
    APPS("Приложения"),
}
