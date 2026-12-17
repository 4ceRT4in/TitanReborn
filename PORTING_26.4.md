# Titan Reborn: Port von Minecraft 1.21.1 auf 26.4

## Ausgangszustand und Sicherung

- Stand: 2026-12-17, Branch `4ceRT4in/26.4`, Commit `606109aad596625a667b2ef7b5b5abe120dc2645`.
- `git status --porcelain=v1` war vor der ersten Änderung leer. Es gab keine vorhandene `PORTING_26.4.md` und keine `AGENTS.md` im Projekt oder seinen übergeordneten Verzeichnissen.
- Vollständiges, mit `git bundle verify` geprüftes Git-Bundle: `C:\Users\Justi\.codex\backups\TitanReborn-606109a-2026-12-17.bundle`.
- Projekt: ein Gradle-Modul, 260 Java-Dateien, Ressourcen unter `src/main/resources`; Mod-ID `titanfabric`. `run` und `build` sind vorhandene lokale Verzeichnisse und werden nicht als Testwelten wiederverwendet.
- Ausgangsversionen: Minecraft 1.21.1, Yarn 1.21.1+build.3, Loom 1.11-SNAPSHOT, Fabric Loader 0.18.4, Fabric API 0.116.7+1.21.1, CCA 6.1.2, EMI 1.1.22+1.21.1, Gradle 9.2.1. Java im aktuellen Terminal: 21; `build.gradle` setzt Java-Release 17, Mod-Metadaten verlangen 21.

## Ziel und verbindlicher Umfang

Exakt Minecraft Java Edition 26.4 mit Fabric. Sämtliche bestehenden IDs, Übersetzungs- und Konfigurationsschlüssel, Datenformate, Spielmechaniken, Berechnungen, Standardwerte, Bedienung, Darstellung und Sounds bleiben erhalten. Nur erforderliche Anpassungen an APIs, Mappings, Build, Metadaten und Ressourcen. Keine stillschweigende Einschränkung von Features oder Datenkompatibilität. Laufzeittests ausschließlich in getrennten Testinstallationen und Testwelten bzw. Kopien.

## Feature-Bestand und Prüfliste

Die README beschreibt folgende Funktionen; Code, Ressourcen und Mixins müssen im jeweiligen Schritt zusätzlich abgeglichen werden. Prüfstatus aller Einträge: **noch nicht geprüft**.

- Materialien, Erze, Weltgenerierung, Rezepte und Ausrüstung: Citrin (Schutz vor negativen Effekten; Giftwaffen), Ember (Feuer-/Lavaschutz; Entzünden), Titan (zusätzliche Herzen; unzerstörbare Ausrüstung), Diamond-/Netherite-Varianten und Materialwerte.
- Kampf: Schwerter, Greatswords mit eigenem Cooldown und kritischem Schaden, Speere mit Distanzschaden, Multi-Bows, Titan-Bow, Titan-Crossbow, Effektpfeile, Essenzen und Waffen-Effektchancen.
- Schutz und Status: Rüstungsplattierungen, Schilde, Citrin-Star, Flint and Ember/Soul Fire, Diamond Apples und zusätzliche Herzen, Immunity, Indestructibility, Frostburn, Recovery, Safe Falling und weitere Effekte.
- Funktionsblöcke und Gegenstände: Citrin-/Ember-Barrel-Bombs, Diamond Furnace, Netherite Anvil, Parachute, Backpacks in drei Größen, Potion Bundle und Verknüpfung zur Crossbow.
- Inventar und Bedienung: Save Inventory einschließlich Scoreboard-Team-Inventar, Vorschau von Backpack und Potion Bundle, Quick Select mit Taste G, GUIs, HUD, Tooltips und Synchronisierung.
- Spielregeln: `LegacyFoodRegeneration`, `LegacyCombat`, `GreatswordCooldown`, `DoInfiniteSoulFireBurning`, `ElytraBoosting`, `LegacyAbsorption`, `FullInventoryPotionBagSearch` mit bisherigen Standardwerten.
- Vanilla-Anpassungen: Diamond-Krits und -Rüstung, Netherite-Schwert/-Rüstung, Soul-Fire-Resistenz, Weakness IV, Netherite-Rezepte, Axtschaden, Sofort-Schilde und Deaktivierung durch Krits, Snowball-Knockback, übermächtige Verzauberungen, Sharpness-Wert, Ausschluss von Fire Aspect/Flame (konfigurierbar), Elytra/Sattel/Pferderüstung-Rezepte, stapelbare Tränke, Brewing, Strength/Weakness/Resistance und Kollision.
- Darstellung und Integration: Rüstungstrims, Modelle, Texturen, Sounds, Partikel, Animationen, Client-Renderer, Sprachdateien, EMI-Kompatibilität, Fabric-Datagen und Befehle soweit implementiert.
- Persistenz und Konfiguration: CCA-Komponenten für globale/Team-/Entitätsinventare, Frostburn, Diamond Absorption und Recovery Buffer; Item-Daten für Backpack, Potion Bundle, Effekte und Ausrüstung; `TitanConfig` und zugehörige Schlüssel/Formate.
- Technische Querschnittsprüfung: alle 48 Common- und 20 Client-Mixins einschließlich Zielmethoden/Injection Points, Access Widener, Client-/Server-Trennung, Networking, Registries, Datenkomponenten und Datapacks.

## Arbeitsschritte und Abschlusskriterien

| Schritt | Status | Abschlusskriterium |
| --- | --- | --- |
| 1. Bestandsaufnahme und Sicherung | geprüft | Git-Bundle geprüft, Feature- und Abhängigkeitsinventar gegen Code abgeglichen, Ausgangsbuild protokolliert |
| 2. Zielversionen und Abhängigkeiten | offen | Java, Gradle, Loom, Loader, Fabric API, CCA und EMI für 26.4 aus Quellen verifiziert; Datenrisiken geklärt |
| 3. Build und Namensmigration | in Arbeit | Build-Konfiguration auf 26.4, Mojang-Namen/unobfuskiertes Spiel und passende Java-Version umgestellt; Quellen wieder kompilierbar |
| 4. Code, Mixins und Ressourcen | offen | Alle betroffenen APIs gezielt portiert, Mixins gegen Zielcode geprüft, Daten-/Ressourcenformate angepasst |
| 5. Release-Build | offen | Sauberer vollständiger Build erfolgreich; installierbare JAR und Inhalt geprüft |
| 6. Laufzeit | offen | Separater Client bis Menü und Testwelt, dedizierter Server bis bereit, Verbindung und Release-JAR geprüft; Logs ausgewertet |
| 7. Feature-Regression | offen | Obige Prüfliste mit Code-, Automatik- oder Spielnachweis und offenen Grenzen abgearbeitet |

## Ermittelte Kompatibilitätsänderungen und Quellen

- [Fabric 26.4](https://fabricmc.net/2026/12/08/264.html): Loom 1.19, Gradle 9.8.0, Fabric Loader 0.20.1 zum Veröffentlichungszeitpunkt; entfernte Fabric-APIs unter anderem für Renderer-Registrierung.
- [Fabric 26.1](https://fabricmc.net/2026/03/14/261.html) und [Mapping-Migration](https://docs.fabricmc.net/develop/porting/mappings/): Seit 26.1 ist Minecraft unobfuskiert; Yarn/Intermediary und das alte Remapping-Loom sind für den Zielbuild nicht passend. Maven-/Plugin-Konfiguration und 260 Java-Dateien mit Yarn-Namen sind betroffen.
- [CCA Maven](https://maven.ladysnake.org/releases/org/ladysnake/cardinal-components-api/cardinal-components-base/maven-metadata.xml): 8.2.0 vom 2026-12-09 ist inzwischen veröffentlicht. Sein `fabric.mod.json` gibt Minecraft `>=26.1-` an. Entity- und Scoreboard-Module 8.2.0 sind im Maven erreichbar. Datenkompatibilität muss noch geprüft werden.
- [Fabric API Release](https://github.com/FabricMC/fabric-api/releases): 0.169.3+26.4 ist offiziell veröffentlicht; [CurseForge](https://www.curseforge.com/minecraft/mc-mods/fabric-api/files/10273003/additional-files) listet inzwischen 0.169.4+26.4. Dessen Fabric-Maven-POM ist erreichbar; diese Version wurde für den Zwischenstand gewählt.
- [Fabric 26.1](https://fabricmc.net/2026/03/14/261.html) nennt Java 25 mindestens für die Gradle-JVM. Temurin Java 25 wurde separat bereitgestellt und für die 26.4-Compilerläufe verwendet.
- Die [Modrinth-Versionen von EMI](https://modrinth.com/mod/emi) und das Terraformers-Maven-Repository zeigen bisher keinen 26.4-Build. Der Nutzer hat entschieden, EMI bis zu einem offiziellen 26.4-Release auszulassen.

## Fragen und Entscheidungen

- Nutzerentscheidung: EMI-Port zunächst auslassen; sobald EMI einen 26.4-Release-Build hat, die EMI-Funktionen portieren. Die neun EMI-Rezeptansichten sind damit bewusst offen und gelten nicht als geprüft oder erhalten im 26.4-Zwischenstand. Kernportierung geht weiter. Die versehentlich mitmigrierten EMI-Quelldateien und der EMI-Mixin wurden auf den unveränderten Ausgangsstand zurückgesetzt; vorläufig sind sie vom Build ausgeschlossen und der EMI-Entrypoint sowie EMI-Mixin aus der Mod-Metadatenkonfiguration genommen.
- Keine Annahme einer Zustimmung zu Datenmigration oder funktionalen Einschränkungen.

## Prüfprotokoll, Probleme und Fortsetzung

- Ausgangsbuild `./gradlew.bat build --offline`: **erfolgreich**, 2026-12-17, 8 Tasks (1 ausgeführt, 7 aktuell), keine Testquellen. Gradle meldet veraltete Features für Gradle 10.
- `./gradlew.bat migrateMappings --mappings "net.minecraft:mappings:1.21.1" --output "C:/Users/Justi/.codex/porting/TitanReborn-remappedSrc"`: **erfolgreich**; 260 Java-Dateien im separaten Ausgabeordner. Der automatische Lauf hat nicht alle Mixin-Target-Strings migriert; diese erfordern Einzelprüfung.
- Die 260 migrierten Dateien wurden in `src/main/java` übernommen, anschließend die 1.21.1-Build-Mappings vorübergehend auf `loom.officialMojangMappings()` gesetzt. Der anschließende Vergleichsbuild ist im nächsten Eintrag dokumentiert; Mixins und Access Widener müssen gesondert geprüft werden.
- 1.21.1-Mojang-Vergleichsbuild **abgebrochen**, nachdem Loom 1.11.8 beim Remapping der CCA-Quell-JAR `javax.annotation.Nullable` nicht auflösen konnte und eine `NullPointerException` meldete. Log: `C:\Users\Justi\.codex\porting\mojmap-1.21.1-build.log`. Das ist ein Werkzeugfehler vor der Codekompilierung; kein Nachweis für Quellcodefehler oder Erfolg.
- Temurin JDK 25.0.5.1+2 aus offizieller Adoptium-API heruntergeladen, SHA-256 gegen API-Prüfsumme verifiziert und unter `C:\Users\Justi\.codex\porting\jdk25` entpackt.
- 26.4-Build-Konfiguration auf Gradle 9.8.0, Loom 1.19.7, Loader 0.20.1, Fabric API 0.169.4+26.4 und CCA 8.2.0 geändert.
- Erster 26.4-`compileJava`-Lauf **fehlgeschlagen** vor der Kompilierung: Access Widener erwartete `official`, enthielt aber `named`. Die vorhandenen Zielnamen wurden gegen `minecraft-merged.jar` 26.4 mit `jar`/`javap` geprüft und die verbliebenen Einträge auf `official` und Zielnamen umgestellt. Entfernte RecipeBook-Felder `parentWidth`, `parentHeight`, `narrow`, `open` haben im Zielcode keine direkte Entsprechung und benötigen eine Codeanpassung.
- Zweiter 26.4-`compileJava`-Lauf **fehlgeschlagen** mit mindestens 100 Fehlern (Compilerbegrenzung). Nach Anhebung der Diagnosegrenze und Migration von 20 verbliebenen Yarn-Wildcard-Importen: **1.796 Compilerfehler**. Nach gezielter Umbenennung von `ResourceLocation` zu `Identifier` und Verschiebung von `GameRules` in das 26.4-Paket: **1.626 Compilerfehler**. Logs: `C:\Users\Justi\.codex\porting\compile-26.4-2.log`, `compile-26.4-3.log`, `compile-26.4-4.log`. Die Diagnoseoption wurde anschließend aus dem Buildskript entfernt.
- Fehler verteilen sich auf Mixins, Items, Registrierungen, Screens, Entities, Datagen, Rezepte und Rendering. Häufig fehlende Typen sind `GuiGraphics` (98 Meldungen), `RenderType` (90), `Tier` (54), `SwordItem` (50) und `ArmorItem` (44). Der 26.4-Render- und Item-Code benötigt verhaltensgleiche, gezielte Anpassungen; eine bloße Typ-Umbenennung ist dort nicht ausreichend.
- Bisher keine 26.4-Build-, Start- oder Funktionstests. Kein Feature ist als geprüft markiert.
- Bekannte Hürden: sehr große Yarn-zu-Mojang- und 26.4-API-Migration; CCA-Datenkompatibilität ungeprüft; EMI-Integration bewusst ausgesetzt; 68 Mixins benötigen einzeln Zielcodeprüfung.
- Zuletzt verifiziert: sauberer Ausgangsbuild, gültiges Backup-Bundle, erfolgreicher automatischer Migrationslauf, geprüftes Java 25 und funktionsfähige 26.4-Gradle-Konfiguration bis zur Java-Kompilierung. Noch ungeprüfte Änderungen: migrierte Java-Quellen, Access Widener und 26.4-Metadaten. Weder Release-Build noch Start wurden erreicht.
- Nächster sicherer Schritt: Fehlergruppen anhand `compile-26.4-4.log` nach Abhängigkeiten bearbeiten, beginnend mit Registrierungen/Items und CCA, danach Screens, Rendering, Datagen und sämtliche Mixins gegen den 26.4-Zielcode prüfen. Anschließend wieder kompilieren und die späteren Testschritte durchführen. EMI bleibt nach Nutzerentscheidung offen.
