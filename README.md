# HelpDesk AI (Ollama + LangChain4j + Spring Boot)
Demo didattica: triage automatico con RAG e chat realtime.

## Requisiti
- Java 21
- Maven 3.9+
- Ollama (https://ollama.com/download)

## Setup Ollama (solo la prima volta)
```
ollama pull llama3.1:8b
ollama pull nomic-embed-text
```
Assicurati che il servizio risponda su http://localhost:11434

## Avvio
```
mvn spring-boot:run
# apri http://localhost:8080
```

## Utenti demo
- Utente: `alice` / `password`
- Operatori: `op_it`, `op_hr`, `op_fin`, `op_fac` (password: `password`)

## Workflow di prova
1) Login come **alice** → Chat → crea ticket (es: "Non riesco ad accedere a Outlook").
2) In altra finestra login come **op_it** → Operator → vedi ticket, apri chat e rispondi.
3) Chiudi il ticket dal pannello operatore.

Casi extra:
- "Vorrei info su rimborso spese" → FINANCE
- "Badge non funziona all'ingresso" → FACILITIES
- "Mi serve copia busta paga" → HR

## Note
- I documenti usati dal RAG sono nella cartella `kb/` (lettura all'avvio).
- Store embeddings InMemory (solo demo).
