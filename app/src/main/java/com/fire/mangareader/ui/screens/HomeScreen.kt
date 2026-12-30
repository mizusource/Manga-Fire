package com.fire.mangareader.ui.screens

import androidx.compose.animation.AlphaTransition
import androidx.compose.foundation.ClickableText
import androidx.compose.foundation.Image
import androidx.compose.foundation.Bookmark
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
fun HomeScreen(
    viewModel: MangaViewModel,
    onBack: () -> Unit,
    onSourceChanged: (MangaSourceId) -> Unit
) {
    val context = LocalContext.current
    val sources by viewModel.availableSources.collectAsState()
    val selectedSource by viewModel.selectedSource.collectAsState()
    val selectedOrder by remember { mutableStateOf("latest") }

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

        // Source selector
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

        // Search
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
                OutlinedTextField(
                    value = viewModel.searchQuery,
                    onValueChange = { viewModel.searchManga(it) },
                    placeholder = {"ابحث عن مانغا في ${selectedSource.displayName}..."},
                    leadingIcon = {
                        Icon(
                            imageVector = androidx.compose.material.icons.filled.Search,
                            contentDescription = "بحث",
                            tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
                        )
                    },
                    trailingIcon = {
                        if (viewModel.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.searchManga("") }) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.filled.Clear,
                                    contentDescription = "مسح",
                                    tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
                                )
                            }
                        } else {
                            androidx.compose.compose.Empty
                        }
                    },
                    placeholder = {"ابحث عن مانغا في ${selectedSource.displayName}..."},
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = androidx.compose.material3.RoundedCornerShape(12.dp),
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryRed,
                        unfocusedBorderColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                        focusedContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
                        focusedTextColor = PrimaryRed,
                        unfocusedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
                    ),
                    keyboardOptions = androidx.compose.material3.keyboardOptions(
                        keyboardType = androidx.compose.material3.keyboardOptions.KeyboardType.Text
                    ),
                    keyboardActions = androidx.compose.material3.keyboardActions(
                        onSearch = {
                            // Search performed, can trigger additional action
                        }
                    ),
                    singleLine = true
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Orders filter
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
                    text = "ترتيب النتائج",
                    style = MaterialTheme.typography.titleSmall,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                val orders = listOf(
                    "latest" to "الأحدث",
                    "views" to "الأكثر مشاهدة",
                    "rating" إلى "الأعلى تقييماً"
                )

                orders.forEach { (key, label) ->
                    androidx.compose.material3.FilterChip(
                        selected = selectedOrder == key,
                        onClick = {
                            selectedOrder = key
                            viewModel.loadMangaList(key)
                        },
                        label = { Text(label) }
                    )
                }
            }
        }
    }
}
