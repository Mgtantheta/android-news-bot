package notifier

import jakarta.mail.*
import jakarta.mail.internet.InternetAddress
import jakarta.mail.internet.MimeMessage
import model.Article
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

class EmailNotifier(
    private val smtpHost: String = "smtp.gmail.com",
    private val smtpPort: Int = 587,
    private val from: String = System.getenv("MAIL_FROM") ?: "",
    private val password: String = System.getenv("MAIL_PASSWORD") ?: "",
    private val to: String = System.getenv("MAIL_TO") ?: ""
) {
    fun send(articlesBySource: Map<String, List<Article>>) {
        if (from.isEmpty() || password.isEmpty() || to.isEmpty()) {
            println("Email configuration missing. Skipping email notification.")
            println("Set MAIL_FROM, MAIL_PASSWORD, MAIL_TO environment variables.")
            return
        }

        val props = Properties().apply {
            put("mail.smtp.auth", "true")
            put("mail.smtp.starttls.enable", "true")
            put("mail.smtp.host", smtpHost)
            put("mail.smtp.port", smtpPort.toString())
        }

        val session = Session.getInstance(props, object : Authenticator() {
            override fun getPasswordAuthentication(): PasswordAuthentication {
                return PasswordAuthentication(from, password)
            }
        })

        try {
            val message = MimeMessage(session)
            message.setFrom(InternetAddress(from))
            message.setRecipient(Message.RecipientType.TO, InternetAddress(to))
            message.subject = generateSubject()
            message.setText(generateMarkdownContent(articlesBySource), "UTF-8")

            Transport.send(message)
            println("Email sent successfully to $to")
        } catch (e: Exception) {
            println("Failed to send email: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun generateSubject(): String {
        val now = LocalDate.now()
        val weekAgo = now.minusDays(7)
        val formatter = DateTimeFormatter.ofPattern("M/d")
        return "📱 今週のAndroidニュース (${weekAgo.format(formatter)} - ${now.format(formatter)})"
    }

    private fun generateMarkdownContent(articlesBySource: Map<String, List<Article>>): String {
        val sourceEmojis = mapOf(
            "Android Dagashi" to "📦",
            "Android Developers Blog" to "🤖",
            "Android Weekly" to "📰",
            "Kotlin Blog" to "🟣",
            "ProAndroidDev" to "💻"
        )

        val totalArticles = articlesBySource.values.sumOf { it.size }

        val sections = articlesBySource
            .filter { it.value.isNotEmpty() }
            .map { (source, articles) ->
                val emoji = sourceEmojis.entries
                    .find { source.startsWith(it.key) }
                    ?.value ?: "📌"

                val articlesList = articles.joinToString("\n") { article ->
                    val date = if (article.publishedAt != null) " (${article.publishedAt})" else ""
                    "- [${article.title}](${article.url})$date"
                }

                """
                |## $emoji $source
                |
                |$articlesList
                """.trimMargin()
            }
            .joinToString("\n\n")

        return """
            |# 📱 今週のAndroidニュース
            |
            |合計 $totalArticles 件の記事を収集しました
            |
            |$sections
            |
            |---
            |
            |💡 図解が欲しい記事はGemini/Claudeに「以下の記事を図解化して」と依頼してください
        """.trimMargin()
    }
}
