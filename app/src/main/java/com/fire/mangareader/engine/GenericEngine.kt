package com.fire.mangareader.engine

import com.fire.mangareader.model.Chapter
import com.fire.mangareader.model.MangaDetails
import com.fire.mangareader.model.MangaItem
import com.fire.mangareader.model.MangaSourceId
import com.fire.mangareader.model.ReaderPage
import com.fire.mangareader.network.NetworkClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jsoup.nodes.Document
import java.net.URLEncoder

/**
 * محرك عام للمصادر المخصصة التي يضيفها المستخدم عبر شاشة الإعدادع.
 * يعتمد على [CssConfig] لتحديد منتقيات HTML لاستخراج البيانات من أي موقع يدعم الكشط.
 */
class GenericEngine(private val source: MangaSourceId) {

    private val baseUrl = source.baseUrl.trimEnd('/')
    private val css = source.cssConfig

    private val listContainer: String by lazy { css?.listContainerSelector?.ifBlank { ".page-item-detail, .manga-item, .post-item, article" } ?: "" }
    private val itemSelector: String by lazy { css?.itemSelector?.ifBlank { listContainer } ?: "" }
    private val titleSelector: String by lazy { css?.titleSelector?.ifBlank { "a, h2, h3, .title" } ?: "" }
    private val linkSelector: String by lazy { css?.linkSelector?.ifBlank { "a[href]" } ?: "" }
    private val coverSelector: String by lazy { css?.coverSelector?.ifBlank { "img" } ?: "" }
    private val chaptersContainer: String by lazy { css?.chaptersContainerSelector?.ifBlank { ".chapter, .chapters, ul, .wp-manga-chapter" } ?: "" }
    private val chapterLinkSelector: String by lazy { css?.chapterLinkSelector?.ifBlank { "a[href]" } ?: "" }
    private val pageImageSelector: String by lazy { css?.pageImageSelector?.ifBlank { "img" } ?: "" }

    suspend fun getMangaList(page: Int = 1, order: String = "latest"): List<MangaItem> = withContext(Dispatchers.IO) {
        val url = buildListUrl(page, order)
        val doc = NetworkClient.fetchHtml(url)
        parseList(doc)
    }

    suspend fun searchManga(query: String, page: Int = 1): List<MangaItem> = withContext(Dispatchers.IO) {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = "$baseUrl/?s=$encoded&page=$page"
        val doc = NetworkClient.fetchHtml(url)
        parseList(doc)
    }

    suspend fun getMangaDetails(mangaUrl: String): MangaDetails = withContext(Dispatchers.IO) {
        val doc = NetworkClient.fetchHtml(mangaUrl)
        parseDetails(doc, mangaUrl)
    }

    suspend fun getChapterPages(chapterUrl: String): List<ReaderPage> = withContext(Dispatchers.IO) {
        val doc = NetworkClient.fetchHtml(chapterUrl, referer = baseUrl)
        val pages = mutableListOf<ReaderPage>()
        val images = doc.select(pageImageSelector)
        val seen = mutableSetOf<String>()
        for (img in images) {
            val src = img.attr("abs:data-src").ifBlank {
                img.attr("abs:data-lazy-src").ifBlank {
                    img.attr("abs:src")
                }
            }.trim()
            if (src.isNotBlank() && !src.startsWith("data:") && seen.add(src)) {
                pages.add(ReaderPage(index = pages.size + 1, imageUrl = src, referer = chapterUrl))
            }
        }
        pages
    }

    // ------------------------------------------------------------------
    // مساعدات التنقيب
    // ------------------------------------------------------------------

    private fun buildListUrl(page: Int, order: String): String {
        return if (page <= 1) {
            "$baseUrl/?m_orderby=$order"
        } else {
            "$baseUrl/page/$page/?m_orderby=$order"
        }
    }

    private fun parseList(doc: Document): List<MangaItem> {
        val items = mutableListOf<MangaItem>()
        val containers = if (listContainer.isNotBlank()) doc.select(listContainer) else doc.select(itemSelector)
        for (el in containers) {
            val itemEl = if (itemSelector.isNotBlank() && listContainer.isNotBlank()) el.selectFirst(itemSelector) ?: el else el
            val linkEl = itemEl.selectFirst(linkSelector) ?: itemEl.selectFirst("a[href]") ?: continue
            val url = linkEl.attr("abs:href").trim()
            val title = itemEl.selectFirst(titleSelector)?.text()?.trim()
                ?: linkEl.attr("title").ifBlank { linkEl.text() }.trim()
            if (url.isBlank() || title.isBlank() || url == baseUrl || url == "$baseUrl/") continue
            val img = itemEl.selectFirst(coverSelector) ?: linkEl.selectFirst(coverSelector) ?: null
            val coverUrl = img?.let {
                it.attr("abs:data-src").ifBlank {
                    it.attr("abs:data-lazy-src").ifBlank {
                        it.attr("abs:src")
                    }
                }.trim()
            }.orEmpty()
            items.add(
                MangaItem(
                    id = url,
                    title = title,
                    url = url,
                    coverUrl = coverUrl,
                    sourceId = source
                )
            )
        }
        return items
    }

    private fun parseDetails(doc: Document, mangaUrl: String): MangaDetails {
        val title = doc.selectFirst("h1, .post-title, .manga-title, .entry-title")?.text()?.trim()
            ?: doc.title().trim()
        val descEl = doc.selectFirst(".entry-content, .description, .summary, .manga-description, .excerpt")
        val description = descEl?.text()?.trim().ifBlank { "لا يوجد وصف متاح." }
        val coverEl = doc.selectFirst(".manga-poster img, .poster img, .cover img, .entry-content img, img") ?: null
        val coverUrl = coverEl?.let {
            it.attr("abs:src").ifBlank { it.attr("abs:data-src") }
        }.orEmpty()
        val authorEl = doc.selectFirst(".author, .manga-author, [itemprop=author]")
        val author = authorEl?.text()?.trim().ifBlank { null }
        val statusEl = doc.selectFirst(".status, .manga-status, [itemprop=datePublished]")
        val status = statusEl?.text()?.trim().ifBlank { null }
        val genres = doc.select(".genre, .manga-genre, .tags a").map { it.text().trim() }.filter { it.isNotBlank() }

        val chapters = mutableListOf<Chapter>()
        val chapterLinks = doc.select(chaptersContainer + " " + chapterLinkSelector)
        for ((idx, ch) in chapterLinks.withIndex()) {
            val href = ch.attr("abs:href").trim()
            val name = ch.text().trim()
            if (href.isNotBlank() && href != mangaUrl) {
                chapters.add(
                    Chapter(
                        id = href,
                        name = name.ifBlank { "فصل ${idx + 1}" },
                        url = href,
                        number = idx.toFloat()
                    )
                )
            }
        }

        return MangaDetails(
            id = mangaUrl,
            title = title,
            url = mangaUrl,
            coverUrl = coverUrl,
            description = description,
            author = author,
            status = status,
            genres = genres,
            chapters = chapters,
            sourceId = source
        )
    }
}
