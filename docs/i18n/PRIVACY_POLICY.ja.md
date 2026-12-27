# プライバシーポリシー — GambitTree

**発効日：** 2026年12月27日
**開発者：** Northfield Software LTD (Maani Singh)
**サポートメール：** maanindersinghsidhu@gmail.com
**住所：** 89 Queens Head Road, Birmingham, UK
**公開ポリシーURL：** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#gambit-tree

## 1. オフラインファーストアーキテクチャとローカルデータ
GambitTreeは、Android RoomとDataStoreを使用して、チェスのオープニングレパートリー本、PGNムーブツリー、新工夫ノート、SM-2間隔反復のレビュー統計をデバイス上にローカルに保存します。アカウントを作成することなく、完全にオフラインでレパートリーの構築、インポート、エクスポート、ドリルを行うことができます。

## 2. オプションのクラウド同期とGoogleサインイン
デバイス間でProレパートリーをバックアップするために**設定と同期**でGoogleサインインを選択した場合、GambitTreeはGoogle Credential ManagerおよびFirebase Authentication（`fleet-03-maani` / `gambit-tree-bpjcv`下のテナント分離）を使用してアカウントを認証し、ユーザー固有のCloud Firestoreパス（`/users/{uid}/...`）内に転送時暗号化されたレパートリーレコードを保存します。同期はいつでも削除または停止できます。

## 3. Firebase AI Logic (Gemini 2.5 Flash)
**AI定跡プラン**（Pro）をタップすると、GambitTreeはFirebase AI Logicを介して、選択されたチェスのFENポジション、PGN分岐の動き、サイドの視点のみをGemini 2.5 Flashに送信し、定跡プラン、ポーンブレイク、罠の警告を生成します。チェスのプロンプトには個人識別情報は含まれません。

## 4. アプリ内購入 (Google Play Billing)
サブスクリプションおよび買い切りの解除は、Google Play Billingによって安全に処理されます。Northfield Software LTDは決済カードの詳細を収集または保存しません。

## 5. 広告およびサードパーティ製トラッカー
GambitTreeには、**広告なし**、**広告SDKなし**、**行動アナリティクストラッカーなし**の特長があります。

## 6. 権限
GambitTreeは、機密性の高いランタイム権限（位置情報、カメラ、マイク、連絡先、外部ストレージ権限など）を一切要求しません。

## 7. データ削除およびお問い合わせ
オプションのクラウドバックアップデータの削除要求やプライバシーに関する質問については、**maanindersinghsidhu@gmail.com** までメールでお問い合わせください。
