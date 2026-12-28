# Politique de confidentialité — GambitTree

**Date d'entrée en vigueur :** 27 décembre 2026
**Développeur :** Northfield Software LTD (Maani Singh)
**E-mail de contact :** maanindersinghsidhu@gmail.com
**Adresse :** 89 Queens Head Road, Birmingham, UK
**URL de la politique publique :** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#gambit-tree

## 1. Architecture hors ligne et données locales
GambitTree stocke vos livres de répertoire d'ouvertures d'échecs, vos arbres de coups PGN, vos notes de nouveautés et vos statistiques de révision par répétition espacée SM-2 localement sur votre appareil à l'aide d'Android Room et DataStore. Vous pouvez créer, importer, exporter et entraîner vos répertoires entièrement hors ligne sans créer de compte.

## 2. Synchronisation cloud optionnelle et Google Sign-In
Si vous choisissez de vous connecter avec Google dans **Paramètres et synchronisation** pour sauvegarder votre répertoire Pro sur plusieurs appareils, GambitTree utilise Google Credential Manager et Firebase Authentication (isolé par locataire sous `fleet-03-maani` / `gambit-tree-bpjcv`) pour authentifier votre compte et stocker vos enregistrements de répertoire chiffrés en transit dans votre chemin CloudFirestore spécifique à l'utilisateur (`/users/{uid}/...`). Vous pouvez supprimer ou arrêter la synchronisation à tout moment.

## 3. Firebase AI Logic (Gemini 2.5 Flash)
Lorsque vous touchez **Plan d'ouverture par IA** (Pro), GambitTree envoie uniquement la position FEN d'échecs sélectionnée, les coups de la branche PGN et la perspective du camp à Gemini 2.5 Flash via Firebase AI Logic pour générer des plans d'ouverture, des ruptures de pions et des alertes de pièges. Aucune information d'identité personnelle n'est incluse dans la requête d'échecs.

## 4. Achats intégrés (Google Play Billing)
Les abonnements et les déblocages à vie sont traités en toute sécurité par Google Play Billing. Northfield Software LTD ne collecte ni ne stocke les détails des cartes de paiement.

## 5. Publicité et traqueurs tiers
GambitTree contient **zéro publicité**, **zéro SDK publicitaire** et **zéro traqueur d'analyse comportementale**.

## 6. Autorisations
GambitTree ne demande aucune autorisation sensible à l'exécution (pas de localisation, d'appareil photo, de microphone, de contacts ou d'autorisation de stockage externe).

## 7. Suppression des données et contact
Pour demander la suppression des données de sauvegarde cloud optionnelles ou poser des questions sur la confidentialité, envoyez un e-mail à **maanindersinghsidhu@gmail.com**.
