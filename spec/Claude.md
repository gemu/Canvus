# ResellHub – Projekt-Kontext für Claude Code

## TIER 1: Feste Regeln (immer zuerst prüfen)
- MVP-Scope strikt einhalten (siehe unten). Nichts aus der "Später"-Liste bauen, ohne expliziten Auftrag.
- Secrets (API-Keys, OAuth-Tokens, Plattform-Credentials) NIE ins Repo committen – immer über `.env` / Secret Manager.
- Plattform-Zugriffe sind strikt hinter dem `platform-adapters/`-Interface gekapselt. Kein Business-Code darf direkt eine Plattform-API/-Session ansprechen.
- Bei unklaren Anforderungen oder Architektur-Entscheidungen: Plan Mode nutzen, Annahmen explizit benennen, nicht direkt loscoden.
- Jede neue Plattform-Integration: eigenes Ticket, isoliert testbar.

## Projektüberblick
ResellHub automatisiert den Ablauf vom Foto-Upload bis zum Multi-Plattform-Verkauf für Reseller:
1. Bilder eines Artikels hochladen → KI erkennt Attribute (Kategorie, Marke, Zustand, Farbe, Maße) und legt einen Artikel-Entwurf an
2. KI generiert SEO-optimierten Titel + Beschreibung für den Artikel
3. KI schlägt eine grobe Preisspanne vor (Basis: Kategorie/Marke/Zustand); der Nutzer legt den finalen Preis fest
4. Artikel wird auf ausgewählten Plattformen gelistet; bei Verkauf auf einer Plattform automatisches Delisting auf allen anderen
5. Zentrales Dashboard: Übersicht aller Online-Artikel, plattformübergreifendes Bearbeiten/Löschen

Details je Feature: siehe `docs/MVP-SPEC.md`.

## MVP-Scope (v1)
**Enthalten:**
- Bild-Upload + KI-Attributerkennung (Claude Vision API)
- KI-generierte SEO-Titel + Beschreibungen
- Grober KI-Preisvorschlag beim Anlegen des Artikels (kein Live-Marktdatenabgleich, kein automatisches Repricing) – manueller Preis ist immer maßgeblich
- Artikel-Overview-Dashboard (CRUD, Status je Plattform)
- Crossposting/Auto-Delist: **eBay live** (offizielle REST-API, offener Dev-Zugang)
- **Vestiaire Collective**: offizieller Adapter vorbereitet; Aktivierung hängt von Seller-API-Freigabe/Mindestvolumen ab (siehe Plattform-Realität)
- Adapter-Interface für Vinted/Depop/Kleinanzeigen ist vorbereitet, aber **nicht aktiv**

**Bewusst NICHT in v1** (spätere Phasen):
- Vinted/Depop/Kleinanzeigen Live-Listing (kein offizieller API-Zugang – siehe Plattform-Realität)
- Smart Pricing / dynamische Repricing-Engine (Live-Comps, Sell-Through-Optimierung) – Phase 2, siehe `docs/MVP-SPEC.md`
- Shopify/eigener Webshop, Social Commerce
- Mobile Apps (iOS/Android)
- Team-/Rollenrechte, Konsignationsverwaltung
- Marketing-Automation (Offers to Likers, Bots, E-Mail-Marketing)
- Versandlabel-Integration, Buchhaltungs-Export

## Plattform-Realität (Grundlage für Architektur-Entscheidungen)
- **eBay**: offizielle REST-API, OAuth, Listing-Erstellung/-Löschung/Webhooks möglich, Dev-Zugang offen zugänglich → sauberer Adapter, direkt startbar.
- **Vestiaire Collective**: offizielle Seller-API für programmatisches Listing existiert, ist laut Drittanbieter-Dokumentation aber an Freigabe/Mindest-Volumen gebunden (Bulk-Feed ab ca. 200 Inseraten/Monat, volle API ab ca. 1.000/Monat). Adapter architektonisch vorbereiten, Freigabe-Status vor Implementierung mit Vestiaire klären.
- **Vinted, Depop, Kleinanzeigen**: keine offizielle Public-API für Listing-Erstellung. Marktübliche Tools (Vendoo, Crosslist u. Ä.) nutzen Browser-Automation, was gegen die ToS der Plattformen verstoßen kann (Risiko: Account-Sperrung). Deshalb in v1 nicht aktiv.

## Tech-Stack
- Frontend: Vue.Js (TypeScript) in folder "frontend"
- Backend: Java Spring Boot, REST API in folder "backend"
- Datenbank: PostgreSQL
- Docker files for in frontend, backend for local testing and root directory for deployment 
- Object Storage: S3-kompatibel (Original- + KI-bearbeitete Bilder)
- Queue/Worker: Redis + ActiveMQ (Bildverarbeitung, Publishing-Jobs, Status-Polling)
- KI: Anthropic API (Claude, Vision + Text) für Attributerkennung & SEO-Texte
- Deployment: noch offen (z. B. Vercel + Railway/Fly.io)

## Architektur – Kernkomponenten
- `image-service` – Upload, KI-Attributerkennung, Freistellen
- `content-service` – SEO-Titel/Beschreibung-Generierung + grober Preisvorschlag
- `platform-adapters/{ebay,vestiairecollective,vinted,depop,kleinanzeigen}` – gemeinsames Interface: `list()`, `update()`, `delete()`, `checkStatus()`
- `sync-service` – erkennt Verkäufe (Webhook bei eBay) und triggert Delisting auf den übrigen aktiven Plattformen
- `dashboard` – Artikel-Overview, plattformübergreifendes Edit/Delete

## Datenmodell (Kern-Entitäten)
- `Artikel`: id, title, description, category, brand, color, size, condition, price, priceSuggestionMin, priceSuggestionMax, status, createdAt
- `ArtikelBild`: id, artikelId, originalUrl, processedUrl, isPrimary
- `PlattformListing`: id, artikelId, plattform, externalId, status, listedAt, url
- `PlattformCredential`: verschlüsselte Zugangsdaten pro Plattform/User

## Konventionen
- TypeScript strict mode
- Tests: Vitest – mindestens für `platform-adapters` und `sync-service`
- Commits: Conventional Commits

## Siehe auch
- `spec/MVP-SPEC.md` – detaillierte Feature-Beschreibung mit Akzeptanzkriterien
