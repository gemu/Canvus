# MVP-Spec: ResellHub v1

Referenziert von `CLAUDE.md`. Diese Datei beschreibt die fünf Kernfunktionen im Detail.

## 1. Bilder-Auswertung → Artikel erstellen

**Ablauf:**
1. Nutzer lädt 1–n Bilder eines Artikels hoch
2. `image-service` schickt Bilder an Claude Vision API
3. KI extrahiert: Kategorie, Marke, Farbe, Material, Zustand, ungefähre Maße
4. Artikel-Entwurf (Status `draft`) wird mit diesen Attributen angelegt
5. Nutzer sieht Entwurf im Dashboard und kann Attribute vor Veröffentlichung korrigieren

**Akzeptanzkriterien:**
- Upload akzeptiert mehrere Bilder gleichzeitig, ein Bild wird als `isPrimary` markiert
- Erkannte Attribute sind einzeln editierbar, bevor der Artikel veröffentlicht wird
- Fehlerfall (KI erkennt nichts Verwertbares): Artikel wird trotzdem angelegt, mit leeren Feldern zur manuellen Eingabe

## 2. SEO-optimierte Titel & Beschreibungen

**Ablauf:**
1. Basierend auf den Attributen aus Feature 1 generiert `content-service` einen Titel und eine Beschreibung
2. Beides ist vor Veröffentlichung editierbar
3. Titel berücksichtigt gängige Reseller-Suchmuster (Marke + Kategorie + Zustand + Besonderheiten)

**Akzeptanzkriterien:**
- Titel hält plattformübliche Zeichenlimits ein (Referenzwert: eBay-Titel max. 80 Zeichen)
- Beschreibung enthält strukturiert: Zustand, Maße, Material, Versandhinweis-Platzhalter
- Regeneration einzeln für Titel oder Beschreibung möglich, ohne Attribute neu zu erfassen

## 3. Preisbildung (Basis, kein Smart Pricing)

**Ablauf:**
1. Nach Attributerkennung (Feature 1) schlägt `content-service` eine grobe Preisspanne vor – Basis: Kategorie, Marke, Zustand, ggf. allgemeines KI-Wissen zu Wiederverkaufswerten. **Kein** Abgleich mit aktuellen Live-Marktdaten/Sold-Comps.
2. Preisspanne wird als `priceSuggestionMin`/`priceSuggestionMax` am Artikel gespeichert und im Dashboard angezeigt
3. Nutzer setzt den tatsächlichen Verkaufspreis (`price`) manuell – Vorschlag ist reine Orientierung, keine Automatik
4. Preis ist jederzeit über das Dashboard änderbar; Änderung aktualisiert alle aktiven Plattform-Listings (siehe Feature 5)

**Akzeptanzkriterien:**
- Preisvorschlag wird klar als "Orientierung, kein Marktdaten-Livewert" gekennzeichnet, um falsche Erwartungen zu vermeiden
- Artikel kann auch ohne Preisvorschlag veröffentlicht werden (z. B. wenn KI keine sinnvolle Spanne liefern kann)
- Kein automatisches Reprice-Verhalten – jede Preisänderung ist eine bewusste Nutzeraktion

**Bewusst offen für v1 (Phase 2 – "echtes" Smart Pricing):**
- Abgleich mit tatsächlichen Sold-Comps/Live-Marktdaten je Plattform
- Dynamisches Repricing zur Optimierung von Marge vs. Verkaufsgeschwindigkeit
- Automatische Preisanpassung nach Liegezeit

## 4. Crosslisting & Auto-Delist

**Ablauf (v1, eBay live; Vestiaire Collective vorbereitet):**
1. Nutzer wählt Artikel + Zielplattform(en) aus den aktiven Adaptern
2. `platform-adapters/ebay` erstellt das Listing über die offizielle API
3. `PlattformListing`-Eintrag wird mit `externalId` und Status `active` angelegt
4. Bei Verkauf (eBay-Webhook) setzt `sync-service` den Artikel auf `sold` und triggert Delisting auf allen anderen aktiven Plattform-Listings des Artikels

**Adapter-Interface (für alle Plattformen einheitlich, auch inaktive):**
```
list(artikel): Promise<PlattformListing>
update(listingId, changes): Promise<void>
delete(listingId): Promise<void>
checkStatus(listingId): Promise<'active' | 'sold' | 'error'>
```

**Akzeptanzkriterien:**
- Adapter-Interface ist plattformunabhängig; ein neuer Adapter (z. B. Vinted später) muss ohne Änderungen an `sync-service` oder Dashboard andockbar sein
- Fehler beim Delisting auf einer Plattform blockieren nicht das Delisting auf den anderen (kein Single Point of Failure)
- Jeder Delist-Vorgang wird protokolliert (welcher Artikel, welche Plattform, wann, Ergebnis)

**Bewusst offen für v1:**
- Vestiaire-Collective-Adapter ist gegen die offizielle Seller-API implementierbar, geht aber erst live, sobald Seller-Freigabe/Mindestvolumen geklärt ist – bis dahin ebenfalls Stub
- Vinted-, Depop- und Kleinanzeigen-Adapter bleiben Stubs (Interface implementiert, wirft `NotImplementedError`), bis eine Entscheidung zu Browser-Automation getroffen ist

## 5. Artikel-Overview

**Ablauf:**
1. Dashboard zeigt alle Artikel mit Status `active`/`sold`/`draft`, je Artikel eine Liste der Plattform-Listings mit Status
2. Bearbeiten (Titel, Beschreibung, Preis) über das Dashboard aktualisiert alle aktiven Plattform-Listings via Adapter `update()`
3. Löschen über das Dashboard entfernt den Artikel auf allen aktiven Plattformen via Adapter `delete()`

**Akzeptanzkriterien:**
- Übersicht filterbar nach Status und Plattform
- Bearbeitung zeigt an, wenn ein `update()` auf einer Plattform fehlschlägt (nicht stillschweigend ignorieren)
- Löschen erfordert Bestätigung (destruktive Aktion)
