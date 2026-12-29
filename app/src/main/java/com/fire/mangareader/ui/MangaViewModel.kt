package com.fire.mangareader.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fire.mangareader.data.MangaRepository
import com.fire.mangareader.model.Chapter
import com.fire.mangareader.model.CssConfig
import com.fire.mangareader.model.MangaDetails
import com.fire.mangareader.model.MangaItem
import com.fire.mangareader.model.MangaSourceId
import com.fire.mangareader.model.ReaderPage
import com.fire.mangareader.model.ReadingProgress
import com.fire.mangareader.network.NetworkClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    object Idle : UiState<Nothing>
    object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String, val isCloudflare: Boolean = false, val blockedUrl: String? = null) : UiState<Nothing>
}

class MangaViewModel(application: Application) : AndroidViewModel(application) {

    val repository = MangaRepository(application)

    // --- المصادر ---
    private val _selectedSource = MutableStateFlow<MangaSourceId>(
        MangaSourceId.companion.BUILT_IN.first()
    )
    val selectedSource: StateFlow<MangaSourceId> = _selectedSource.asStateFlow()

    private val _availableSources = MutableStateFlow<List<MangaSourceId>>(repository.availableSources())
    val availableSources: StateFlow<List<MangaSourceId>> = _availableSources.asStateFlow()

    fun setSelectedSource(source: MangaSourceId) {
        _selectedSource.value = source
    }

    fun refreshSources() {
        // إعادة تحميل قائمة المصادر من التخزين (لإظهار المصادر المضافة حديثًا)
        val sources = repository.availableSources()
        // لا نملك StateFlow مباشرة للمصادر، لذا نُحدث عبر الدالة المتاحة في شاشة الإعدادات
    }

    // --- قائمة الاستكشاف ---
    private val _mangaListState = MutableStateFlow<UiState<List<MangaItem>>>(UiState.Loading)
    val mangaListState: StateFlow<UiState<List<MangaItem>>> = _mangaListState.asStateFlow()

    // --- البحث ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchState = MutableStateFlow<UiState<List<MangaItem>>>(UiState.Idle)
    val searchState: StateFlow<UiState<List<MangaItem>>> = _searchState.asStateFlow()

    // --- التفاصيل ---
    private val _detailsState = MutableStateFlow<UiState<MangaDetails>>(UiState.Idle)
    val detailsState: StateFlow<UiState<MangaDetails>> = _detailsState.asStateFlow()

    // --- القارئ ---
    private val _readerState = MutableStateFlow<UiState<List<ReaderPage>>>(UiState.Idle)
    val readerState: StateFlow<UiState<List<ReaderPage>>> = _readerState.asStateFlow()

    private val _currentChapter = MutableStateFlow<Chapter?>(null)
    val currentChapter: StateFlow<Chapter?> = _currentChapter.asStateFlow()

    // --- Cloudflare ---
    private val _cloudflareTargetUrl = MutableStateFlow<String?>(null)
    val cloudflareTargetUrl: StateFlow<String?> = _cloudflareTargetUrl.asStateFlow()

    // ------------------------------------------------------------------
    // عمليات البيانات
    // ------------------------------------------------------------------

    fun loadMangaList(page: Int = 1, order: String = "latest") {
        viewModelScope.launch {
            _mangaListState.value = UiState.Loading
            try {
                val items = repository.getMangaList(_selectedSource.value, page, order)
                _mangaListState.value = UiState.Success(items)
            } catch (e: NetworkClient.CloudflareBlockedException) {
                _mangaListState.value = UiState.Error("مصدر محمي بواسطة Cloudflare، يرجى التحقق.", isCloudflare = true, blockedUrl = e.url)
            } catch (e: Exception) {
                _mangaListState.value = UiState.Error(e.localizedMessage ?: "فشل في تحميل قائمة المانغا.")
            }
        }
    }

    fun searchManga(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            _searchState.value = UiState.Loading
            try {
                val items = repository.searchManga(_selectedSource.value, query)
                _searchState.value = UiState.Success(items)
            } catch (e: NetworkClient.CloudflareBlockedException) {
                _searchState.value = UiState.Error("مصدر محمي بواسطة Cloudflare، يرجى التحقق.", isCloudflare = true, blockedUrl = e.url)
            } catch (e: Exception) {
                _searchState.value = UiState.Error(e.localizedMessage ?: "فشل في البحث.")
            }
        }
    }

    fun loadMangaDetails(manga: MangaItem) {
        viewModelScope.launch {
            _detailsState.value = UiState.Loading
            try {
                val details = repository.getMangaDetails(manga.sourceId, manga.url)
                _detailsState.value = UiState.Success(details)
            } catch (e: NetworkClient.CloudflareBlockedException) {
                _detailsState.value = UiState.Error("مصدر محمي بواسطة Cloudflare، يرجى التحقق.", isCloudflare = true, blockedUrl = e.url)
            } catch (e: Exception) {
                _detailsState.value = UiState.Error(e.localizedMessage ?: "فشل في تحميل تفاصيل المانغا.")
            }
        }
    }

    fun loadChapterPages(chapter: Chapter, details: MangaDetails) {
        _currentChapter.value = chapter
        viewModelScope.launch {
            _readerState.value = UiState.Loading
            try {
                val pages = repository.getChapterPages(chapter.url, details.url)
                _readerState.value = UiState.Success(pages)
            } catch (e: NetworkClient.CloudflareBlockedException) {
                _readerState.value = UiState.Error("مصدر محمي بواسطة Cloudflare، يرجى التحقق.", isCloudflare = true, blockedUrl = e.url)
            } catch (e: Exception) {
                _readerState.value = UiState.Error(e.localizedMessage ?: "فشل في تحميل صور الفصل.")
            }
        }
    }

    fun triggerCloudflareBypass(url: String) {
        _cloudflareTargetUrl.value = url
    }

    fun onCloudflareResolved() {
        val url = _cloudflareTargetUrl.value
        _cloudflareTargetUrl.value = null
        if (_detailsState.value is UiState.Error) {
            val cur = (_detailsState.value as UiState.Error).blockedUrl
            if (cur != null) {
                viewModelScope.launch {
                    try {
                        val details = repository.getMangaDetails(_selectedSource.value, cur)
                        _detailsState.value = UiState.Success(details)
                    } catch (e: Exception) {
                        _detailsState.value = UiState.Error(e.localizedMessage ?: "حدث خطأ أثناء المحاولة.")
                    }
                }
            }
        } else if (_readerState.value is UiState.Error) {
            val ch = _currentChapter.value
            val det = (_detailsState.value as? UiState.Success)?.data
            if (ch != null && det != null) {
                loadChapterPages(ch, det)
            }
        } else {
            loadMangaList()
        }
    }

    fun dismissCloudflare() {
        _cloudflareTargetUrl.value = null
    }

    fun toggleFavorite(manga: MangaItem) {
        repository.toggleFavorite(manga)
    }

    fun isFavorite(mangaId: String): Boolean {
        return repository.isFavorite(mangaId)
    }

    // --- إدارة المصادر المخصصة ---
    fun addCustomSource(
        name: String,
        displayName: String,
        baseUrl: String,
        isMadara: Boolean,
        isCustom: Boolean,
        cssConfig: CssConfig?
    ) {
        val source = MangaSourceId(
            name = name,
            displayName = displayName,
            baseUrl = baseUrl,
            isMadara = isMadara,
            isCustom = isCustom,
            cssConfig = cssConfig
        )
        repository.addCustomSource(source)
        // تحديث قائمة المصادر المرصودة في واجهة الإعدادات
        _availableSources.value = repository.availableSources()
    }

    fun removeCustomSource(name: String) {
        repository.removeCustomSource(name)
        _availableSources.value = repository.availableSources()
    }
}
