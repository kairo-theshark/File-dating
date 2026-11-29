package dev.kairo.filedating.ui.permissions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.kairo.filedating.domain.model.CategoryType

/**
 * Shown in place of the card deck when the active category lacks its required system permission.
 */
@Composable
fun CategoryPermissionGate(
    category: CategoryType,
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (title, description, buttonLabel) = when (category) {
        CategoryType.PHOTOS -> Triple(
            "Нужен доступ к фото",
            "Чтобы просматривать фотографии и перемещать ненужные в системную корзину, разрешите доступ к изображениям.",
            "Разрешить доступ к фото",
        )
        CategoryType.VIDEOS -> Triple(
            "Нужен доступ к видео",
            "Чтобы просматривать видеоролики и отправлять лишние в корзину, разрешите доступ к видео.",
            "Разрешить доступ к видео",
        )
        CategoryType.FILES -> Triple(
            "Нужен доступ к файлам",
            "Чтобы находить крупные файлы (> 5 МБ) и содержимое Загрузок/Документов без папки Android/, включите доступ ко всем файлам.",
            "Открыть настройки доступа",
        )
        CategoryType.APPS -> Triple(
            "Нужен доступ к статистике использования",
            "Чтобы показывать, когда вы в последний раз запускали приложение, включите доступ к статистике использования.",
            "Разрешить статистику",
        )
        CategoryType.FAVORITES -> Triple(
            "Любимое",
            "Для отображения избранных файлов выдайте разрешения исходным категориям.",
            "Настройки",
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.LockOpen,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(64.dp),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = onRequestPermission) {
            Text(text = buttonLabel)
        }
    }
}
