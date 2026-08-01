# 🎯 今日のミッションガチャ

やることをあらかじめ登録しておき、ボタン一つでランダムに「今日やること」を決められる
Spring Boot 製の Web アプリです。スマホ画面での利用を想定した UI になっています。

## 使用技術

- Java 17
- Spring Boot 3.3.4（Web / Thymeleaf / Data JPA）
- H2 Database（ファイル保存型。再起動してもデータは残ります）
- Maven

## 実装済み機能

- タスク（タスク名・カテゴリ・説明）の登録
- 登録済みタスクの一覧表示
- ガチャボタンでランダムに1件表示（カテゴリで絞り込んで引くことも可能）
- タスク名での検索 / カテゴリでの絞り込み
- タスクの編集・削除

## VS Code での動かし方

### 1. 必要な拡張機能をインストール

VS Code の拡張機能タブで以下を検索してインストールしてください。

- **Extension Pack for Java**（Microsoft）
- **Spring Boot Extension Pack**（VMware / Broadcom）

### 2. プロジェクトを開く

このフォルダ（`mission-gacha`）を VS Code で「フォルダを開く」から開いてください。
Java 拡張機能が自動的に Maven プロジェクトとして認識し、依存関係をダウンロードします
（初回はネットワーク接続が必要です）。

### 3. 実行する

以下のいずれかの方法で起動できます。

- `MissionGachaApplication.java` を開いて、`main` メソッド上に表示される
  **▷ Run** ボタンをクリック
- ターミナルで以下を実行

```bash
mvn spring-boot:run
```

（Maven Wrapper を追加している場合は `./mvnw spring-boot:run` でも可）

### 4. ブラウザで確認

起動後、ブラウザで下記にアクセスしてください。

```
http://localhost:8080
```

スマホから確認したい場合は、PC とスマホを同じ Wi-Fi に接続した上で
`http://<PCのIPアドレス>:8080` にアクセスしてください。

## 画面構成

**ホーム画面（`/`）はガチャ画面**です。登録・検索・一覧（編集/削除）はそれぞれ別画面に分け、
上部のタブ（ガチャ／一覧／登録／検索）で切り替えます。

- `/` … 🎰 ホーム = ガチャ画面（カテゴリ絞り込み（任意）＋ガチャボタン＋結果表示）
- `/list` … 📋 一覧画面（登録済みタスクの表示、各タスクに編集・削除ボタン）
- `/tasks/new` … ✏️ 登録画面（タスク名・カテゴリ・説明を入力して登録）
- `/search` … 🔍 検索画面（タスク名・カテゴリで絞り込み、結果を一覧表示）
- `/tasks/{id}/edit` … 編集画面（一覧の「編集」ボタンから遷移）

## デザインについて

- 絵文字は使わず、線画のシンプルなSVGアイコンで統一
- 紫グラデーションのような「いかにもAI生成」な配色を避け、和紙のようなクリーム地にテラコッタ（主）と深緑（カテゴリ・副）を差し色にしたフラットな配色
- 見出しは明朝体（Shippori Mincho）、本文はゴシック体（Noto Sans JP）の2書体構成
- カードは装飾を抑えたベタ塗り＋細い枠線で構成し、ガチャ結果カードだけ左端にアクセントラインを添えて視認性を出しています
- ガチャボタンを押すとチケット風アイコンが軽く揺れてから結果が表示される、控えめな演出

## データの保存場所（ローカル実行時）

H2 のデータファイルはプロジェクト直下の `data/` フォルダに作成されます
（`.gitignore` で除外済みです）。中身を直接見たい場合は起動中に
`http://localhost:8080/h2-console` から確認できます
（JDBC URL: `jdbc:h2:file:./data/missiongacha`）。

## Render + Neon へのデプロイ

このプロジェクトには Docker マルチステージビルド用の `Dockerfile` が含まれています。
Render は Java をネイティブ対応していないため、**Language は「Docker」を選択**してください。

### 事前準備（Neon）

1. [Neon](https://neon.tech) で新しいプロジェクト（PostgreSQL）を作成
2. ダッシュボードの Connection Details から接続文字列を取得
   （例: `postgresql://user:password@ep-xxxx.neon.tech/dbname?sslmode=require`）

### Render 側の設定

| 項目 | 設定内容 |
|---|---|
| **Language** | `Docker` |
| **Root Directory** | 空欄（リポジトリ直下に `Dockerfile` がある構成のため） |
| **Environment Variables** | 下記を設定 |
| **Advanced → Health Check Path** | `/`（任意だが推奨） |

**Environment Variables に設定する項目：**

| Key | Value |
|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://<Neonのホスト>/<dbname>?sslmode=require`（先頭は `jdbc:` を忘れずに） |
| `SPRING_DATASOURCE_USERNAME` | Neonのユーザー名 |
| `SPRING_DATASOURCE_PASSWORD` | Neonのパスワード |
| `SPRING_JPA_HIBERNATE_DDL_AUTO` | `update`（初回起動時にテーブルを自動作成） |
| `SPRING_H2_CONSOLE_ENABLED` | `false`（本番では H2 コンソールを無効化） |

`PORT` は Render が自動的に注入するため、こちらで設定する必要はありません
（`application.properties` 側で `${PORT:8080}` を参照する形にしてあります）。

環境変数を何も設定しない場合はローカルの H2 データベースにフォールバックする
ようになっているので、ローカル開発とデプロイ用の設定ファイルを分ける必要はありません。

## 今後の拡張候補（未実装）

- タスクの達成チェック・達成履歴
- ユーザー登録 / ログイン / ログアウト / アカウント削除
- Google アカウント連携（OAuth2）

これらはログイン機能や外部 API 連携が絡み、今回の最小構成には含めていません。
必要であれば Spring Security + OAuth2 Client の導入から着手する形になります。
