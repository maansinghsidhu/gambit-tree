# ドキュメント — GambitTree (日本語)

**GambitTree** (`com.northfield.gambittree`) は、ネイティブKotlin、Jetpack Compose、Material 3、Room、およびカスタムCompose `Canvas`グラフィックスで構築された、洗練されたオフラインファーストのチェスオープニングレパートリースタジオです。

## 主な機能
- **分割画面ボード＆折りたたみ式手順ツリー**：ピンチズーム可能な折りたたみ式PGNツリー（`VariationTreeCanvas`）とペアになった、ドラッグ＆タップ対応のインタラクティブベクターチェスボード。
- **純粋なKotlin製チェス＆PGNエンジン**：完全な合法手検証、FEN解析、ネストされたRAV `( ... )` PGNのインポート/エクスポート、NAG注釈（`!`、`?`、`!!`、`!?`）、戦術的矢印描画、決定的64ビットZobristトランスポジション検出。
- **SM-2間隔反復ラインレーナー**：自動対戦相手の応答、ヒント、連続日数追跡、間隔スケジューリングを備えた、白または黒の期限付きラインの訓練。
- **Android共有ターゲット＆Glanceウィジェット**：Android共有シートを介して他のアプリから`.pgn`ファイルやPGNテキストを直接受信。さらに、1タップで毎日のドリルを行えるJetpack Glanceホーム画面ウィジェットを搭載。
- **Pro機能（Google Play Billing v8）**：
  - 無制限のレパートリー本、完全な手順精度ヒートマップ＆トランスポジションマトリックス
  - **Gemini 2.5 Flash**（`com.google.firebase:firebase-ai`）による戦略的ポーンブレイク＆サイドラインの罠アノテーター（決定的オフライン位置ヒューリスティックフォールバック付き）
  - ブランデッドPDFオープニングスタディブックレット＆多章節PGN/CSV ZIPエクスポート
  - Google Credential Manager + テナント分離Firebase Auth + 名前付きCloud Firestoreを通じたオプションのマルチデバイスクラウドバックアップ。

## ソースからのビルド
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```

## プライバシー
コアのレパートリー編集、PGN解析、SM-2間隔反復ドリルは、広告なし・必須ログインなしでデバイス上で100%オフライン動作します。[PRIVACY_POLICY.ja.md](PRIVACY_POLICY.ja.md)をご覧ください。
