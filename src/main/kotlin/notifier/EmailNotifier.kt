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
            message.setContent(generateHtmlContent(articlesBySource), "text/html; charset=UTF-8")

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

    private fun generateHtmlContent(articlesBySource: Map<String, List<Article>>): String {
        val sourceEmojis = mapOf(
            "Android Dagashi" to "📦",
            "Android Developers Blog" to "🤖",
            "Android Weekly" to "📰",
            "Kotlin Blog" to "🟣",
            "ProAndroidDev" to "💻",
            "GitHub Changelog" to "🐙"
        )

        val sectionsHtml = articlesBySource
            .filter { it.value.isNotEmpty() }
            .map { (source, articles) ->
                val emoji = sourceEmojis.entries
                    .find { source.startsWith(it.key) }
                    ?.value ?: "📌"

                val articlesHtml = articles.joinToString("\n") { article ->
                    """
                    <li style="margin-bottom: 12px;">
                        <a href="${escapeHtml(article.url)}" style="color: #1a73e8; text-decoration: none; font-weight: 500;">
                            ${escapeHtml(article.title)}
                        </a>
                        ${if (article.publishedAt != null) {
                            """<span style="color: #666; font-size: 12px; margin-left: 8px;">${article.publishedAt}</span>"""
                        } else ""}
                        ${if (article.excerpt.isNotEmpty()) {
                            """<br><small style="color: #555;">${escapeHtml(article.excerpt)}</small>"""
                        } else ""}
                    </li>
                    """.trimIndent()
                }

                """
                <h2 style="color: #333; border-bottom: 2px solid #e0e0e0; padding-bottom: 8px; margin-top: 24px;">
                    $emoji ${escapeHtml(source)}
                </h2>
                <ul style="list-style-type: none; padding-left: 0;">
                    $articlesHtml
                </ul>
                """.trimIndent()
            }
            .joinToString("\n")

        val totalArticles = articlesBySource.values.sumOf { it.size }

        return """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
        </head>
        <body style="font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; max-width: 700px; margin: 0 auto; padding: 20px; background-color: #f5f5f5;">
            <div style="background-color: #ffffff; padding: 24px; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1);">
                <h1 style="color: #1a73e8; margin-bottom: 8px;">📱 今週のAndroidニュース</h1>
                <p style="color: #666; margin-bottom: 24px;">合計 $totalArticles 件の記事を収集しました</p>

                $sectionsHtml

                <hr style="border: none; border-top: 1px solid #e0e0e0; margin: 24px 0;">
                <p style="color: #888; font-size: 14px;">
                    💡 図解が欲しい記事のURLをClaude Codeに投げてください
                </p>
            </div>
        </body>
        </html>
        """.trimIndent()
    }

    private fun escapeHtml(text: String): String {
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#x27;")
    }
}
