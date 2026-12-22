# MyChevrolet

**2024 年式 Chevrolet Monza デュアルスクリーン車載機向けに設計された CarPlay 風 Android Automotive カスタムランチャーと、安全・可逆な ADB 診断／チューニングツールセット。**

[English](README.md) · [简体中文](README.zh-CN.md) · **日本語** · [한국어](README.ko.md)

[![Version](https://img.shields.io/badge/version-v1.0.1-blue.svg)](https://github.com/xinpengfei520/MyChevrolet/releases)
[![Platform](https://img.shields.io/badge/Platform-Android%20Automotive%2010%2B-3DDC84.svg)](https://github.com/xinpengfei520/MyChevrolet)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.8.0-7F52FF.svg)](https://github.com/xinpengfei520/MyChevrolet)
[![Gradle](https://img.shields.io/badge/Gradle-8.0-02303A.svg)](https://github.com/xinpengfei520/MyChevrolet)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Download](https://img.shields.io/badge/Download-v1.0.1-success.svg)](https://github.com/xinpengfei520/MyChevrolet/releases/latest)

[![GitHub stars](https://img.shields.io/github/stars/xinpengfei520/MyChevrolet.svg?style=social)](https://github.com/xinpengfei520/MyChevrolet/stargazers)
[![GitHub forks](https://img.shields.io/github/forks/xinpengfei520/MyChevrolet.svg?style=social)](https://github.com/xinpengfei520/MyChevrolet/network/members)
[![GitHub issues](https://img.shields.io/github/issues/xinpengfei520/MyChevrolet.svg)](https://github.com/xinpengfei520/MyChevrolet/issues)
[![PRs welcome](https://img.shields.io/badge/PRs-welcome-brightgreen.svg)](https://github.com/xinpengfei520/MyChevrolet/pulls)

<p align="center">
  <img src="docs/images/architecture.webp" alt="MyChevrolet アーキテクチャ図" width="100%" />
</p>

<p align="center">
  <sub>MyChevrolet のレイヤー構成：CarPlay 風コックピット UI、3 GB RAM 向け LRU アイコンキャッシュ、防御的な Android Car API / VHAL プローブ、可逆な Monza 用 ADB ツール群。</sub>
</p>

<p align="center">
  <a href="https://github.com/xinpengfei520/MyChevrolet/releases/latest">
    <img src="https://img.shields.io/badge/Download_v1.0.1-success?style=for-the-badge" alt="MyChevrolet をダウンロード" />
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

2024 年式 Chevrolet Monza は、64 ビット Android 10 Automotive 車載機（`eemc21ap1_64_car`、MediaTek 8 コア、3.0 GB RAM）で動作する 10.25 インチ×2 のデュアルワイドスクリーンを備えています。純正システムだけで待機時に約 2.2 GB のメモリを消費し（空きは約 800 MB）、センターディスプレイの左端には 5 アイコンの純正縦型ドックが常駐するため、一般的なスマートフォン用ランチャーでは表示欠け、メモリ圧迫、車載 API 呼び出し時のクラッシュが発生しがちです。

**MyChevrolet** はこれらの実機制約に合わせて設計されています。ビットマップ背景を使わない軽量な CarPlay 風 2 ペインホーム画面、例外隔離済みの `android.car` テレメトリと実機 VHAL／ディスプレイ診断画面、そして `/system` パーティションを変更しない可逆な ADB スクリプトを提供します。

## 機能

- ✅ **CarPlay 風 2 ペインワイドコックピット** — 左ペインに時計・日付、ギア／車速カード、3 GB RAM モニター、10–255 輝度スライダー、4 枠のピン留めショートカットを配置。右ペインは横スワイプ対応のページ分割アプリグリッド（`4×2` / `5×2`）。
- ✅ **3.0 GB RAM 向け徹底軽量化** — 高解像度ビットマップ背景を廃止（純 XML グラデーションとガラス調カード）し、`96×96 px` / `4 MB` 上限の LRU アイコンキャッシュ（`AppIconCache`）と `onTrimMemory` / `onLowMemory` 自動解放を実装。
- ✅ **純正左常駐ドックの安全領域対応** — Android の `WindowInsets` を取得しつつ、リアルタイムに調整・保存できる左余白スライダー（`0–160 dp`）を備え、純正 5 アイコンドックとの重なりを回避。
- ✅ **防御的な Android Car API とギア HUD** — `CarPropertyManager`（`CURRENT_GEAR`、`PERF_VEHICLE_SPEED`）を null / `SecurityException` から完全隔離し、連続シフト時の競合を防ぐ中央ギア HUD とタップによる `P/R/N/D` デモ機能を搭載。
- ✅ **内蔵実機診断プローブ** — `DiagnosticsActivity` が全 `DisplayManager` ディスプレイ、実測 `WindowInsets`、リアルタイム RAM／アプリ PSS、全 VHAL・Vendor プロパティ一覧、純正関連パッケージを収集し、コピーおよび `monza_probe_report.txt` へのエクスポートに対応。
- ✅ **4 言語アプリ内ローカライズと専用コックピットアイコン** — README と同じ `English`・`简体中文`・`日本語`・`한국어` の 4 言語 UI リソース、走行中表示対応の `distractionOptimized` 設定、専用ダークコックピット Adaptive Icon を搭載。
- ✅ **可逆な ADB 診断・チューニングスクリプト** — 読み取り専用の診断スクリプト（[monza_adb_probe.sh](scripts/monza_adb_probe.sh)）と、純正 `HOME` 自動バックアップ／復元およびコアシステム保護リスト付きのチューニングスクリプト（[monza_adb_tune.sh](scripts/monza_adb_tune.sh)）を同梱。

## スクリーンショット

2024 年式 Chevrolet Monza の画面仕様（`1920 × 720`・`213 dpi`・`3 GB RAM`）に合わせて構成した Android Automotive OS エミュレーターでの実機動作キャプチャ：

| CarPlay 風 2 ペインコックピット（日本語） | 走行中リアルタイムギア HUD（`D · 59 km/h`） |
| :---: | :---: |
| ![日本語コックピット画面](docs/images/screenshot_dashboard_ja.webp) | ![走行中ギア HUD](docs/images/screenshot_gear_hud.webp) |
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
    STATE[状態・キャッシュ・設定層<br/>AppListViewModel · AppPaginationHelper · AppIconCache · LauncherPrefs]
    CAR[車両テレメトリ・診断層<br/>CarVehicleController · GearMapper · MonzaDiagnosticsCollector · BrightnessHelper]
    SYS[2024 Monza AAOS・ADB ツール<br/>eemc21ap1_64_car API 29 · CarService/VHAL · monza_adb_probe.sh · monza_adb_tune.sh]

    UI -->|StateFlow / Intent| STATE
    UI -->|テレメトリ・プローブ| CAR
    STATE -->|PackageManager / SharedPrefs| SYS
    CAR -->|android.car / System Services| SYS
```

- **コックピット UI 層**（`ui/`、`base/`）：`BaseBindingActivity<VB>` を継承し、`initView() → initObserver() → initData()` の順序を厳守。透明システムバーと `WindowInsets` コールバックを保持します。
- **状態・キャッシュ・設定層**（`vm/`、`data/`、`utils/`）：`Dispatchers.IO` 上で `Mutex.withLock` によりアプリ一覧をスキャンし、`4 MB` LRU キャッシュへアイコンを縮小格納。ドック余白・列数・ピン留め・非表示設定を永続化します。
- **車両テレメトリ・診断層**（`car/`、`diagnostics/`）：標準 `VehiclePropertyIds` を安全に購読しつつ、`CarPropertyManager.getPropertyList()` で標準・Vendor（`0x20000000`）プロパティを全件列挙します。
- **関連ドキュメント**：[docs/MONZA_2024_HARDWARE_PROFILE.md](docs/MONZA_2024_HARDWARE_PROFILE.md)、[docs/MONZA_2024_ADAPTATION_GUIDE.md](docs/MONZA_2024_ADAPTATION_GUIDE.md)、[AGENTS.md](AGENTS.md) を参照してください。

## 動作環境

| 項目 | 要件 |
| --- | --- |
| 対象車載ハードウェア | 2024 年式 Chevrolet Monza（`eemc21ap1_64_car`、Android 10 / API 29、ARM64、3.0 GB RAM） |
| Android SDK 互換性 | `minSdk = 28`、`compileSdk = 33`、`targetSdk = 33`、`useLibrary("android.car")` |
| ビルドツールチェーン | JDK 17、Gradle Wrapper `8.0`、Android Gradle Plugin `8.0.2`、Kotlin `1.8.0` |
| ホスト側デバッグツール | WiFi ADB / USB ADB でのインストール・診断用 `adb`（`Android platform-tools`） |

## インストール

### 方法 1: ビルド済み版をインストール

[GitHub Releases](https://github.com/xinpengfei520/MyChevrolet/releases/latest) から最新のリリース APK をダウンロードします（注：リリース済みタグは当時のスナップショットです。最新のフェーズ 1 デュアルスクリーン UI・診断プローブを利用する場合は下のソースビルドをお使いください）。

WiFi ADB または USB ADB でインストールします：

```bash
adb install -r automotive-release.apk
```

### 方法 2: ソースからビルド

**JDK 17** と **Android SDK（Platform 33）**（`JAVA_HOME`、`ANDROID_HOME` または `local.properties`）を用意してください：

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

詳細な実車手順は [docs/MONZA_2024_ADAPTATION_GUIDE.md](docs/MONZA_2024_ADAPTATION_GUIDE.md) を参照してください：

1. 車載機の純正ダイヤラーで `*#111#*` を入力し、**発信ボタン**を押してエンジニアリングメニューを開きます。
2. PC と車載機を同じモバイルホットスポットへ接続し、**`WIFI ADB`** を有効にします（USB 接続時は **`ADB模式切换`** を使用）。
3. PC からインストール、権限付与、読み取り専用の診断収集を実行します：

```bash
# 1. ビルド済み APK をインストール
./scripts/monza_adb_tune.sh -s <車載機IP>:5555 install

# 2. 輝度変更権限 (WRITE_SETTINGS) の付与と Car API 権限確認
./scripts/monza_adb_tune.sh -s <車載機IP>:5555 grant

# 3. 読み取り専用でハードウェア・画面・RAM・VHAL 情報を収集 (diagnostics_output/ に保存)
./scripts/monza_adb_probe.sh <車載機IP>:5555
```

4. 車載機での表示・操作を確認後、必要に応じてデフォルトホーム画面（`HOME`）へ設定します（純正ランチャーは自動バックアップされ、1 コマンドで復元可能です）：

```bash
# デフォルトの HOME ランチャーに設定
./scripts/monza_adb_tune.sh -s <車載機IP>:5555 set-home

# いつでも純正ランチャーへ復元
./scripts/monza_adb_tune.sh -s <車載機IP>:5555 restore-home
```

## 使い方

### ランチャーの基本操作

- **左ダッシュボード**：時刻・日付、ギア／車速、空き RAM を常時表示します。**ギアカード**をタップすると `P → R → N → D` のシフト HUD デモを切り替えられ、**テレメトリ／RAM 領域**または右上の**「诊断与设置」**から `DiagnosticsActivity` を開けます。
- **輝度スライダー**：Monza 純正と同じ `10–255` 範囲で輝度を調整します（`WRITE_SETTINGS` 許可時はシステム全体に反映、未許可時はウィンドウ輝度へフォールバック）。
- **ページ分割アプリグリッド**：左右スワイプに加えて、悪路でも操作しやすい下部の**前後ページボタン**に対応。アプリアイコンを**長押し**すると、左ドック 4 枠へのピン留め／解除、アプリ情報表示、グリッドからの非表示を行えます。
- **実機診断・設定（`DiagnosticsActivity`）**：左純正ドック余白（`0–160 dp`）の調整、`4×2` / `5×2` 列数切替、非表示アプリの復元、VHAL／画面／メモリ診断結果の閲覧と `monza_probe_report.txt` エクスポートが可能です。

### ADB ツールリファレンス

| メソッド / コマンド | 説明 |
| --- | --- |
| `./scripts/monza_adb_probe.sh [IP:5555]` | `getprop`、`wm size`/`density`、`dumpsys display`/window、`meminfo`、`HOME` 候補、`car_service`、アプリ出力レポートを読み取り専用で収集し、Git 無視対象の `diagnostics_output/` へ保存します。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] install [apk]` | Debug / Release APK をインストールします（`adb install -r -d`）。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] grant` | `appops` で `WRITE_SETTINGS` を許可し、Car API 権限の付与可否を確認します。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] set-home` | 現在の純正 `HOME` コンポーネントを保存した上で、`MyChevrolet` をデフォルトホームへ切り替えます。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] restore-home` | バックアップ済みの純正 `HOME` ランチャーへ即座に復元します。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] freeze <pkg>` | コアシステム保護リスト（SystemUI / Car / Settings / Phone 等を拒否）付きで、可逆な `pm disable-user --user 0 <pkg>` を実行します。 |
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
│       │   ├── AndroidManifest.xml              # HOME インテントフィルタ、Car 権限、queries 定義
│       │   ├── java/com/vance/xin/my/chevrolet/
│       │   │   ├── App.kt                       # グローバル Application と onTrimMemory キャッシュ解放
│       │   │   ├── base/BaseBindingActivity.kt  # リフレクション ViewBinding 基底クラスと Insets 処理
│       │   │   ├── car/                         # VehicleState, GearMapper, CarVehicleController
│       │   │   ├── data/LauncherPrefs.kt        # ドック余白、列数、ピン留め／非表示設定
│       │   │   ├── diagnostics/                 # MonzaDiagnosticsCollector
│       │   │   ├── entity/AppInfoEntity.kt      # 軽量アプリメタデータモデル
│       │   │   ├── ext/ViewExt.kt               # 表示切替と連打防止クリック拡張
│       │   │   ├── ui/                          # MainActivity, AppPageAdapter, DiagnosticsActivity
│       │   │   ├── utils/                       # AppIconCache, BrightnessHelper, LogUtils, ViewBindingUtil
│       │   │   └── vm/                          # AppListViewModel, AppPaginationHelper
│       │   └── res/                             # ゼロビットマップ XML コックピット背景と横画面レイアウト
│       └── test/                                # JVM 単体テスト (GearMapperTest, AppPaginationHelperTest)
├── docs/
│   ├── MONZA_2024_HARDWARE_PROFILE.md           # 匿名化済み 2024 Monza 実機ハードウェア・ファームウェア情報
│   ├── MONZA_2024_ADAPTATION_GUIDE.md           # 実車インストール・診断・安全チューニングガイド
│   └── images/architecture.webp                 # トップアーキテクチャ図
├── scripts/
│   ├── monza_adb_probe.sh                       # 読み取り専用実機診断スクリプト
│   └── monza_adb_tune.sh                        # 可逆な ADB インストール・HOME 切替・チューニングスクリプト
├── .github/workflows/android.yml                # v* タグトリガーの Release APK ビルド CI
├── AGENTS.md                                    # AI コーディングエージェント向け唯一の信頼できる情報源
└── CLAUDE.md                                    # @AGENTS.md のインポート参照
```

## 互換性と既知の制限

| 領域 | 状態 |
| --- | --- |
| Android 10（API 29）AAOS | 主要ターゲット（`eemc21ap1_64_car`）。API 30+/33+ 向け呼び出しはすべて API 29 互換分岐済み。 |
| 3.0 GB RAM 制約 | 純正環境での空きメモリは約 800 MB です。高解像度ビットマップ背景や常駐ウィジェットの追加は避けてください。 |
| 車両テレメトリ（`CAR_POWERTRAIN` / `CAR_SPEED`） | 一部の AAOS ビルドでは `signature\|privileged` 権限が必要、またはドア／空調／シフト信号が独自 MCU サービス経由の場合があります。実機で `DiagnosticsActivity` と `monza_adb_probe.sh` を実行して利用可能なチャネルを確認してください。 |
| 純正サイドロード・4G ホワイトリスト制限 | 車載内蔵 SIM の 4G ホワイトリストやファームウェア側のサイドロード制限はメーカー／通信事業者ポリシーによって管理されています。大容量のオンラインナビ・メディアには Monza 標準の Apple CarPlay / Baidu CarLife / Huawei HiCar の併用を推奨します。 |
| 署名キーストア（`automotive/automotive.jks`） | 実車での上書きインストールを維持するため debug/release 共通の固定署名を使用しています。再生成しないでください。 |
| ProGuard / R8 難読化 | 現在は無効（`isMinifyEnabled = false`）。有効化する場合は `BaseBindingActivity` と `ViewBindingUtil` の ViewBinding リフレクション向け keep ルール追加が必要です。 |

## FAQ

<details>
<summary><b>2024 年式 Chevrolet Monza でエンジニアリングメニューを開くには？</b></summary>

車載機の純正電話ダイヤラーで `*#111#*` を入力して発信ボタンを押してください。そこから `WIFI ADB`、`ADB模式切换`、Android 標準設定、ファクトリー設定へアクセスできます。
</details>

<details>
<summary><b>純正 Chevrolet ランチャーへ元に戻すにはどうすればいいですか？</b></summary>

`./scripts/monza_adb_tune.sh -s <車載機IP>:5555 restore-home` を実行すると、バックアップ済みの純正 `HOME` ランチャーへ即座に復元できます。車載機上の **「诊断与设置 → 打开系统默认桌面设置 (HOME)」** からも手動切替可能です。
</details>

<details>
<summary><b>画面左端が純正の 5 アイコン縦型ドックと重なってしまいます。</b></summary>

ホーム画面右上の **「诊断与设置」** を開き、**「原厂左侧常驻 Dock 避让留白」** スライダー（`0–160 dp`）を調整してください。設定は即時反映され、再起動後も保持されます。
</details>

<details>
<summary><b>通常の Android エミュレーターでギアや車速が "--" と表示されるのはなぜですか？</b></summary>

通常の非 Automotive エミュレーターには `android.car` の `CarService` や VHAL プロパティが存在しないためです。`CarVehicleController` はクラッシュせず安全にフォールバックします。左ペインの**ギアカード**をタップすると `P / R / N / D` のシフト HUD をプレビューできます。
</details>

## ロードマップ

- [x] CarPlay 風 2 ペイン横画面ランチャー、ページ分割グリッド（`4×2` / `5×2`）、ピン留め・非表示／復元機能
- [x] 3.0 GB RAM 最適化（ゼロビットマップ XML コックピット UI ＋ `4 MB` LRU アイコンキャッシュ）
- [x] 防御的な `CarPropertyManager` ラッパー、輝度スライダー（`10–255`）、内蔵 `DiagnosticsActivity` VHAL／ディスプレイプローブ
- [x] 英・中・日・韓 4 言語アプリ内ローカライズ、`distractionOptimized` 走行表示対応、専用コックピットアイコン
- [x] 可逆な ADB 診断・チューニングスクリプト（`monza_adb_probe.sh` / `monza_adb_tune.sh`）
- [ ] 実機 `monza_adb_probe.sh` 出力に基づく正確な解像度・DPI・純正左ドック幅のキャリブレーション
- [ ] 確認済み VHAL／OEM MCU チャネルに応じた第 2 段階の車両信号連携（ドア・空調・シートヒーター・ライト）
- [ ] オプションのメディア再生コントロールカード（`MediaSessionManager`）と検証済みの安全な省メモリプリセット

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
