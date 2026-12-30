package com.fire.mangareader.ui.screens

import androidx.compose.animation.AlphaTransition
import androidx.compose.foundation.ClickableText
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.BroadcastChannel
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fire.mangareader.model.CssConfig
import com.fire.mangareader.model.MangaSourceId
import com.fire.mangareader.ui.MangaViewModel
import com.fire.mangareader.ui.theme.BorderSubtle
import com.fire.mangareader.ui.theme.CardElevated
import com.fire.mangareader.ui.theme.PrimaryRed
import com.fire.mangareader.ui.theme.TextPrimary
import com.fire.mangareader.ui.theme.TextSecondary
import com.fire.mangareader.ui.theme.TextTertiary

@Composable
fun SettingsScreen(
    viewModel: MangaViewModel,
    onBack: () -> Unit,
    onSourceChanged: (MangaSourceId) -> Unit
) {
    val context = LocalContext.current
    val sources by viewModel.availableSources.collectAsState()
    val selectedSource by viewModel.selectedSource.collectAsState()

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = androidx.compose.foundation.Arrangement.spacedBy(12.dp)) {
        // Header
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "الإعدادات",
                    style = MaterialTheme.typography.titleMedium,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = androidx.compose.material.icons.filled.ArrowBack,
                        contentDescription = "العودة",
                        tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Source selection
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = androidx.compose.foundation.Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "اختر مصدر المانغا",
                    style = MaterialTheme.typography.titleSmall,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                    modifier = androidx.compose.ui.Modifier.padding(bottom = 4.dp)
                )

                if (sources.isEmpty()) {
                    Text(
                        text = "لا توجد مصادر متاحة",
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column {
                        for (source in sources) {
                            Box(
                                modifier = Modifier
                                    .clickable { onSourceChanged(source) }
                                    .fillMaxWidth()
                                    .padding(bottom = 4.dp),
                                contentAlignment = androidx.compose.ui.Alignment.Center
                            ) {
                                Text(
                                    text = source.displayName,
                                    style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                                    color = if (selectedSource.name == source.name) PrimaryRed else androidx.compose.material3.MaterialTheme.colorScheme.secondary,
                                    fontWeight = if (selectedSource.name == source.name) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Version info
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = androidx.compose.foundation.Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "المؤلف: mizusource",
                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "الإصدار: 1.0",
                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
