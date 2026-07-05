# Doubts — per-topic question log

One file per study topic, named `<NN>_<topic>_doubts.md` to match the file in `v2/`.

## How it works

1. **Capture** — as you study, add doubts here. Either edit by hand, or run `/add-doubt <topic> <question>` from Claude Code and Claude appends the entry.
2. **Refine study material** — when you've accumulated enough doubts, run `/update-files [topic]`. Claude reads the doubts file and rewrites the matching study md to address them at your level. Addressed doubts get marked `✅ addressed in study file (YYYY-MM-DD)`.
3. **Push** — `/push-doubts` stages `v2/doubts/`, commits with `docs(doubts): update <topic>`, and pushes to `origin/develop`.

## Doubt entry format

```markdown
## QN: <short question title>
**Asked:** <your original phrasing>
**Answer:** <concise but complete>
**Gotcha:** <optional — common pitfall, version difference, follow-up question>
```

Number questions sequentially within each file. Don't renumber when you mark items addressed — keep the original Q numbers stable so they're referenceable across sessions.

## Files

| # | File | Topic |
|:-:|------|-------|
| 01 | [01_concurrency_doubts.md](./01_concurrency_doubts.md) | Concurrency & threading |
| 02 | (not yet created) | Collections internals |
| 03 | (not yet created) | OOP & language |
| 04 | (not yet created) | Exception handling |
| 05 | (not yet created) | Strings & immutability |
| 06 | (not yet created) | Java 8+ features |
| 07 | (not yet created) | JVM internals |
| 08 | (not yet created) | Design patterns |
| 09 | (not yet created) | SOLID |
| 10 | (not yet created) | Testing |
| 11 | (not yet created) | Spring core & DI |
| 12 | (not yet created) | Spring Boot |
| 13 | (not yet created) | Spring REST |
| 14 | (not yet created) | Spring AOP & Data |
| 15 | (not yet created) | Kafka |
| 16 | (not yet created) | Bug taxonomy & debugging |
| 17 | (not yet created) | Debugging problems |
