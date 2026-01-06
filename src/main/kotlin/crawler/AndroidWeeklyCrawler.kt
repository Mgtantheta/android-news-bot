package crawler

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import model.Article
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

class AndroidWeeklyCrawler : Crawler {
    override val sourceName = "Android Weekly"
    private val baseUrl = "https://androidweekly.net"

    override suspend fun fetchArticles(): List<Article> {
        return try {
            HttpClient(CIO).use { client ->
                val html = client.get(baseUrl).bodyAsText()
                parseLatestIssue(html)
            }
        } catch (e: Exception) {
            println("[$sourceName] Fetch failed: ${e.message}")
            emptyList()
        }
    }

    private fun parseLatestIssue(html: String): List<Article> {
        val doc = Jsoup.parse(html)
        val articles = mutableListOf<Article>()

        val issueDate = parseIssueDate(doc)

        val sections = listOf(
            "Articles & Tutorials",
            "Sponsored",
            "Jobs",
            "Libraries & Code",
            "Videos & Podcasts",
            "Specials"
        )

        var currentSection = ""
        val contentArea = doc.body()

        contentArea.children().forEach { element ->
            when {
                element.tagName() == "h3" -> {
                    currentSection = element.text()
                }
                element.tagName() == "a" && currentSection in sections -> {
                    val title = element.text()
                    val url = element.attr("href")

                    if (url.isNotEmpty() && !url.startsWith("#") && title.isNotEmpty()) {
                        val nextSibling = findNextParagraph(element)
                        val excerpt = nextSibling?.text()?.take(200) ?: ""

                        articles.add(
                            Article(
                                title = title,
                                url = if (url.startsWith("http")) url else "$baseUrl$url",
                                source = "$sourceName - $currentSection",
                                publishedAt = issueDate,
                                excerpt = excerpt
                            )
                        )
                    }
                }
            }
        }

        if (articles.isEmpty()) {
            return parseAlternativeStructure(doc, issueDate)
        }

        return articles
    }

    private fun parseAlternativeStructure(doc: org.jsoup.nodes.Document, issueDate: LocalDate?): List<Article> {
        val articles = mutableListOf<Article>()

        doc.select("a").forEach { link ->
            val href = link.attr("href")
            val text = link.text()

            if (href.startsWith("http") &&
                !href.contains("androidweekly.net") &&
                !href.contains("twitter.com") &&
                !href.contains("github.com/nicobransby") &&
                text.length > 10
            ) {
                val parent = link.parent()
                val excerpt = parent?.nextElementSibling()
                    ?.takeIf { it.tagName() == "p" }
                    ?.text()
                    ?.take(200)
                    ?: ""

                articles.add(
                    Article(
                        title = text,
                        url = href,
                        source = sourceName,
                        publishedAt = issueDate,
                        excerpt = excerpt
                    )
                )
            }
        }

        return articles.distinctBy { it.url }.take(20)
    }

    private fun findNextParagraph(element: Element): Element? {
        var sibling = element.nextElementSibling()
        while (sibling != null) {
            if (sibling.tagName() == "p") return sibling
            if (sibling.tagName() in listOf("h3", "a")) return null
            sibling = sibling.nextElementSibling()
        }
        return null
    }

    private fun parseIssueDate(doc: org.jsoup.nodes.Document): LocalDate? {
        val dateText = doc.body().text()
        val datePattern = Regex("""(\w+ \d{1,2}(?:st|nd|rd|th)?, \d{4})""")
        val match = datePattern.find(dateText) ?: return null

        return try {
            val cleanDate = match.value
                .replace(Regex("""(\d{1,2})(st|nd|rd|th)"""), "$1")
            val formatter = DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.ENGLISH)
            LocalDate.parse(cleanDate, formatter)
        } catch (e: Exception) {
            null
        }
    }
}
