package com.fire.mangareader.model

/**
 * إعدادات منتقيات CSS للمصادر المخصصة التي تعتمد على كشط HTML عام.
 * تُستخدم في [GenericEngine] لاستخراج العناصر من صفحات المصدر.
 */
data class CssConfig(
    /** منتقي الحاوية التي تحتوي على قائمة المانجا في صفحة الاستكشاف */
    val listContainerSelector: String = "",
    /** منتقي عنصر المانجا الواحد داخل القائمة */
    val itemSelector: String = "",
    /** منتقي عنوان المانجا داخل العنصر */
    val titleSelector: String = "",
    /** منتقي رابط صفحة التفاصيل داخل العنصر */
    val linkSelector: String = "",
    /** منتقي صورة الغلاف داخل العنصر */
    val coverSelector: String = "",
    /** منتقي حاوية الفصول في صفحة التفاصيل */
    val chaptersContainerSelector: String = "",
    /** منتقي رابط الفصل الواحد */
    val chapterLinkSelector: String = "",
    /** منتقي صور_pages الفصل في صفحة القارئ */
    val pageImageSelector: String = ""
)

/**
 * معرف مصدر المانغا. يدعم المصادر الثابتة المدمجة في التطبيق والمصادر المخصصة
 * التي يضيفها المستخدم عبر شاشة الإعدادات.
 *
 * الحقل [name] هو المعرّف الداخلي الفريد (مثال: MANGA_STARZ أو custom_1).
 * الحقل [isCustom] يحدد ما إذا كان المصدر مضافًا من قبل المستخدم.
 * الحقل [cssConfig] يُستخدم فقط للمصادر المخصصة من نوع HTML عام.
 */
data class MangaSourceId(
    val name: String,
    val displayName: String,
    val baseUrl: String,
    val isMadara: Boolean,
    val isCustom: Boolean = false,
    val cssConfig: CssConfig? = null
) {
    /** المعرّف usato ككي في SharedPreferences للتقدم والمفضلة. */
    companion object {
        /** جميع المصادر الثابتة المدمجة في التطبيق. */
        val BUILT_IN: List<MangaSourceId> = listOf(
            MangaSourceId(
                name = "MANGA_STARZ",
                displayName = "Manga Starz",
                baseUrl = "https://manga-starz.net",
                isMadara = true,
                isCustom = false
            ),
            MangaSourceId(
                name = "MANGA_SPARK",
                displayName = "Manga Spark",
                baseUrl = "https://manga-spark.net",
                isMadara = true,
                isCustom = false
            ),
            MangaSourceId(
                name = "MANGALIK",
                displayName = "Mangalik",
                baseUrl = "https://mangalik.net",
                isMadara = true,
                isCustom = false
            ),
            MangaSourceId(
                name = "DILAR_TUBE",
                displayName = "Dilar Tube",
                baseUrl = "https://dilar.tube",
                isMadara = false,
                isCustom = false
            )
        )

        /** البحث عن مصدر ثابت باسمه. */
        fun byName(name: String): MangaSourceId? = BUILT_IN.find { it.name == name }
    }

    /** خاصية الـ sourceKey - unique key في SharedPreferences */
    val sourceKey: String
        get() = if (isCustom) "custom:$name" else name
}

data class MangaItem(
    val id: String,
    val title: String,
    val url: String,
    val coverUrl: String,
    val latestChapter: String? = null,
    val rating: String? = null,
    val sourceId: MangaSourceId
)

data class MangaDetails(
    val id: String,
    val title: String,
    val url: String,
    val coverUrl: String,
    val description: String,
    val author: String? = null,
    val status: String? = null,
    val genres: List<String> = emptyList(),
    val chapters: List<Chapter> = emptyList(),
    val sourceId: MangaSourceId
)

data class Chapter(
    val id: String,
    val name: String,
    val url: String,
    val date: String? = null,
    val number: Float = 0f
)

data class ReaderPage(
    val index: Int,
    val imageUrl: String,
    val referer: String
)

data class ReadingProgress(
    val mangaId: String,
    val chapterId: String,
    val chapterName: String,
    val pageIndex: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)
