package crawler

import com.rometools.rome.io.SyndFeedInput
import com.rometools.rome.io.XmlReader
import model.Article
import java.net.URL
import java.time.LocalDate
import java.time.ZoneId

class RssCrawler(
    override val sourceName: String,
    private val feedUrl: String,
    private val maxArticles: Int = 10
) : Crawler {

    override suspend fun fetchArticles(): List<Article> {
        return try {
            val input = SyndFeedInput()
            val feed = input.build(XmlReader(URL(feedUrl)))

            feed.entries
                .take(maxArticles)
                .map { entry ->
                    val publishedDate = entry.publishedDate?.toInstant()
                        ?.atZone(ZoneId.systemDefault())
                        ?.toLocalDate()
                        ?: entry.updatedDate?.toInstant()
                            ?.atZone(ZoneId.systemDefault())
                            ?.toLocalDate()

                    val excerpt = entry.description?.value
                        ?.replace(Regex("<[^>]*>"), "")
                        ?.take(200)
                        ?.trim()
                        ?: ""

                    Article(
                        title = entry.title ?: "No Title",
                        url = entry.link ?: "",
                        source = sourceName,
                        publishedAt = publishedDate,
                        excerpt = excerpt
                    )
                }
                .filter { it.url.isNotEmpty() }
        } catch (e: Exception) {
            println("[$sourceName] RSS fetch failed: ${e.message}")
            emptyList()
        }
    }

    companion object {
        fun androidDevelopersBlog() = RssCrawler(
            sourceName = "Android Developers Blog",
            feedUrl = "https://android-developers.googleblog.com/feeds/posts/default"
        )

        fun kotlinBlog() = RssCrawler(
            sourceName = "Kotlin Blog",
            feedUrl = "https://blog.jetbrains.com/kotlin/feed/"
        )

        fun proAndroidDev() = RssCrawler(
            sourceName = "ProAndroidDev",
            feedUrl = "https://proandroiddev.com/feed"
        )

        fun gitHubChangelog() = RssCrawler(
            sourceName = "GitHub Changelog",
            feedUrl = "https://github.blog/changelog/feed/"
        )
    }
}
