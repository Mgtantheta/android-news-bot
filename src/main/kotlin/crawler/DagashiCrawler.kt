package crawler

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import model.Article
import org.jsoup.Jsoup
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class DagashiCrawler : Crawler {
    override val sourceName = "Android Dagashi"
    private val baseUrl = "https://androiddagashi.github.io"

    override suspend fun fetchArticles(): List<Article> {
        return try {
            HttpClient(CIO).use { client ->
                val latestIssueUrl = fetchLatestIssueUrl(client) ?: return emptyList()
                fetchArticlesFromIssue(client, latestIssueUrl)
            }
        } catch (e: Exception) {
            println("[$sourceName] Fetch failed: ${e.message}")
            emptyList()
        }
    }

    private suspend fun fetchLatestIssueUrl(client: HttpClient): String? {
        val html = client.get(baseUrl).bodyAsText()
        val doc = Jsoup.parse(html)

        val issueLink = doc.select("ul li a[href^='/issue/']").firstOrNull()
        return issueLink?.attr("href")?.let { "$baseUrl$it" }
    }

    private suspend fun fetchArticlesFromIssue(client: HttpClient, issueUrl: String): List<Article> {
        val html = client.get(issueUrl).bodyAsText()
        val doc = Jsoup.parse(html)

        val datePattern = Regex("""\d{4}-\d{2}-\d{2}""")
        val issueDate = datePattern.find(issueUrl)?.value?.let {
            LocalDate.parse(it, DateTimeFormatter.ISO_LOCAL_DATE)
        }

        return doc.select("ul > li").mapNotNull { li ->
            val title = li.select("h3").firstOrNull()?.text() ?: return@mapNotNull null

            val externalLink = li.select("a[href^='https://']")
                .firstOrNull { !it.attr("href").contains("github.com/AndroidDagashi") }

            val url = externalLink?.attr("href") ?: return@mapNotNull null

            val labels = li.select("a[href*='label=']").map { it.text() }
            val excerpt = if (labels.isNotEmpty()) "Tags: ${labels.joinToString(", ")}" else ""

            Article(
                title = title,
                url = url,
                source = sourceName,
                publishedAt = issueDate,
                excerpt = excerpt
            )
        }
    }
}
