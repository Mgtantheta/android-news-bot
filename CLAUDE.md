# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Language

必ず日本語で回答すること。

## Project Overview

Android News Bot - A Kotlin-based bot that collects Android-related news articles weekly from multiple sources and sends them via email. Runs automatically via GitHub Actions.

## Common Commands

```bash
# Run the bot locally (requires environment variables)
export MAIL_TO="your@email.com"
export MAIL_FROM="sender@gmail.com"
export MAIL_PASSWORD="xxxxxxxxxxxx"
gradle run

# Build the project
gradle build
```

## Architecture

The bot follows a simple pipeline: **Crawlers** collect articles → **EmailNotifier** sends digest.

### Core Components

- **`Crawler` interface** (`crawler/Crawler.kt`): All crawlers implement `fetchArticles()` returning `List<Article>`
- **`RssCrawler`**: Generic RSS parser with factory methods for specific feeds (Android Developers Blog, Kotlin Blog, ProAndroidDev)
- **`DagashiCrawler` / `AndroidWeeklyCrawler`**: HTML scrapers using Jsoup for sites without RSS
- **`EmailNotifier`**: Sends HTML-formatted digest via Gmail SMTP using Jakarta Mail
- **`Article`** (`model/Article.kt`): Data class with title, url, source, publishedAt, excerpt

### Data Flow

`Main.kt` runs all crawlers in parallel using coroutines, aggregates results by source, and passes the map to `EmailNotifier`.

## Adding New Sources

1. Create a new crawler implementing `Crawler` interface
2. Add it to the `crawlers` list in `Main.kt`

For RSS feeds, use: `RssCrawler("Source Name", "https://feed-url")`

For HTML scraping, create a new class extending the pattern in `DagashiCrawler` or `AndroidWeeklyCrawler`.

## CI/CD

GitHub Actions workflow (`.github/workflows/weekly-news.yml`) runs every Monday 09:00 JST. Requires secrets: `MAIL_TO`, `MAIL_FROM`, `MAIL_PASSWORD`.

## Diagrams

The `diagrams/` directory contains HTML visualizations of articles, created manually using Claude Code. See README.md for the prompt template.
