# MyChevrolet

**2024 年式 Chevrolet Monza デュアルスクリーン車載機で実車検証・キャリブレーション済みの CarPlay 風 Android Automotive カスタムランチャーと、安全・可逆な ADB 診断／チューニングツールセット。**

[English](README.md) · [简体中文](README.zh-CN.md) · **日本語** · [한국어](README.ko.md)

[![Version](https://img.shields.io/badge/version-v1.0.2-blue.svg)](https://github.com/xinpengfei520/MyChevrolet/releases/tag/v1.0.2)
[![Platform](https://img.shields.io/badge/Platform-Android%20Automotive%2010%2B-3DDC84.svg)](https://github.com/xinpengfei520/MyChevrolet)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF.svg)](https://github.com/xinpengfei520/MyChevrolet)
[![Gradle](https://img.shields.io/badge/Gradle-9.6.0-02303A.svg)](https://github.com/xinpengfei520/MyChevrolet)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Download](https://img.shields.io/badge/Download-v1.0.2-success.svg)](https://github.com/xinpengfei520/MyChevrolet/releases/latest)

[![GitHub stars](https://img.shields.io/github/stars/xinpengfei520/MyChevrolet.svg?style=social)](https://github.com/xinpengfei520/MyChevrolet/stargazers)
[![GitHub forks](https://img.shields.io/github/forks/xinpengfei520/MyChevrolet.svg?style=social)](https://github.com/xinpengfei520/MyChevrolet/network/members)
[![GitHub issues](https://img.shields.io/github/issues/xinpengfei520/MyChevrolet.svg)](https://github.com/xinpengfei520/MyChevrolet/issues)
[![PRs welcome](https://img.shields.io/badge/PRs-welcome-brightgreen.svg)](https://github.com/xinpengfei520/MyChevrolet/pulls)

<p align="center">
  <img src="docs/images/architecture.webp" alt="MyChevrolet アーキテクチャ図" width="100%" />
</p>

<p align="center">
  <sub>MyChevrolet のレイヤー構成：CarPlay 風コックピット UI、デュアルチャネル音楽コントロール、78dp フローティング戻るボタン、3 GB RAM 向け LRU アイコンキャッシュ、実機 VHAL プローブ、可逆な Monza 用 ADB ツール群。</sub>
</p>

<p align="center">
  <a href="https://github.com/xinpengfei520/MyChevrolet/releases/latest">
    <img src="https://img.shields.io/badge/Download_v1.0.2-success?style=for-the-badge" alt="MyChevrolet v1.0.2 をダウンロード" />
  </a>
</p>

---

## 目次

- [このプロジェクトについて](#このプロジェクトについて)
- [機能](#機能)
- [スクリーンショット](#スクリーンショット)
- [アーキテクチャ](#アーキテクチャ)
- [動作環境](#動作環境)
- [インストール](#インストール)
- [クイックスタート](#クイックスタート)
- [使い方](#使い方)
- [プロジェクト構成](#プロジェクト構成)
- [互換性と既知の制限](#互換性と既知の制限)
- [FAQ](#faq)
- [ロードマップ](#ロードマップ)
- [コントリビューション](#コントリビューション)
- [作者](#作者)
- [ライセンス](#ライセンス)
- [謝辞](#謝辞)
- [Star History](#star-history)

## このプロジェクトについて

2024 年式 Chevrolet Monza は、64 ビット Android 10 Automotive 車載機（`eemc21ap1_64_car`、MediaTek 8 コア、3.0 GB RAM、実測 `1920 × 720 @ 160 dpi`）で動作する 10.25 インチ×2 のデュアルワイドスクリーンを備えています。純正システムだけで待機時に約 2.2 GB のメモリを消費し、センターディスプレイ左端に厳密な `164 px` の 5 アイコン純正ドックが常駐（アプリ有効領域 `1756 × 660 dp`）するほか、サードパーティ製画面では戻るキーが存在せず操作しづらい課題があります。

**MyChevrolet** は 2024 年式 Monza 実車での検証データに基づいて設計・最適化されています。ゼロビットマップ背景の CarPlay 風 2 ペインコックピット、デュアルチャネル音楽再生コントロール、カスタマイズ可能なナビ／CarPlay 大型タイル、ドラッグ可能なグローバル戻るボタン、内蔵診断プローブ、そして `/system` パーティションを変更しない 100% 可逆な ADB ツールを提供します。

## 機能

- ✅ **実車キャリブレーション済み CarPlay 風 2 ペインコックピット** — 左ペインに 1 行日付＆大型時計、デュアルチャネル **音楽再生コントロールカード**（`MediaSessionManager` による曲名・アーティスト・ジャケット取得＋無権限 `AudioManager` メディアキーフォールバック）、**ナビ＆Apple CarPlay 大型タイル**（長押しで任意アプリを割当可能）、操作しやすい大型 `10–255` 輝度スライダーを配置。右ペインは下部中央カプセルインジケーター付きの **`4×2` 大型アイコンページンググリッド**（`160 dpi` 専用 `values-h600dp` 最適化）。
- ✅ **ドラッグ可能なグローバル戻るボタン** — 画面端に自動スナップし座標を記憶する `78dp` ゴールドリングのフローティング戻るボタン（`FloatingBackAccessibilityService` / `TYPE_ACCESSIBILITY_OVERLAY`）。純正 `AppWatcherService` を上書きせず共存し、どのアプリからでもワンタップで `GLOBAL_ACTION_BACK` を実行できます。
- ✅ **3.0 GB RAM 向け徹底軽量化** — 大容量ビットマップ背景を廃止（純 XML グラデーションとガラス調カード）、`144×144 px` / `4 MB` 上限の LRU アイコンキャッシュ（`AppIconCache`）と `onTrimMemory` / `onLowMemory` 自動解放、ジャケット縮小（`<= 160 px`）を実装。
- ✅ **純正左常駐ドックの精密回避** — 実車の `164 px` 左ドックおよび `60 px` 上部ステータスバーに合わせて `WindowInsets` を処理し、`0–160 dp` の追加安全余白スライダーも提供。
- ✅ **内蔵実機診断プローブ＆アプリ内 4 言語切替** — `DiagnosticsActivity` から `English`・`简体中文`・`日本語`・`한국어` を即時切替でき、ディスプレイ・`WindowInsets`・RAM/PSS・VHAL／リバース信号・純正パッケージをスキャンして `monza_probe_report.txt` をワンタップ出力。
- ✅ **可逆な ADB 診断・プリインストール整理スクリプト** — 読み取り専用診断（[monza_adb_probe.sh](scripts/monza_adb_probe.sh)）と、純正 `HOME` 自動バックアップ／復元、ユーザー補助・通知リスナー安全追記、コア保護リスト、実車検証済み 4 アプリの一括凍結／復元（`freeze-bloat` / `unfreeze-bloat`、約 58 MB 節約）を備えた [monza_adb_tune.sh](scripts/monza_adb_tune.sh) を同梱。

## スクリーンショット

**2024 年式 Chevrolet Monza 実車（`1920 × 720 @ 160 dpi`）** および同仕様 `1920 × 720 @ 160 dpi`（`3 GB RAM`）AAOS エミュレーターでの動作キャプチャ：

| CarPlay 風 2 ペインコックピット＆戻るボタン（日本語） | 2024 年式 Monza 実車ライブ画面（`160 dpi` ＋ 純正左ドック） |
| :---: | :---: |
| ![日本語コックピット画面](docs/images/screenshot_dashboard_ja.webp) | ![2024 Monza 実車画面](docs/images/screenshot_real_monza.webp) |
| **内蔵 VHAL プローブ・デュアル画面設定** | **AAOS アプリドロワーの専用アイコン** |
| ![実機診断と設定画面](docs/images/screenshot_diagnostics.webp) | ![カスタムアプリアイコン](docs/images/screenshot_app_drawer.webp) |

<details>
<summary><b>その他の対応言語プレビュー（English · 简体中文 · 한국어）</b></summary>

| English | 简体中文 | 한국어 |
| :---: | :---: | :---: |
| ![English UI](docs/images/screenshot_dashboard.webp) | ![中国語 UI](docs/images/screenshot_dashboard_zh.webp) | ![韓国語 UI](docs/images/screenshot_dashboard_ko.webp) |

</details>

## アーキテクチャ

```mermaid
graph TB
    UI[コックピット UI 層<br/>MainActivity · AppPageAdapter · DiagnosticsActivity]
    MEDIA[メディア制御・グローバルサービス層<br/>MediaCockpitController · CockpitMediaListenerService · FloatingBackAccessibilityService]
    STATE[状態・キャッシュ・設定層<br/>AppListViewModel · AppPaginationHelper · CockpitShortcutResolver · AppIconCache · LauncherPrefs]
    DIAG[車両プローブ・ユーティリティ層<br/>CarVehicleController · MonzaDiagnosticsCollector · BrightnessHelper · LocaleHelper]
    SYS[2024 Monza AAOS・ADB ツール<br/>eemc21ap1_64_car API 29 · CarService/VHAL · monza_adb_probe.sh · monza_adb_tune.sh]

    UI -->|StateFlow / Intent| STATE
    UI -->|メディア制御・戻るボタン| MEDIA
    UI -->|プローブ・輝度調整| DIAG
    STATE -->|PackageManager / SharedPrefs| SYS
    MEDIA -->|MediaSession / Accessibility| SYS
    DIAG -->|android.car / System Services| SYS
```

- **コックピット UI 層**（`ui/`、`base/`）：`BaseBindingActivity<VB>` を継承し、`initView() → initObserver() → initData()` の順序を厳守。`values-h600dp/dimens.xml` で実車 `160 dpi` 画面へ最適化し、`WindowInsets` を保持します。
- **メディア制御・グローバルサービス層**（`media/`、`service/`）：`MediaSessionManager`＋`AudioManager` フォールバックのデュアルチャネル音楽制御と、端吸着型 `FloatingBackAccessibilityService`。
- **状態・キャッシュ・設定層**（`vm/`、`data/`、`utils/`）：`Dispatchers.IO` 上で `Mutex.withLock` によりアプリをスキャンして `4 MB` LRU キャッシュへ縮小格納し、ナビ／CarPlay／音楽アプリの自動解決と言語・レイアウト設定を永続化します。
- **関連ドキュメント**：[docs/MONZA_2024_HARDWARE_PROFILE.md](docs/MONZA_2024_HARDWARE_PROFILE.md)、[docs/MONZA_2024_ADAPTATION_GUIDE.md](docs/MONZA_2024_ADAPTATION_GUIDE.md)、[docs/MONZA_2024_REAL_CAR_DEBUG_NOTES.md](docs/MONZA_2024_REAL_CAR_DEBUG_NOTES.md)、[docs/MONZA_2024_APPS_AND_TOOLS.md](docs/MONZA_2024_APPS_AND_TOOLS.md)、[AGENTS.md](AGENTS.md) を参照してください。

## 動作環境

| 項目 | 要件 |
| --- | --- |
| 対象車載ハードウェア | 2024 年式 Chevrolet Monza（`eemc21ap1_64_car`、Android 10 / API 29、ARM64、3.0 GB RAM、`1920 × 720 @ 160 dpi`） |
| Android SDK 互換性 | `minSdk = 28`、`compileSdk = 34`、`targetSdk = 33`、`useLibrary("android.car")` |
| ビルドツールチェーン | JDK 17、Gradle Wrapper `9.6.0`、Android Gradle Plugin `9.5.3`、Kotlin `2.2.10` |
| ホスト側デバッグツール | WiFi ADB でのインストール・権限付与・診断用 `adb`（`Android platform-tools`） |

## インストール

### 方法 1: ビルド済み版をインストール

[GitHub Releases (`v1.0.2`)](https://github.com/xinpengfei520/MyChevrolet/releases/tag/v1.0.2) から最新リリース APK（`versionCode = 3`）をダウンロードするか、直接リンク [`automotive-release.apk`](https://github.com/xinpengfei520/MyChevrolet/releases/latest/download/automotive-release.apk) から取得します。

WiFi ADB でインストールします：

```bash
adb install -r automotive-release.apk
```

### 方法 2: ソースからビルド

**JDK 17** と **Android SDK（Platform 34）**（`JAVA_HOME`、`ANDROID_HOME` または `local.properties`）を用意してください：

```bash
git clone https://github.com/xinpengfei520/MyChevrolet.git
cd MyChevrolet

# ローカル単体テストを実行
./gradlew :automotive:testDebugUnitTest

# Debug APK をビルド -> automotive/build/outputs/apk/debug/automotive-debug.apk
./gradlew :automotive:assembleDebug

# Release APK をビルド -> automotive/build/outputs/apk/release/*.apk
./gradlew assembleRelease
```

## クイックスタート

詳細な実車手順とトラブルシュートは [docs/MONZA_2024_ADAPTATION_GUIDE.md](docs/MONZA_2024_ADAPTATION_GUIDE.md) および [docs/MONZA_2024_REAL_CAR_DEBUG_NOTES.md](docs/MONZA_2024_REAL_CAR_DEBUG_NOTES.md) を参照してください：

1. 車載機の純正ダイヤラーで `*#111#*` を入力して発信 → **`WIFI ADB`** をタップ（自動再起動されます）。
2. 再度 `*#111#*` → **純正設定入口** → ビルド番号 8 回タップで開発者向けオプションを有効化 → **二次ディスプレイをシミュレート → `480P (安全)`** をオンにします。
3. PC と車載機を同じモバイルホットスポットへ接続し `adb connect <車載機IP>:5555` を実行後、車載機上の **480P 小窓を 2 本指でピンチズーム**すると USB デバッグ許可ダイアログが表示されます。
4. インストール、安全権限付与、必要に応じて 4 つのプリインストールアプリの一括凍結を実行します：

```bash
# 1. ビルド済み APK をインストール
./scripts/monza_adb_tune.sh -s <車載機IP>:5555 install

# 2. 輝度・オーバーレイ・戻るボタンユーザー補助・通知リスナーを安全付与（純正サービスを保持）
#    注意：grant 後に am force-stop を実行しないでください（Android 10 でユーザー補助が解除されます）
./scripts/monza_adb_tune.sh -s <車載機IP>:5555 grant

# 3. 任意：検証済みプリインストール影音アプリ 4 件を一括凍結（100% 可逆・約 58 MB 節約）
./scripts/monza_adb_tune.sh -s <車載機IP>:5555 freeze-bloat

# 4. 読み取り専用でハードウェア・画面・RAM・VHAL 情報を収集 (diagnostics_output/ に保存)
./scripts/monza_adb_probe.sh <車載機IP>:5555
```

5. 車載機での表示・操作を確認後、必要に応じてデフォルトホーム（`HOME`）へ設定します（純正ランチャーは自動バックアップされ、1 コマンドで復元可能）：

```bash
# デフォルトの HOME ランチャーに設定
./scripts/monza_adb_tune.sh -s <車載機IP>:5555 set-home

# いつでも純正ランチャーへ復元
./scripts/monza_adb_tune.sh -s <車載機IP>:5555 restore-home
```

## 使い方

### ランチャーの基本操作

- **左コックピットペイン**：
  - 上部に **1 行日付＋大型時計**。
  - **CarPlay メディアカード**：通知リスナー許可時は再生中の曲名・アーティスト・カバー画像を表示。**前へ／再生・一時停止／次へ**で音楽アプリや Bluetooth 音楽を操作でき、上部タップで音楽アプリを起動します。
  - **ナビ＆Apple CarPlay 大型タイル**：ナビや CarPlay / 電話を自動検出し、**長押し**で任意のアプリへ変更可能。
  - **大型輝度スライダー**：Monza 純正と同じ `10–255` 範囲を `-` / `+` ボタンまたは太めのつまみで直感調整（`WRITE_SETTINGS` 許可時はシステム輝度、未許可時はウィンドウ輝度へフォールバック）。
- **右ページ分割アプリグリッド**：大型 **`4×2`** アイコンを左右スワイプで切替（下部中央ゴールドカプセル表示、`5×2` 切替可）。アイコン**長押し**でアプリ情報表示または非表示にできます。
- **グローバル戻るボタン**：画面左右へドラッグ配置でき、座標を記憶。どの画面でも 1 タップでシステム戻るを実行します。
- **実機診断・設定（`DiagnosticsActivity`）**：アプリ内 4 言語切替、左純正ドック余白（`0–160 dp`）、`4×2` / `5×2` 切替、戻るボタン ON/OFF、曲名取得権限、非表示アプリ復元、診断結果コピー／`monza_probe_report.txt` エクスポートに対応。

### ADB ツールリファレンス

| メソッド / コマンド | 説明 |
| --- | --- |
| `./scripts/monza_adb_probe.sh [IP:5555]` | `getprop`、`wm size`/`density`、`dumpsys display`/window、`meminfo`、`HOME` 候補、`car_service`、アプリ出力レポートを読み取り専用で収集し `diagnostics_output/` へ保存します。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] install [apk]` | Debug / Release APK をインストールします（`adb install -r -d`）。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] grant` | `WRITE_SETTINGS`・`SYSTEM_ALERT_WINDOW` を許可し、純正 `AppWatcherService` を残したまま `FloatingBackAccessibilityService` と `CockpitMediaListenerService` を安全に追記します。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] set-home` | 現在の純正 `HOME` コンポーネントを保存した上で、`MyChevrolet` をデフォルトホームへ切り替えます。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] restore-home` | バックアップ済みの純正 `HOME` ランチャーへ即座に復元します。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] freeze-bloat` | 実車検証済みのプリインストール影音アプリ 4 件（Kuwo `cn.kuwo.kwmusiccar`・Youku `com.youku.car`・Changba `com.changba.sd`・PureMic `com.loostone.puremic`）を可逆停止します。Bluetooth 音楽・FM・CarPlay・ナビ・バックカメラに影響しません。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] unfreeze-bloat` | 上記 4 アプリを一括で再有効化します（`pm enable`）。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] freeze <pkg>` | コアシステム保護リスト付きで指定パッケージを可逆無効化（`pm disable-user --user 0`）します。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] unfreeze <pkg>` | 無効化したパッケージを再有効化します（`pm enable <pkg>`）。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] status` | 現在のデフォルト `HOME`、無効化済みパッケージ、空き RAM、`MyChevrolet` の PSS メモリ使用量を表示します。 |

## プロジェクト構成

```text
MyChevrolet/
├── automotive/                                  # 単一 Android Automotive アプリモジュール
│   ├── build.gradle.kts                         # SDK 28–33, Java 17, android.car, ViewBinding
│   ├── automotive.jks                           # 車載機上書き更新用の固定署名キーストア
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml              # HOME, distractionOptimized, ユーザー補助・通知リスナー宣言
│       │   ├── java/com/vance/xin/my/chevrolet/
│       │   │   ├── App.kt                       # グローバル Application と onTrimMemory キャッシュ解放
│       │   │   ├── base/BaseBindingActivity.kt  # リフレクション ViewBinding 基底クラスと Insets 処理
│       │   │   ├── car/                         # VehicleState, GearMapper, CarVehicleController
│       │   │   ├── data/LauncherPrefs.kt        # 言語、ドック余白、列数、戻るボタン、カスタムタイル、非表示設定
│       │   │   ├── diagnostics/                 # MonzaDiagnosticsCollector
│       │   │   ├── entity/AppInfoEntity.kt      # 軽量アプリメタデータモデル
│       │   │   ├── ext/ViewExt.kt               # 表示切替と連打防止クリック拡張
│       │   │   ├── media/MediaCockpitController.kt # デュアルチャネル MediaSession + AudioManager 制御
│       │   │   ├── service/                     # FloatingBackAccessibilityService, CockpitMediaListenerService
│       │   │   ├── ui/                          # MainActivity, AppPageAdapter, DiagnosticsActivity
│       │   │   ├── utils/                       # AppIconCache, BrightnessHelper, LocaleHelper, LogUtils, ViewBindingUtil
│       │   │   └── vm/                          # AppListViewModel, AppPaginationHelper, CockpitShortcutResolver
│       │   └── res/                             # ゼロビットマップ XML、values-h600dp 実車寸法、4 言語リソース
│       └── test/                                # JVM 単体テスト (GearMapperTest, AppPaginationHelperTest, CockpitShortcutResolverTest)
├── docs/
│   ├── MONZA_2024_HARDWARE_PROFILE.md           # 実車検証済み 2024 Monza ハードウェア・ファームウェア情報
│   ├── MONZA_2024_ADAPTATION_GUIDE.md           # 実車インストール・診断・4 アプリ一括凍結ガイド
│   ├── MONZA_2024_REAL_CAR_DEBUG_NOTES.md       # 実車デバッグ知見・ADB 許可手順・DNS 修正ガイド
│   ├── MONZA_2024_APPS_AND_TOOLS.md             # 動作確認済み車載アプリ・ADB ツール入手先一覧
│   └── images/                                  # アーキテクチャ図と最新 160 dpi スクリーンショット群
├── scripts/
│   ├── monza_adb_probe.sh                       # 読み取り専用実機診断スクリプト
│   └── monza_adb_tune.sh                        # 可逆な ADB インストール・付与・HOME 切替・一括凍結スクリプト
├── .github/workflows/android.yml                # v* タグトリガーの Release APK ビルド CI
├── AGENTS.md                                    # AI コーディングエージェント向け唯一の信頼できる情報源
└── CLAUDE.md                                    # @AGENTS.md のインポート参照
```

## 互換性と既知の制限

| 領域 | 状態 |
| --- | --- |
| Android 10（API 29）AAOS | 主要ターゲット（`eemc21ap1_64_car`、実車 `1920 × 720 @ 160 dpi` 検証済み）。API 30+/33+ 向け呼び出しはすべて API 29 互換分岐済み。 |
| 3.0 GB RAM 制約 | 純正環境での空きメモリは約 800–1180 MB です。大容量ビットマップを避け、必要に応じて `freeze-bloat` で約 58 MB 節約できます。 |
| デュアル画面メーターと VHAL | 実車確認済み：左メーターは独立した MCU/RTOS ドメイン（Android 側は `Display#0` のみ露出）、標準 AAOS ギア／車速 VHAL は `Toy Vehicle` スタブであり実 MCU 信号は特権 `0x2870xxxx` に保護されています。そのためホーム画面は実用性の高い音楽制御＋ナビ／CarPlay に注力しています。 |
| テザリング時の DNS 障害 | iPhone ホットスポットの IPv6 リンクローカル DNS（`fe80::...`）が Android 10 `dnsresolver` でロックを起こし `UnknownHostException` になる場合があります。標準のプライベート DNS（`dns.alidns.com`）設定で恒久解決します（[MONZA_2024_REAL_CAR_DEBUG_NOTES.md](docs/MONZA_2024_REAL_CAR_DEBUG_NOTES.md) 参照）。 |
| 署名キーストア（`automotive/automotive.jks`） | 実車での上書きインストールを維持するため debug/release 共通の固定署名を使用しています。再生成しないでください。 |
| ProGuard / R8 難読化 | 現在は無効（`isMinifyEnabled = false`）。有効化する場合は `BaseBindingActivity` と `ViewBindingUtil` の ViewBinding リフレクション向け keep ルール追加が必要です。 |

## FAQ

<details>
<summary><b>23〜25 年式 Chevrolet Monza で USB デバッグ許可ダイアログが出ない場合は？</b></summary>

`*#111#*` → **`WIFI ADB`**（再起動）→ 再度 `*#111#*` → **純正設定入口** → 開発者向けオプションを有効化し **二次ディスプレイをシミュレート → `480P (安全)`** をオンにします。ホットスポット接続後に `adb connect <車載機IP>:5555` を実行し、車載機上の **480P 小窓を 2 本指ズーム**すると RSA 許可ダイアログが表示されます。詳細は [MONZA_2024_REAL_CAR_DEBUG_NOTES.md](docs/MONZA_2024_REAL_CAR_DEBUG_NOTES.md) を参照してください。
</details>

<details>
<summary><b>純正 Chevrolet ランチャーや凍結したアプリを元に戻すには？</b></summary>

`./scripts/monza_adb_tune.sh -s <車載機IP>:5555 restore-home` で純正 `HOME` ランチャーへ、`./scripts/monza_adb_tune.sh -s <車載機IP>:5555 unfreeze-bloat` で 4 つのプリインストールアプリを即座に復元できます。
</details>

<details>
<summary><b>画面左端が純正の 5 アイコン縦型ドックと重なってしまいます。</b></summary>

ホーム画面右上の **「診断・設定」** を開き、**「純正左ドック安全余白」** スライダー（`0–160 dp`）を調整してください。設定は即時反映され、再起動後も保持されます。
</details>

<details>
<summary><b>iPhone テザリング時にサードパーティ製アプリがネットワークエラーになる原因は？</b></summary>

車載機が通信をブロックしているのではなく、iPhone ホットスポットが配布する IPv6 DNS による Android 10 `dnsresolver` 障害です。以下のコマンドで標準プライベート DNS を設定すると 4G・Wi-Fi 両方で解消します：

```bash
adb -s <車載機IP>:5555 shell settings put global private_dns_mode hostname
adb -s <車載機IP>:5555 shell settings put global private_dns_specifier dns.alidns.com
```
</details>

## ロードマップ

- [x] 2024 Monza 実車キャリブレーション（`1920 × 720 @ 160 dpi`、`164 px` 左ドック、`60 px` ステータスバー、`values-h600dp` 最適化）
- [x] CarPlay 風 2 ペインコックピット（デュアルチャネル音楽カード、カスタマイズ可能なナビ／CarPlay タイル、大型 `10–255` 輝度スライダー、`4×2` / `5×2` グリッド）
- [x] 純正 `AppWatcherService` と安全共存する `78dp` ドラッグ可能グローバル戻るボタン
- [x] 3.0 GB RAM 最適化（ゼロビットマップ XML UI ＋ `4 MB` LRU キャッシュ ＋ 4 アプリ一括 `freeze-bloat` / `unfreeze-bloat`）
- [x] 英・中・日・韓 4 言語アプリ内即時切替、`distractionOptimized` 対応、専用アイコン、内蔵 `DiagnosticsActivity` プローブ
- [x] 実車デバッグ手順書・iPhone テザリング DNS 修正・検証済み車載アプリ入手リスト
- [ ] アプリアイコンのドラッグ並べ替えと省メモリ配色テーマ切替
- [ ] 輝度または日没スケジュールに連動した昼夜コックピット自動テーマ切替

## コントリビューション

コントリビューションを歓迎します。変更前に [AGENTS.md](AGENTS.md) で規約とハードウェア制約を確認してください：

1. リポジトリをフォークします。
2. ブランチを作成します：`git checkout -b feat/my-feature`。
3. JDK 17 環境で `./gradlew :automotive:testDebugUnitTest :automotive:assembleDebug` を実行し動作を検証します。
4. [Conventional Commits](https://www.conventionalcommits.org/) に従ってコミットします。VIN コードやシリアル番号を含む実車写真・診断出力は絶対にコミットしないでください（`images/` と `diagnostics_output/` は `.gitignore` 済みです）。
5. 変更内容と検証結果を明記して Pull Request を作成します。

## 作者

**Xin Vance** ([@xinpengfei520](https://github.com/xinpengfei520))

## ライセンス

本プロジェクトは **MIT License** の下で公開されています。詳細は [LICENSE](LICENSE) をご覧ください。

```text
MIT License
Copyright (c) 2024-2026 Xin Vance
```

## 謝辞

- [android/car-samples](https://github.com/android/car-samples) — Android Automotive OS Car API リファレンス
- [BRV](https://github.com/liangjingkanji/BRV) & [XWidget](https://gitee.com/pichs/xwidget) — Android UI 補助ライブラリ
- [Apple CarPlay](https://developer.apple.com/jp/carplay/) — 車載コックピット UI のインスピレーション

---

このプロジェクトが役に立ったら、ぜひ ⭐ を付けて応援してください。

## Star History

[![Star History Chart](https://api.star-history.com/svg?repos=xinpengfei520/MyChevrolet&type=Date)](https://star-history.com/#xinpengfei520/MyChevrolet&Date)
