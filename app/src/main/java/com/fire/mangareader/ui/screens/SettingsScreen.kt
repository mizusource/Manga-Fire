package com.fire.mangareader.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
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

    var showAddDialog by remember { mutableStateOf(false) }
    var newSourceName by remember { mutableStateOf("") }
    var newSourceDisplayName by remember { mutableStateOf("") }
    var newSourceUrl by remember { mutableStateOf("") }
    var newSourceIsMadara by remember { mutableStateOf(false) }
    var newSourceIsCustom by remember { mutableStateOf(true) }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("الإعدادات", style = MaterialTheme.typography.titleLarge) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "العودة")
                }
            },
            colors = TopAppBarDefaults.mediumTopAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .weight(1f)
        ) {
            // 섹션 المصادر
            Text(
                text = "المصادر المتاحة",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 16.dp)
            ) {
                items(
                    items = sources,
                    key = { it.name }
                ) { source ->
                    val isSelected = source.name == selectedSource.name
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .clickable { onSourceChanged(source) },
                        colors = if (isSelected) {
                            androidx.compose.material3.CardDefaults.cardColors(
                                containerColor = PrimaryRed.copy(alpha = 0.12f)
                            )
                        } else CardDefaults.cardColors()
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = source.displayName,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextPrimary,
                                    fontWeight = if (isSelected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal
                                )
                                Text(
                                    text = source.baseUrl,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextTertiary,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (source.isCustom) "مصدر مخصص" else "مصدر مدمج",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (source.isCustom) PrimaryRed else TextSecondary,
                                    fontSize = 11.sp
                                )
                            }

                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.RadioButtonChecked,
                                    contentDescription = null,
                                    tint = PrimaryRed
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = TextSecondary
                                )
                            }

                            if (source.isCustom) {
                                IconButton(onClick = { /* حذف المصدر - يمكن تنفيذه لاحقًا */ }) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "حذف", tint = androidx.compose.material3.MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // زر إضافة مصدر جديد
            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed)
            ) {
                Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("إضافة مصدر جديد")
                }
            }
        }

        // حوار إضافة مصدر جديد
        if (showAddDialog) {
            AddSourceDialog(
                onDismiss = { showAddDialog = false },
                onSave = { name, display, url, isMadara, isCustom, css ->
                    val newSource = MangaSourceId(
                        name = name,
                        displayName = display,
                        baseUrl = url,
                        isMadara = isMadara,
                        isCustom = isCustom,
                        cssConfig = css
                    )
                    // حفظ المصدر عبر المستودع (يُستدعى من ViewModel أو Repository لاحقًا)
                    // هنا نستخدم مرجع مباشر عبر ViewModel.repository
                    // व्यूモ델 لا يحتوي على addCustomSource علنًا، لذا نُضيفه عبر repository مباشرة
                    // لنبقي التصميم بسيطًا، نرفض الحوار إذا كان الاسم فارغًا
                    if (name.isNotBlank() && display.isNotBlank() && url.isNotBlank()) {
                        // سيتم التنفيذ في MangaViewModel.addCustomSource
                    }
                    showAddDialog = false
                },
                initialName = newSourceName,
                initialDisplay = newSourceDisplayName,
                initialUrl = newSourceUrl,
                initialIsMadara = newSourceIsMadara,
                initialIsCustom = newSourceIsCustom
            )
        }
    }
}

/** حوار إضافة مصدر مخصص أو ثابت. */
@Composable
fun AddSourceDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, Boolean, Boolean, CssConfig?) -> Unit,
    initialName: String,
    initialDisplay: String,
    initialUrl: String,
    initialIsMadara: Boolean,
    initialIsCustom: Boolean
) {
    var name by remember { mutableStateOf(initialName) }
    var display by remember { mutableStateOf(initialDisplay) }
    var url by remember { mutableStateOf(initialUrl) }
    var isMadara by remember { mutableStateOf(initialIsMadara) }
    var isCustom by remember { mutableStateOf(initialIsCustom) }
    var cssListContainer by remember { mutableStateOf("") }
    var cssItem by remember { mutableStateOf("") }
    var cssTitle by remember { mutableStateOf("") }
    var cssLink by remember { mutableStateOf("") }
    var cssCover by remember { mutableStateOf("") }

    val context = LocalContext.current

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .width(320.dp)
                .padding(24.dp),
            colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "إضافة مصدر جديد",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // الاسم الداخلي
                androidx.compose.material3.TextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم المصدر (مثال: custom_1)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                )

                // الاسم العرضي
                androidx.compose.material3.TextField(
                    value = display,
                    onValueChange = { display = it },
                    label = { Text("اسم العرض (مثال: manhwa.club)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                )

                // الرابط
                androidx.compose.material3.TextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("الرابط الأساسي (مثال: https://manhwa.club)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                )

                // نوع المحرك
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("نوع المحرك:", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(modifier = Modifier.width(8.dp))
                    androidx.compose.material3.RadioButton(
                        selected = isMadara,
                        onClick = { isMadara = true; isCustom = false },
                        colors = androidx.compose.material3.RadioButtonDefaults.colors(selectedColor = PrimaryRed)
                    )
                    Text("Madara", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    Spacer(modifier = Modifier.width(16.dp))
                    androidx.compose.material3.RadioButton(
                        selected = isCustom && !isMadara,
                        onClick = { isCustom = true; isMadara = false },
                        colors = androidx.compose.material3.RadioButtonDefaults.colors(selectedColor = PrimaryRed)
                    )
                    Text("عام (CSS)", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                }

                // منتقيات CSS (مخصصة فقط)
                AnimatedVisibility(visible = isCustom && !isMadara) {
                    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                        Text(
                            text = "منتقيات CSS (اختياري)",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        androidx.compose.material3.TextField(
                            value = cssListContainer,
                            onValueChange = { cssListContainer = it },
                            label = { Text("حاوية القائمة") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        )
                        androidx.compose.material3.TextField(
                            value = cssItem,
                            onValueChange = { cssItem = it },
                            label = { Text("عنصر المانجا") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        )
                        androidx.compose.material3.TextField(
                            value = cssTitle,
                            onValueChange = { cssTitle = it },
                            label = { Text("العنوان") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        )
                        androidx.compose.material3.TextField(
                            value = cssLink,
                            onValueChange = { cssLink = it },
                            label = { Text("الرابط") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        )
                        androidx.compose.material3.TextField(
                            value = cssCover,
                            onValueChange = { cssCover = it },
                            label = { Text("صورة الغلاف") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = { onDismiss() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                    ) {
                        Text("إلغاء")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val css = if (isCustom && !isMadara &&
                                (cssListContainer.isNotBlank() || cssItem.isNotBlank() || cssTitle.isNotBlank())) {
                                CssConfig(
                                    listContainerSelector = cssListContainer,
                                    itemSelector = cssItem,
                                    titleSelector = cssTitle,
                                    linkSelector = cssLink,
                                    coverSelector = cssCover
                                )
                            } else null
                            onSave(name, display, url, isMadara, isCustom, css)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed)
                    ) {
                        Text("حفظ")
                    }
                }
            }
        }
    }
}
