# Android News Bot

Android業界のニュースを週次で収集し、メールで通知するボット。

## 概要

```
GitHub Actions (週次) → 記事収集 → Markdownメール送信 → URLをClaude Codeに投げて図解
```

## 対象サイト

| サイト | 方式 |
|--------|------|
| [Android Dagashi](https://androiddagashi.github.io/) | HTML |
| [Android Developers Blog](https://android-developers.googleblog.com/) | RSS |
| [Android Weekly](https://androidweekly.net/) | HTML |
| [Kotlin Blog](https://blog.jetbrains.com/kotlin/) | RSS |
| [ProAndroidDev](https://proandroiddev.com/) | RSS |

## セットアップ

### 1. リポジトリをフォーク/クローン

### 2. GitHub Secretsを設定

Settings → Secrets and variables → Actions で以下を追加：

| Name | Value |
|------|-------|
| `MAIL_TO` | 受信用メールアドレス |
| `MAIL_FROM` | 送信用Gmailアドレス |
| `MAIL_PASSWORD` | Gmailアプリパスワード（16文字） |

### 3. Gmailアプリパスワードの取得

1. https://myaccount.google.com/apppasswords にアクセス
2. 2段階認証が有効なことを確認
3. アプリ名に `android-news-bot` と入力
4. 生成された16文字をコピー（スペースなしで入力）

### 4. 動作確認

Actions → Weekly Android News → Run workflow

## 使い方

### 週次メール受信

毎週月曜 09:00 (JST) に自動でMarkdown形式のメールが届きます。

```markdown
# 📱 今週のAndroidニュース

合計 XX 件の記事を収集しました

## 📦 Android Dagashi

- [記事タイトル1](https://example.com/article1) (2025-01-06)
- [記事タイトル2](https://example.com/article2)

## 🤖 Android Developers Blog

- [記事タイトル1](https://example.com/article3)
```

### 図解の作成

気になる記事のURLをClaude Codeに投げるだけ：

```
https://example.com/article-url
```

自動で図解HTMLが作成され、ブラウザで開きます。

### Slackへの共有

1. HTMLをブラウザで開いてスクリーンショット
2. または、生成されたHTMLファイルをSlackにアップロード

## ローカル実行

```bash
# 環境変数を設定
export MAIL_TO="your@email.com"
export MAIL_FROM="sender@gmail.com"
export MAIL_PASSWORD="xxxxxxxxxxxx"

# 実行
gradle run
```

## 技術スタック

- **言語**: Kotlin
- **HTTP**: Ktor Client
- **HTML解析**: Jsoup
- **RSS解析**: Rome
- **メール**: Jakarta Mail
- **CI/CD**: GitHub Actions

## ディレクトリ構成

```
android-news-bot/
├── .github/workflows/
│   └── weekly-news.yml      # 週次実行ワークフロー
├── src/main/kotlin/
│   ├── Main.kt              # エントリーポイント
│   ├── crawler/
│   │   ├── Crawler.kt       # インターフェース
│   │   ├── RssCrawler.kt    # RSS解析
│   │   ├── DagashiCrawler.kt
│   │   └── AndroidWeeklyCrawler.kt
│   ├── notifier/
│   │   └── EmailNotifier.kt # メール送信
│   └── model/
│       └── Article.kt       # データモデル
├── diagrams/                 # 図解HTMLファイル
│   ├── index.html
│   └── *.html
└── build.gradle.kts
```

## License

MIT
