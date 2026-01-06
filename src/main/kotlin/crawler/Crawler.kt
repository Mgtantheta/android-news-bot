package crawler

import model.Article

interface Crawler {
    val sourceName: String
    suspend fun fetchArticles(): List<Article>
}
