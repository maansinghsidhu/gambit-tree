# Privacy Policy — GambitTree

**Effective Date:** December 27, 2026
**Developer:** Northfield Software LTD (Maani Singh)
**Contact Email:** maanindersinghsidhu@gmail.com
**Address:** 89 Queens Head Road, Birmingham, UK
**Public Policy URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#gambit-tree

## 1. Offline-First Architecture & Local Data
GambitTree stores your chess opening repertoire books, PGN move trees, novelty notes, and SM-2 spaced-repetition review statistics locally on your device using Android Room and DataStore. You can build, import, export, and drill opening repertoires completely offline without creating an account.

## 2. Optional Cloud Sync & Google Sign-In
If you choose to sign in with Google in **Settings & Sync** to back up your Pro repertoire across devices, GambitTree uses Google Credential Manager and Firebase Authentication (tenant-isolated under `fleet-03-maani` / `gambit-tree-bpjcv`) to authenticate your account and store your encrypted-in-transit repertoire records inside your user-scoped Cloud Firestore path (`/users/{uid}/...`). You may delete or stop syncing at any time.

## 3. Firebase AI Logic (Gemini 2.5 Flash)
When you tap **AI Opening Plan** (Pro), GambitTree sends only the selected chess FEN position, PGN branch moves, and side perspective to Gemini 2.5 Flash via Firebase AI Logic to generate opening plans, pawn breaks, and trap warnings. No personal identity information is included in the chess prompt.

## 4. In-App Purchases (Google Play Billing)
Subscriptions and lifetime unlocks are processed securely by Google Play Billing. Northfield Software LTD does not collect or store payment card details.

## 5. Advertising & Third-Party Trackers
GambitTree contains **zero ads**, **zero ad SDKs**, and **zero behavioral analytics trackers**.

## 6. Permissions
GambitTree requests zero sensitive runtime permissions (no location, camera, microphone, contacts, or external storage permissions).

## 7. Data Deletion & Contact
To request deletion of optional cloud backup data or ask privacy questions, email **maanindersinghsidhu@gmail.com**.
