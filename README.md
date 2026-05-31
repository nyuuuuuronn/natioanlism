# 瞬間英作文 — Plant Engineer's Drill

日本人プラントエンジニア（配管設計が専門）向けの、ビジネス英語・瞬間英作文学習アプリ（Android ネイティブ / Kotlin + Jetpack Compose）。

日本語の文を見て即座に英訳し、AI（Anthropic Claude Haiku 4.5）が意味・文法・自然さを採点します。模範解答は端末標準の TextToSpeech で読み上げます。全16分野・**330問**収録。

---

## 主な機能

- ⚡ ランダム出題（10 / 20 / 50 / 全330問）
- 🗂️ 分野別練習（16カテゴリ）
- 🤖 AI採点（0〜100点 + ○/△/✗ + 修正ポイント + 別解）
- 🔊 模範解答の音声読み上げ（0.85x / 1.0x）
- 📈 学習履歴（最大50件）と再テスト（全問 / 不正解のみ）

---

## Android Studio への取り込み方法

### 方法A: GitHub から直接クローン（推奨）

1. **Android Studio** を起動（なければ https://developer.android.com/studio からインストール）
2. 最初の画面で **「Get from VCS」**（または `File > New > Project from Version Control`）を選ぶ
3. URL に次を入力してクローン:
   ```
   https://github.com/nyuuuuuronn/natioanlism.git
   ```
   ブランチは `claude/new-laptop-connection-aX2Gu`
4. プロジェクトが開いたら、Gradle の同期（Sync）が自動で走ります（初回はライブラリのダウンロードで数分）
5. **APIキーを設定**（下記「APIキーの設定」）
6. 端末／エミュレータを選んで ▶ Run

### 方法B: ZIP をダウンロードして開く

1. GitHub の該当ブランチで **Code > Download ZIP**
2. 解凍して、Android Studio で **`File > Open`** → 解凍したフォルダを選択
3. あとは方法Aの手順4以降と同じ

---

## APIキーの設定（必須）

AI採点には Anthropic の API キーが必要です。**キーはリポジトリに絶対にコミットしないでください**（`local.properties` は `.gitignore` 済み）。

1. プロジェクト直下の `local.properties.example` を `local.properties` にコピー
2. 次の行を自分のキーに書き換える:
   ```properties
   ANTHROPIC_API_KEY=sk-ant-xxxxxxxxxxxxxxxxxxxx
   ```
3. Gradle を Sync して再ビルド

> 注: `local.properties` は Android Studio が SDK パス（`sdk.dir`）を自動で書き込むファイルでもあります。そこに `ANTHROPIC_API_KEY` の行を足すだけでOKです。
> キーは `BuildConfig.ANTHROPIC_API_KEY` 経由で参照されます（`app/build.gradle.kts`）。

---

## 音声読み上げについて

端末標準の **TextToSpeech**（英語）を使います。英語の音声データが入っていない場合は、
**設定 → システム → 言語と入力 → テキスト読み上げ（出力）** から英語エンジン／音声データをインストールしてください。

---

## 技術スタック

| 項目 | 採用 |
|---|---|
| 言語 | Kotlin |
| UI | Jetpack Compose (Material 3) |
| 最小SDK | API 26 (Android 8.0) |
| AI採点 | Anthropic Claude API (`claude-haiku-4-5-20251001`) |
| 通信 | OkHttp + kotlinx.serialization |
| 永続化 | DataStore Preferences（履歴） |
| 音声 | Android TextToSpeech |
| 非同期 | Kotlin Coroutines / Flow |

最低要件: **Android Studio（最新版）** と **JDK 17**（Android Studio に同梱）。

---

## プロジェクト構成

```
app/src/main/
├── assets/problems.json          330問のデータ
├── java/com/example/eibunsaku/
│   ├── MainActivity.kt
│   ├── data/                     Problem / SessionRecord / リポジトリ
│   ├── api/                      GradingService（Claude API）/ GradingResult
│   ├── tts/SpeechManager.kt      音声読み上げ
│   ├── navigation/AppNavigation.kt
│   └── ui/                       home / quiz / summary / history / theme
└── res/                          テーマ・アイコン
```

設計の詳細は Google Drive の `eibunsaku_android_spec.md` を参照。
問題データは React 版 `eibunsaku_330_v8.jsx` の `PROBLEMS` 配列から移植しています。
