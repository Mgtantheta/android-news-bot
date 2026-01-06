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

## 図解作成ルール

URLを渡されたら以下の形式でHTML図解を作成する。

**Medium記事の場合:**

- Mediumは直接WebFetchできない（403エラー）
- WebSearchで記事タイトル・著者名で検索して内容を把握
- 検索結果から得られた情報をもとに図解を作成

**要件:**

- 直感的に分かりやすい最強のHTML・CSS図解
- 長くなってもOK、品質優先
- 中学生でもわかるように

**含める内容:**

- 要点（3行以内）
- Before/After比較（該当すれば）
- 処理フロー or アーキテクチャ図
- 業務での活用シーン（Androidアプリ開発現場想定）
- 導入コスト（学習/移行）
- 推奨: 「🔥 すぐ試す」「👀 様子見」「📝 把握のみ」

**デザイン:**

- モダンUI（グラデーション、カード、シャドウ）
- ダークモード対応
- 絵文字アクセント
- フローは矢印で視覚化
- 単体完結HTML（インラインCSS）

**出力:**

1. `diagrams/` にHTMLファイルを作成
2. `diagrams/index.html` にリンクを追加（新しい記事は一番上に）
3. `open diagrams/index.html` を自動実行してブラウザで表示
