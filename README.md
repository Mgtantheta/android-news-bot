# Android News Bot

Android業界のニュースを週次で収集し、メールで通知するボット。

## 概要

```
GitHub Actions (週次) → 記事収集 → HTMLメール送信 → 興味ある記事をClaude Codeで図解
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

毎週月曜 09:00 (JST) に自動でメールが届きます。

```
📱 今週のAndroidニュース
合計 XX 件の記事を収集しました

📦 Android Dagashi
  - 記事タイトル1
  - 記事タイトル2

🤖 Android Developers Blog
  - 記事タイトル1
  ...
```

### 図解の作成（手動）

気になる記事があれば、Claude Code に以下のプロンプトを投げます：

```
以下の記事を図解化して。

URL: https://example.com/article-url

## 要件
直感的に分かりやすいHTML・CSS図解を作成して。

含める内容:
1. 要点（3行以内）
2. Before/After比較（該当すれば）
3. 処理フロー or アーキテクチャ図
4. 業務での活用シーン（Androidアプリ開発現場想定）
5. 導入コスト（学習/移行）
6. 推奨: 「🔥 すぐ試す」「👀 様子見」「📝 把握のみ」

デザイン:
- モダンUI（グラデーション、カード、シャドウ）
- ダークモード対応
- 絵文字アクセント
- フローは矢印で視覚化
- 単体完結HTML（インラインCSS）

出力: diagrams/ ディレクトリにHTMLファイル
```

### 図解の確認

```bash
open diagrams/index.html
```

### Slackへの共有

1. 生成されたHTMLファイルをSlackにスニペットとしてアップロード
2. または、HTMLをブラウザで開いてスクリーンショット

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
