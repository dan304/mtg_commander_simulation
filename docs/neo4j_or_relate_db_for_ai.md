# Entscheidung und Tasks für einen Graphdatenbank-Prototypen

## Entscheidung

Für den ersten Prototypen ist **Relate** die passendere Wahl: Das Backend ist eine Java-/Spring-Anwendung, und ein eingebetteter Graphspeicher vermeidet einen zusätzlichen Serverbetrieb. Anders als die ursprüngliche Skizze nahelegt, muss der Graph für spielübergreifende Historien nicht flüchtig sein: Relate kann einen dateibasierten Store verwenden. Die Java-Integration erfolgt allerdings über Relates Java-Client und eigene Spring-Konfiguration/Beans; Relate ist nicht Spring Data Neo4j und verwendet keine Spring-Data-Neo4j-Repositories.

Diese Entscheidung gilt ausdrücklich **nur für einen Prototypen mit einem schreibenden Backend-Prozess auf einem Rechner**. Relate hält den geöffneten Graphen im Speicher, erlaubt nur einen schreibenden Prozess pro persistentem Store und bietet keinen Clusterbetrieb. Deshalb muss der Prototyp mit repräsentativen Daten prüfen, ob Speicherbedarf, Schreiblast und Betriebsmodell passen. Wenn mehrere Backend-Instanzen denselben Graphen beschreiben müssen, horizontale Skalierung oder die etablierte Spring-Data-Integration erforderlich ist, sollte stattdessen Neo4j eingesetzt werden.

PostgreSQL/JPA bleibt unverändert bestehen und die fachliche Quelle der Wahrheit. Relate dient als persistente, aus den bestätigten Spieldaten abgeleitete Graphprojektion für Kontext- und Historienabfragen. Ein Ausfall oder eine beschädigte Graphprojektion darf keine bestätigten Spielstände oder PostgreSQL-Daten verändern; die Projektion muss wiederherstellbar sein. Beide Datenbanken teilen keine Transaktion.

**Voraussetzungen vor der Implementierung:** Die Relate-Dokumentation ist derzeit für Version 1.7.0 verifiziert. Die konkrete Artefaktversion, native Laufzeitunterstützung und das Verhalten unter der im Projekt verwendeten Java-Version 25 müssen im Prototypen tatsächlich geprüft werden. Der persistente Store ist mit einer für Spielhistorien geeigneten Durability-Einstellung zu betreiben; die dokumentierte Standardeinstellung `full` synchronisiert bestätigte Commits auf den Datenträger. Die aktuelle Einschränkung auf einen schreibenden Prozess bleibt davon unberührt.

Weiterführende Referenzen:
- [Relate: Java-Integration](https://relatedb.ai/docs/get-started/java/)
- [Relate: Einschränkungen](https://relatedb.ai/docs/reference/limitations/)
- [Relate: Durability-Modi](https://relatedb.ai/docs/guides/operate/durability-modes/)
- [Neo4j: Spring Data Neo4j](https://neo4j.com/docs/getting-started/languages-guides/java/spring-data-neo4j/)

## Umsetzungs-Tasks

### 1. Bestehende Datenflüsse und Prototyp-Umfang erfassen

- Die vorhandenen Modelle und Services für Spiel, Spielzug, Spieler, Deck, Karte, Zonen und Aktionen untersuchen.
- Den Ablauf einer Aktion vom Spieler-/KI-Wunsch über Regelvalidierung und Admin-Entscheidung bis zum bestätigten Spielzustand nachzeichnen.
- Feststellen, ob bestätigte und abgelehnte Aktionen bereits dauerhaft in PostgreSQL gespeichert werden und ob es ein transaktionales Event-/Outbox-Muster gibt.
- Den Prototyp auf einen durchgängigen Anwendungsfall begrenzen: bestätigte Aktionen und regelbedingt abgelehnte Versuche protokollieren, den Graphen über Neustarts behalten und daraus gefilterten KI-Kontext sowie zugelassene Historienabfragen liefern.
- Bestehende Spielregeln, KI-Schnittstellen und PostgreSQL-Entitäten nicht durch eine zweite fachliche Wahrheitsquelle ersetzen.

**Abnahmekriterien:** Der konkrete Event-Erzeugungspunkt, die bereits vorhandenen PostgreSQL-Daten und die Grenzen des ersten Prototyps sind dokumentiert. Es ist geklärt, welche Daten aktuell fehlen und ob eine PostgreSQL-Migration erforderlich ist.

### 2. Ereignis- und Datenschutzmodell festlegen

- Ein versionierbares, unveränderliches Ereignismodell festlegen. Mindestens enthalten sein sollen: stabile Event-ID, Spiel-ID, Akteur-/Spieler-ID, Deck-ID soweit bekannt, Zugnummer, Sequenz innerhalb des Zuges, Zeitpunkt, Aktionstyp, Quellkarten-ID, Ziel-IDs, Ergebnis (`allowed`/`denied`) und ein normalisierter Ablehnungsgrund.
- Aktionsdetails typisiert abbilden, zum Beispiel Anzahl gezogener Karten, gesuchter Kartentyp oder Token-Eigenschaften. Keine beliebig großen Freitext- oder Kartenregeltexte in jedes Ereignis kopieren.
- Karten über stabile IDs referenzieren. Wiederverwendbare Kartenmetadaten bei Bedarf einmalig als Knoten aufnehmen; Regeltext nur dann speichern, wenn ein konkreter Prototyp-Test seine Notwendigkeit belegt.
- Sichtbarkeit und Besitzerbezug ausdrücklich modellieren: öffentliche abgeschlossene Partien, private laufende Partie und private Informationen wie Handkarten dürfen nicht gleich behandelt werden.
- Nur erforderliche Ablehnungsinformationen speichern. Keine Prompts, Chain-of-Thought, Secrets oder unnötigen privaten Gegnerinformationen in die Historie übernehmen. Wiederholte ungültige Versuche dürfen nicht unbegrenzt Daten erzeugen; dafür Begrenzung oder Deduplizierung festlegen.
- Aufbewahrungs- und Löschregeln für Partiehistorien, Spieler-/Deckbezug und personenbezogene Daten festhalten.

**Abnahmekriterien:** Für jeden gespeicherten Feldtyp ist Zweck, Herkunft und Sichtbarkeit nachvollziehbar. Ein Testfall zeigt, dass eine private Handkarteninformation nicht als öffentliche Historie ausgegeben wird.

### 3. PostgreSQL als Quelle der Wahrheit und Synchronisierung definieren

- Bestätigte Spielereignisse zuerst über den bestehenden PostgreSQL-Transaktionspfad sichern. Nur bereits fachlich entschiedene Aktionen in den Graphen projizieren; Ablehnungen ebenfalls erst nach der maßgeblichen Regelentscheidung protokollieren.
- Keine verteilte Transaktion zwischen PostgreSQL und Relate voraussetzen. Graph-Schreibfehler explizit melden und so behandeln, dass ein Spiel nicht fälschlich als vollständig synchronisiert gilt.
- Ein vorhandenes Outbox-/Retry-Muster wiederverwenden. Falls es keines gibt, eine minimale, transaktionale PostgreSQL-Outbox für die Graphprojektion ergänzen, damit nach einem Prozessabbruch bestätigte Ereignisse erneut projiziert werden können.
- Projektion idempotent implementieren: dieselbe Event-ID darf nach Retry keinen zweiten Move und keine doppelten Beziehungen erzeugen.
- Einen begrenzten Wiederaufbau-/Reconciliation-Pfad definieren, der die Graphprojektion aus den kanonischen PostgreSQL-Ereignissen neu erstellt oder Abweichungen erkennt.

**Abnahmekriterien:** Ein absichtlich fehlgeschlagener Graph-Write verliert kein bestätigtes PostgreSQL-Ereignis. Ein Retry stellt den Graphen her, ohne Duplikate zu erzeugen. Fehler werden nicht still verschluckt.

### 4. Graphschema und Abfragen entwerfen

- Ein kleines, für die ersten Abfragen ausreichendes Schema definieren, zum Beispiel `Game`, `Player`, `Deck`, `Turn`, `Move` und `Card`.
- Beziehungen konsistent benennen, zum Beispiel `HAS_TURN`, `HAS_MOVE`, `MADE`, `USES_CARD` und `TARGETS`; die Ereignisreihenfolge über eine stabile Sequenz oder `PREVIOUS` eindeutig rekonstruierbar machen.
- Stabile PostgreSQL-IDs als Graph-IDs verwenden und passende Eindeutigkeitsbedingungen/Constraints festlegen.
- Zugnummer, Eventsequenz, Aktionstyp, Ergebnis, Deck-/Kartenreferenz und normalisierten Ablehnungsgrund als gezielte Eigenschaften modellieren. Hochvariable oder nicht benötigte Felder nicht ungeprüft vervielfachen.
- Die ersten parametrisierten Abfragen festlegen: Aktionen eines Spielers/Decks, erlaubte und abgelehnte Aktionen, Ablehnungsgründe, relevante Karten-/Zielkombinationen sowie ein kompakter Kontext für den nächsten KI-Zug.
- Cypher-Abfragen im Anwendungscode kontrolliert halten. Keine vom Sprachmodell frei erzeugten Schreibabfragen oder ungeprüften Cypher-Strings aus Nutzereingaben ausführen.

**Abnahmekriterien:** Mit einer kleinen Beispielsitzung lassen sich Ereignisse in korrekter Reihenfolge wiedergeben und die festgelegten KI-Kontextabfragen liefern überprüfbare Resultate.

### 5. Relate unabhängig von JPA in Spring integrieren

- Die geprüfte Relate-Version als Backend-Abhängigkeit ergänzen und unter Java 25 auf Windows sowie der vorgesehenen Zielplattform starten. Native-Bibliothek, Packaging und gegebenenfalls erforderliche Java-Startoptionen verifizieren.
- Eine eigene Spring-Konfiguration für den Relate-Store und dessen Java-Client erstellen. Relate-Lifecycle und -Fehlerbehandlung explizit verwalten; offene Datenbank-/Connection-Ressourcen beim Herunterfahren schließen.
- Den Store-Pfad extern konfigurierbar machen. Keine Datenbankdatei ins Repository schreiben; für Tests einen temporären Pfad und für lokale/produktive Umgebungen einen persistierenden, gesicherten Pfad verwenden.
- Den persistenten Store nicht pro Spiel neu erzeugen. Sicherstellen, dass abgeschlossene Partien nach einem Backend-Neustart weiterhin abfragbar sind.
- JPA, PostgreSQL-DataSource, EntityManager und bestehende Transaktionen unberührt lassen. Relate benötigt eine eigene Konfiguration, ist aber keine Spring-Data-Neo4j-Konfiguration.
- Die Einzel-Schreiber-Beschränkung bei der Deployment-Konfiguration kenntlich machen und verhindern, dass mehrere Backend-Instanzen denselben persistenten Store schreibend öffnen.

**Abnahmekriterien:** Anwendung und Tests starten mit Relate, PostgreSQL/JPA funktionieren weiterhin unabhängig, und eine geschriebene Testpartie ist nach Schließen und erneutem Öffnen des Stores vorhanden.

### 6. Projektions- und Kontextservices implementieren

- Einen klar abgegrenzten Service für PostgreSQL-Ereignisse → Graphprojektion erstellen; Mapping und Cypher-Schreiboperationen nicht in Spielregeln, Controller oder KI-Prompt-Code verteilen.
- Einen separaten Read-Service erstellen, der nur die für einen KI-Zug benötigten, kompakten und typisierten Daten liefert.
- Historische Spiele nach Relevanz filtern können, mindestens nach Spieler-/Deckbezug, Karten/Aktionen und Partieabschluss; irrelevante Daten vor dem Prompt-Aufbau begrenzen.
- Ergebnisse deterministisch und in einer stabilen Reihenfolge formatieren. Prompt-Größenlimits berücksichtigen und nicht den vollständigen Graphen oder ganze Kartentexte ungefiltert an das Modell senden.
- Fehler, fehlende Projektionen und Retry-Zustände explizit an die aufrufende Anwendung melden; keine scheinbar erfolgreiche leere Antwort als stillen Ersatz verwenden.

**Abnahmekriterien:** Für eine bekannte Spielsituation liefert der Service reproduzierbaren Kontext aus erlaubten Historien; bei fehlender oder fehlerhafter Projektion ist der Fehler erkennbar.

### 7. Zugriffsschutz gegen Informationslecks durchsetzen

- Autorisierung in einem anwendungsseitigen Service vor jeder Graphabfrage durchsetzen; die Graphdatenbank allein ist keine Zugriffskontrolle.
- Bei einer laufenden Partie nur die eigenen zulässigen Aktionen und den für diesen Spieler freigegebenen Zustand einbeziehen. Verdeckte Zonen und private Gegnerinformationen müssen ausgeschlossen sein.
- Abgeschlossene Partien nur entsprechend der festgelegten Sichtbarkeit und Spielerberechtigung freigeben. Deck- und Spielerhistorien nicht allein aufgrund einer erratbaren ID zugänglich machen.
- Für Historien-API und KI-Kontext denselben zentralen Filter verwenden und mit adversarialen Testfällen prüfen, dass alternative Abfragepfade ihn nicht umgehen.

**Abnahmekriterien:** Ein Spieler kann keine gegnerischen Handkarten, privaten laufenden Aktionen oder nicht freigegebenen Partien über Kontextservice oder Historienabfrage abrufen.

### 8. Tests, Betriebsverhalten und Entscheidungspunkt absichern

- Unit-Tests für Event-Mapping, erlaubte/abgelehnte Ergebnisse, Reihenfolge und Idempotenz hinzufügen.
- Integrationstests mit isoliertem Relate-Store für Schreiben, parametrisiertes Lesen, Schließen/Wiederöffnen und Wiederherstellung aus der PostgreSQL-Quelle erstellen.
- Datenschutztests für eigene laufende Partie, gegnerische private Daten und freigegebene abgeschlossene Historie ergänzen.
- Einen Fehlerfall testen, in dem Relate nicht verfügbar oder der Schreibvorgang fehlgeschlagen ist; PostgreSQL-Daten müssen erhalten bleiben und der Retry-Pfad muss funktionieren.
- Mit repräsentativer Anzahl von Partien/Karten Speicherbedarf, Start-/Ladezeit, Schreibverhalten und Abfragezeit messen. Grenzwerte vorab festlegen und dokumentieren; keine pauschale Performance-Annahme aus dem Embedded-Modell ableiten.
- Backup/Restore des persistenten Stores und das Wiederaufbauen aus PostgreSQL-Ereignissen praktisch verifizieren.
- Nach den Messungen die Wahl neu bewerten: Bei relevantem Mehrprozess-/Clusterbedarf, zu großem In-Memory-Fußabdruck oder nicht tragbarer Wiederherstellung auf Neo4j wechseln. Neo4j bedeutet dann einen eigenen Serverbetrieb und separat konfigurierte Spring-Data-Neo4j-Integration.

**Abnahmekriterien:** Die gezielten Tests bestehen; Synchronisations- und Datenschutzfehler sind abgedeckt; Messwerte, Grenzen sowie die Entscheidung „Relate fortführen“ oder „Neo4j einsetzen“ sind festgehalten.

---

## Ursprüngliche Gedanken (unverändert)

Contemplating using a second database, a graph based one, to record chains of moves (cards played and actions taken) during each game

Intention of the developer:
Such a database serves to help AI quickly form opinions and make decisions relating to the current state of the game, based on previous moves.
If such decision graphss / histories can be persisted over the course of multiple games,  the AI players might learn new patterns and become better players.
Also it is a great way to teach them which actions will likely be denied by the admin because they have not been allowed in combination with certain cards or targets
(e.g. casting a destruction spell on an indestructible creature; trying to play an 8 mana spell with only 4 mana; attempts to repeatedly spam multiple "draw card" requests after player  a single draw card to cheat for an extra advantage etc. )  , that way less time is wasted on illegal moves.

Postgres DB can still continue to exist. 


History of events could contain a lot of information "Card name", "card id", "card text" ( is that too much?) "target card" , "turn number (turn this has been played on)" , as well as "actions" ("draw", "scry", "explore", "create_token", "surveil", "search in deck" , "destroy", "exile", "see opponent hand", "discard opponent card") which of course then includes "number of the action" (e.g. draw 3 cards, explore 4, search in deck for 2, create 2/2 lifelink soldier token)  , and if a played card or  action was requested by the player towards the admin and the admin denied it also a field "status" ("allowed" or "denied") as well as a reason text string where there might be info why it was disallowed. Maybe such a decision /card move history could be linked to that players deck id , so an AI can quickly realize which of these history graphs  are more applicable to their own, current deck

But I, as a human, do not know how much of this information is practical to put into a graph based db like Relate or Neo4j . 
Worst case, do we have to only limit ourselves to the names of cards played?
Do we   have to dumb some of that down, leave some information out? 
The players should be able to look into these decision history chains of previous games no matter what, and only into the history chain of their own plays for their current ongoing game (-> prevents cheating through reading private move information of opponents) .

The database should be attached to its own spring data config, and not ever take the place of the existing postgres sql


Relate vs. Neo4j for Your AI Agent
ASPECT	NEO4J (SERVER)	RELATE (EMBEDDED)
Deployment	Separate server process	In-process library, no server
Persistence	Full ACID database	Optional: :memory:, directory, or .rl file
Java support	Spring Data Neo4j (mature)	ai.relatedb:relate Maven artifact, Java 17+
Startup	Seconds to minutes	Milliseconds
Cypher support	Full	100% openCypher, 97%+ GQL compliant
Agent-native features	None built-in	MCP server, retryable errors, context window caps
Your use case	Overkill for read-only AI context	Perfect: ephemeral graph rebuilt per game session
Why Relate Fits Your Architecture
Your AI agent workflow would be:

Game state lives in JPA (source of truth)
On each AI turn, build a Relate graph from current game state (players, cards, zones, attachments)
Run Cypher queries to extract rich context (threats, synergies, move history)
Serialize results to text → feed into Ollama prompt
Parse LLM response → execute via AiLeaseService
Discard the graph (or persist to .rl for replay/analysis)
Relate's in-memory mode means:

Zero infrastructure overhead
Graph is rebuilt fresh each session from JPA data
No sync complexity — it's a derived view, not a second database
Java Integration Example
<dependency>
  <groupId>ai.relatedb</groupId>
  <artifactId>relate</artifactId>
  <version>1.6.0</version>
</dependency>
@Service
public class GraphContextService {
    
    public String buildAiContext(GameSession game) {
        try (Database db = Database.open(":memory:");
             Database.Connection conn = db.connect()) {
            
            // Mirror game state into graph
            syncGameToGraph(conn, game);
            
            // Query for AI context
            var threats = conn.query("""
                MATCH (p:Player)-[:CONTROLS]->(c:Card)
                WHERE c.zone = 'BATTLEFIELD' AND c.tapped = false
                RETURN p.name AS player, collect(c.name) AS threats
                """);
            
            return formatForPrompt(threats);
        }
    }
}
Verdict
Yes — Relate is an excellent option. It's purpose-built for exactly this pattern: ephemeral graph context for AI agents, embedded in your Java app, no server to manage. The fact that it's Apache 2.0 licensed and has a Java client makes it a low-risk addition.

The only trade-off: you lose persistence across restarts unless you use .rl file mode. But since your game state is already in JPA, rebuilding the graph on startup is trivial.