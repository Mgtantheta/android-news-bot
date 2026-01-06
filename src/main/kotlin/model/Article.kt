package model

import java.time.LocalDate

data class Article(
    val title: String,
    val url: String,
    val source: String,
    val publishedAt: LocalDate?,
    val excerpt: String
)
