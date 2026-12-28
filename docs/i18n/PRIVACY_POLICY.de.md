# Datenschutzrichtlinie — GambitTree

**Gültig ab:** 27. Dezember 2026
**Entwickler:** Northfield Software LTD (Maani Singh)
**Kontakt-E-Mail:** maanindersinghsidhu@gmail.com
**Adresse:** 89 Queens Head Road, Birmingham, UK
**Öffentliche Richtlinien-URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#gambit-tree

## 1. Offline-First-Architektur & lokale Daten
GambitTree speichert deine Schacheröffnungs-Repertoire-Bücher, PGN-Zugbäume, Neuerungsnotizen und SM-2-Intervalltrainingsstatistiken lokal auf deinem Gerät mithilfe von Android Room und DataStore. Du kannst Repertoire-Bücher komplett offline erstellen, importieren, exportieren und trainieren, ohne ein Konto zu erstellen.

## 2. Optionale Cloud-Synchronisierung & Google Anmelden
Wenn du dich in **Einstellungen & Synchronisierung** mit Google anmeldest, um dein Pro-Repertoire geräteübergreifend zu sichern, verwendet GambitTree den Google Credential Manager und Firebase Authentication (mandantenisoliert unter `fleet-03-maani` / `gambit-tree-bpjcv`), um dein Konto zu authentifizieren und deine während der Übertragung verschlüsselten Repertoire-Einträge in deinem benutzerspezifischen Cloud Firestore-Pfad (`/users/{uid}/...`) zu speichern. Du kannst die Synchronisierung jederzeit löschen oder stoppen.

## 3. Firebase AI Logic (Gemini 2.5 Flash)
Wenn du auf **KI-Eröffnungsplan** (Pro) tippst, sendet GambitTree nur die ausgewählte Schach-FEN-Position, die PGN-Zweigzüge und die Seitenperspektive über Firebase AI Logic an Gemini 2.5 Flash, um Eröffnungspläne, Bauernbrüche und Fallenwarnungen zu generieren. Es sind keine persönlichen Identitätsinformationen in der Schachaufforderung enthalten.

## 4. In-App-Käufe (Google Play Billing)
Abonnements und lebenslange Freischaltungen werden sicher über Google Play Billing abgewickelt. Northfield Software LTD sammelt oder speichert keine Zahlungskartendaten.

## 5. Werbung & Drittanbieter-Tracker
GambitTree enthält **keinerlei Werbung**, **keine Werbe-SDKs** und **keinerlei Verhaltensanalyse-Tracker**.

## 6. Berechtigungen
GambitTree fordert null sensible Laufzeitberechtigungen an (kein Standort, keine Kamera, kein Mikrofon, keine Kontakte oder externen Speicherberechtigungen).

## 7. Datenlöschung & Kontakt
Um die Löschung optionaler Cloud-Backup-Daten zu beantragen oder Datenschutzfragen zu stellen, sende eine E-Mail an **maanindersinghsidhu@gmail.com**.
