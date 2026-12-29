package com.fire.mangareader.data

import android.content.Context
import android.content.SharedPreferences
import com.fire.mangareader.engine.DilarEngine
import com.fire.mangareader.engine.GenericEngine
import com.fire.mangareader.engine.MadaraEngine
import com.fire.mangareader.model.Chapter
import com.fire.mangareader.model.MangaDetails
import com.fire.mangareader.model.MangaItem
import com.fire.mangareader.model.MangaSourceId
import com.fire.mangareader.model.ReaderPage
import com.fire.mangareader.model.ReadingProgress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

class MangaRepository(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("manga_reader_prefs", Context.MODE_PRIVATE)

    // محركات المصادر الثابتة
    private val starzEngine = MadaraEngine(MangaSourceId.companion.byName("MANGA_STARZ")!!)
    private val sparkEngine = MadaraEngine(MangaSourceId.companion.byName("MANGA_SPARK")!!)
    private val mangalikEngine = MadaraEngine(MangaSourceId.companion.byName("MANGALIK")!!)
    private val dilarEngine = DilarEngine()

    private val _favorites = MutableStateFlow<List<MangaItem>>(emptyList())
    val favorites: StateFlow<List<MangaItem>> = _favorites.asStateFlow()

    private val _history = MutableStateFlow<Map<String, ReadingProgress>>(emptyMap())
    val history: StateFlow<Map<String, ReadingProgress>> = _history.asStateFlow()

    init {
        loadFavorites()
        loadHistory()
    }

    // ------------------------------------------------------------------
    // إدارة المصادر (الثابتة + المخصصة)
    // ------------------------------------------------------------------

    /** جميع المصادر المتاحة: المدمجة والثابتة + المصادر المضافة من المستخدم. */
    fun availableSources(): List<MangaSourceId> {
        val builtIn = MangaSourceId.companion.BUILT_IN
        val custom = loadCustomSources()
        return builtIn + custom
    }

    /** البحث عن مصدر по الاسم (ثابت أو مخصص). */
    fun findSource(name: String): MangaSourceId? {
        return availableSources().firstOrNull { it.name == name }
    }

    /** إضافة مصدر مخصص وحفظه في التفضيلات. */
    fun addCustomSource(source: MangaSourceId) {
        val existing = loadCustomSources().mutableListOf()
        existing.removeAll { it.name == source.name }
        existing.add(source)
        saveCustomSources(existing)
    }

    /** حذف مصدر مخصص باسمه. */
    fun removeCustomSource(name: String) {
        val existing = loadCustomSources().mutableListOf()
        existing.removeAll { it.name == name }
        saveCustomSources(existing)
    }

    /** إرجاع المحرك المناسب لنوع المصدر المعطى. */
    fun engineFor(sourceId: MangaSourceId): Any {
        return when {
            sourceId.isMadara -> MadaraEngine(sourceId)
            sourceId.name == "DILAR_TUBE" -> DilarEngine()
            else -> GenericEngine(sourceId)
        }
    }

    private fun loadCustomSources(): List<MangaSourceId> {
        val jsonStr = prefs.getString("custom_sources", "[]") ?: "[]"
        return try {
            val array = JSONArray(jsonStr)
            val list = mutableListOf<MangaSourceId>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val cssObj = obj.optJSONObject("cssConfig")
                val cssConfig = if (cssObj != null) {
                    CssConfig(
                        listContainerSelector = cssObj.optString("listContainerSelector", ""),
                        itemSelector = cssObj.optString("itemSelector", ""),
                        titleSelector = cssObj.optString("titleSelector", ""),
                        linkSelector = cssObj.optString("linkSelector", ""),
                        coverSelector = cssObj.optString("coverSelector", ""),
                        chaptersContainerSelector = cssObj.optString("chaptersContainerSelector", ""),
                        chapterLinkSelector = cssObj.optString("chapterLinkSelector", ""),
                        pageImageSelector = cssObj.optString("pageImageSelector", "")
                    )
                } else null
                list.add(
                    MangaSourceId(
                        name = obj.getString("name"),
                        displayName = obj.getString("displayName"),
                        baseUrl = obj.getString("baseUrl"),
                        isMadara = obj.optBoolean("isMadara", false),
                        isCustom = obj.optBoolean("isCustom", true),
                        cssConfig = cssConfig
                    )
                )
            }
            list
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    private fun saveCustomSources(sources: List<MangaSourceId>) {
        val array = JSONArray()
        for (source in sources) {
            val obj = JSONObject().apply {
                put("name", source.name)
                put("displayName", source.displayName)
                put("baseUrl", source.baseUrl)
                put("isMadara", source.isMadara)
                put("isCustom", source.isCustom)
                source.cssConfig?.let { css ->
                    put("cssConfig", JSONObject().apply {
                        put("listContainerSelector", css.listContainerSelector)
                        put("itemSelector", css.itemSelector)
                        put("titleSelector", css.titleSelector)
                        put("linkSelector", css.linkSelector)
                        put("coverSelector", css.coverSelector)
                        put("chaptersContainerSelector", css.chaptersContainerSelector)
                        put("chapterLinkSelector", css.chapterLinkSelector)
                        put("pageImageSelector", css.pageImageSelector)
                    })
                }
            }
            array.put(obj)
        }
        prefs.edit().putString("custom_sources", array.toString()).apply()
    }

    // ------------------------------------------------------------------
    // جلب البيانات (يستخدم المحرك المناسب لكل مصدر)
    // ------------------------------------------------------------------

    suspend fun getMangaList(sourceId: MangaSourceId, page: Int = 1, order: String = "latest"): List<MangaItem> {
        val engine = engineFor(sourceId)
        return when (engine) {
            is MadaraEngine -> engine.getMangaList(page, order)
            is DilarEngine -> engine.getMangaList(page)
            is GenericEngine -> engine.getMangaList(page, order)
            else -> emptyList()
        }
    }

    suspend fun searchManga(sourceId: MangaSourceId, query: String, page: Int = 1): List<MangaItem> {
        val engine = engineFor(sourceId)
        return when (engine) {
            is MadaraEngine -> engine.searchManga(query, page)
            is DilarEngine -> engine.searchManga(query)
            is GenericEngine -> engine.searchManga(query, page)
            else -> emptyList()
        }
    }

    suspend fun getMangaDetails(sourceId: MangaSourceId, mangaUrl: String): MangaDetails {
        val engine = engineFor(sourceId)
        return when (engine) {
            is MadaraEngine -> engine.getMangaDetails(mangaUrl)
            is DilarEngine -> engine.getMangaDetails(mangaUrl)
            is GenericEngine -> engine.getMangaDetails(mangaUrl)
            else -> throw IllegalArgumentException("لا يدعم هذا المصدر: ${sourceId.displayName}")
        }
    }

    suspend fun getChapterPages(chapterUrl: String, referer: String): List<ReaderPage> {
        // الفصول تُستخرج عبر محرك Dilar ك af fallback أو عبر Generic حسب الحاجة؛
        // يتم استخدام NetworkClient مباشرة داخل المحركات، لذا هنا نستدعي المحرك الأنسب حسب الرابط.
        val engine = DilarEngine()
        return engine.getChapterPages(chapterUrl)
    }

    // ------------------------------------------------------------------
    // المفضلة والتاريخ (بدون تغيير)
    // ------------------------------------------------------------------

    suspend fun toggleFavorite(manga: MangaItem) {
        val current = _favorites.value.toMutableList()
        val index = current.indexOfFirst { it.id == manga.id && it.sourceId.name == manga.sourceId.name }
        if (index >= 0) {
            current.removeAt(index)
        } else {
            current.add(manga)
        }
        _favorites.value = current
        saveFavorites(current)
    }

    fun isFavorite(mangaId: String): Boolean {
        return _favorites.value.any { it.id == mangaId }
    }

    private fun loadFavorites() {
        val jsonStr = prefs.getString("favorites_list", "[]") ?: "[]"
        try {
            val array = JSONArray(jsonStr)
            val list = mutableListOf<MangaItem>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val sourceName = obj.optString("sourceId", "MANGA_STARZ")
                val source = findSource(sourceName) ?: MangaSourceId.companion.byName(sourceName)!!
                list.add(
                    MangaItem(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        url = obj.getString("url"),
                        coverUrl = obj.getString("coverUrl"),
                        latestChapter = obj.optString("latestChapter", null).ifBlank { null },
                        rating = obj.optString("rating", null).ifBlank { null },
                        sourceId = source
                    )
                )
            }
            _favorites.value = list
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun saveFavorites(list: List<MangaItem>) {
        val array = JSONArray()
        for (item in list) {
            val obj = JSONObject().apply {
                put("id", item.id)
                put("title", item.title)
                put("url", item.url)
                put("coverUrl", item.coverUrl)
                put("latestChapter", item.latestChapter ?: "")
                put("rating", item.rating ?: "")
                put("sourceId", item.sourceId.name)
            }
            array.put(obj)
        }
        prefs.edit().putString("favorites_list", array.toString()).apply()
    }

    private fun loadHistory() {
        val jsonStr = prefs.getString("reading_history", "{}") ?: "{}"
        try {
            val jsonObject = JSONObject(jsonStr)
            val map = mutableMapOf<String, ReadingProgress>()
            for (key in jsonObject.keys()) {
                val obj = jsonObject.getJSONObject(key)
                map[key] = ReadingProgress(
                    mangaId = obj.getString("mangaId"),
                    chapterId = obj.getString("chapterId"),
                    chapterName = obj.getString("chapterName"),
                    pageIndex = obj.optInt("pageIndex", 0),
                    timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                )
            }
            _history.value = map
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun saveHistory(map: Map<String, ReadingProgress>) {
        val jsonObject = JSONObject()
        for ((key, item) in map) {
            val obj = JSONObject().apply {
                put("mangaId", item.mangaId)
                put("chapterId", item.chapterId)
                put("chapterName", item.chapterName)
                put("pageIndex", item.pageIndex)
                put("timestamp", item.timestamp)
            }
            jsonObject.put(key, obj)
        }
        prefs.edit().putString("reading_history", jsonObject.toString()).apply()
    }

    companion object {
        fun byName(name: String): MangaSourceId? = MangaSourceId.companion.byName(name)
    }
}
