# Informativa sulla privacy — GambitTree

**Data di entrata in vigore:** 27 dicembre 2026
**Sviluppatore:** Northfield Software LTD (Maani Singh)
**Email di supporto:** maanindersinghsidhu@gmail.com
**Indirizzo:** 89 Queens Head Road, Birmingham, Regno Unito
**URL della policy pubblica:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#gambit-tree

## 1. Architettura Offline-First e dati locali
GambitTree memorizza i tuoi libri di repertorio di aperture scacchistiche, alberi di mosse PGN, note sulle novità e statistiche di revisione SM-2 localmente sul tuo dispositivo utilizzando Android Room e DataStore. Puoi creare, importare, esportare ed eseguire ripetizioni sui repertori completamente offline senza creare un account.

## 2. Sincronizzazione cloud facoltativa e Google Sign-In
Se scegli di accedere con Google in **Impostazioni e sincronizzazione** per eseguire il backup del tuo repertorio Pro su più dispositivi, GambitTree utilizza Google Credential Manager e Firebase Authentication (con isolamento tenant in `fleet-03-maani` / `gambit-tree-bpjcv`) per autenticare il tuo account e memorizzare i record di repertorio crittografati in transito nel tuo percorso Cloud Firestore (`/users/{uid}/...`). Puoi eliminare o interrompere la sincronizzazione in qualsiasi momento.

## 3. Firebase AI Logic (Gemini 2.5 Flash)
Quando tocchi **Piano di apertura IA** (Pro), GambitTree invia a Gemini 2.5 Flash tramite Firebase AI Logic esclusivamente la posizione FEN degli scacchi selezionata, le mosse del ramo PGN e la prospettiva del lato per generare piani di apertura, rotture di pedoni e avvisi di trappole. Nessuna informazione di identità personale è inclusa nel prompt degli scacchi.

## 4. Acquisti in-app (Google Play Billing)
Gli abbonamenti e gli sblocchi a vita sono elaborati in modo sicuro da Google Play Billing. Northfield Software LTD non raccoglie né memorizza i dettagli delle carte di pagamento.

## 5. Pubblicità e tracker di terze parti
GambitTree contiene **zero annunci**, **zero SDK pubblicitari** e **zero tracker di analisi comportamentale**.

## 6. Autorizzazioni
GambitTree richiede zero autorizzazioni di runtime sensibili (nessuna posizione, fotocamera, microfono, contatti o archiviazione esterna).

## 7. Eliminazione dei dati e contatti
Per richiedere l'eliminazione dei dati di backup cloud opzionali o fare domande sulla privacy, invia un'email a **maanindersinghsidhu@gmail.com**.
