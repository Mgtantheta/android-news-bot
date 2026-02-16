import crawler.*
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import model.Article
import notifier.EmailNotifier

fun main() = runBlocking {
    println("🚀 Android News Bot starting...")
    println("=" .repeat(50))

    val crawlers: List<Crawler> = listOf(
        DagashiCrawler(),
        AndroidWeeklyCrawler(),
        RssCrawler.androidDevelopersBlog(),
        RssCrawler.kotlinBlog(),
        RssCrawler.proAndroidDev(),
        RssCrawler.gitHubChangelog()
    )

    println("📡 Fetching articles from ${crawlers.size} sources...")

    val results = crawlers.map { crawler ->
        async {
            println("  → Fetching from ${crawler.sourceName}...")
            val articles = crawler.fetchArticles()
            println("  ✓ ${crawler.sourceName}: ${articles.size} articles")
            crawler.sourceName to articles
        }
    }.awaitAll()

    val articlesBySource: Map<String, List<Article>> = results.toMap()

    println()
    println("=" .repeat(50))
    println("📊 Summary:")
    articlesBySource.forEach { (source, articles) ->
        println("  • $source: ${articles.size} articles")
    }

    val totalArticles = articlesBySource.values.sumOf { it.size }
    println("  Total: $totalArticles articles")
    println()

    if (totalArticles > 0) {
        println("📧 Sending email notification...")
        val notifier = EmailNotifier()
        notifier.send(articlesBySource)
    } else {
        println("⚠️ No articles found. Skipping email notification.")
    }

    println()
    println("✅ Android News Bot completed.")
}
