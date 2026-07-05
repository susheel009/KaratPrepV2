# Kafka Panic Sheet (1 page)

> Insurance if the interviewer surprises you with Kafka. Buzzword-level defenses.
> v3 doc does NOT list Kafka. Odds low; be ready anyway.

---

## Elevator pitch (10 sec)

*"Kafka is a distributed, partitioned, replicated commit log. It's used as a durable messaging backbone and event-streaming platform. Producers write to topics; consumers read from partitions; brokers store the log."*

---

## Core vocabulary

- **Topic** — named category of records. Analogy: a database table.
- **Partition** — a topic is split into N ordered append-only logs. Each partition is a single ordered sequence.
- **Offset** — position of a record within a partition. Monotonic, per-partition.
- **Broker** — a Kafka server. Cluster is 3+ brokers.
- **Producer** — writes records into a topic (picks partition via key hash or round-robin).
- **Consumer** — reads records from partitions. Tracks its own offsets.
- **Consumer group** — set of consumers sharing partition assignments. Kafka guarantees each partition is consumed by AT MOST ONE consumer in a group.
- **Replication factor** — number of copies of each partition across brokers.
- **Leader / follower** — one broker leads a partition; others replicate it. Reads and writes go through the leader.
- **ISR (In-Sync Replicas)** — followers caught up to the leader.

---

## Ordering guarantees

- Within a **partition**: strict order preserved.
- Across **partitions**: no order guarantee.
- **Producer key** hashes to a partition → same key always to same partition → per-key ordering.

---

## Delivery semantics (Kafka's flexible)

- **At-most-once** — producer sends and forgets. May lose data.
- **At-least-once** (default) — producer retries on error. Consumer may see duplicates on rebalance.
- **Exactly-once semantics (EOS)** — idempotent producer + transactional writes + `isolation.level=read_committed` on consumer. Kafka 0.11+.

**When asked "exactly-once?":**
- Producer: `enable.idempotence=true` + `acks=all`.
- Transactions: producer wraps writes in `initTransactions()` / `beginTransaction()` / `commitTransaction()`.
- Consumer: `isolation.level=read_committed`.

---

## Producer config (name-drop)

- `acks=0` — fire and forget (fastest, lossy).
- `acks=1` — leader ack only.
- `acks=all` — all in-sync replicas ack (durable, slower).
- `enable.idempotence=true` — no duplicates on retry.
- `retries=<n>` — retry attempts.
- `linger.ms` — wait up to N ms to batch.
- `batch.size` — bytes per batch.
- `compression.type` — `snappy` / `lz4` / `zstd`.

---

## Consumer config

- `group.id` — consumer group name.
- `auto.offset.reset` — `earliest` / `latest` when no committed offset.
- `enable.auto.commit=false` — you control commit manually.
- `max.poll.records` — batch size per `poll()`.
- `session.timeout.ms` / `heartbeat.interval.ms` — health signals.
- `isolation.level=read_committed` — skip aborted transactions.

**Manual commit pattern:**
```java
while (true) {
    ConsumerRecords<K,V> records = consumer.poll(Duration.ofMillis(500));
    for (ConsumerRecord<K,V> r : records) {
        process(r);
    }
    consumer.commitSync();
}
```

---

## Rebalance

When a consumer joins/leaves a group, partitions are reassigned. Consumers pause during rebalance. Duplicates possible if offsets committed after processing but before rebalance.

**Fix duplicates:** idempotent processing (dedupe by key/offset in the sink), or use `commitSync` in `ConsumerRebalanceListener.onPartitionsRevoked`.

---

## Compaction vs retention

- **Retention** — time-based (`retention.ms`) or size-based deletion. Default 7 days.
- **Compaction** — keep only the LAST value per key. Turns a topic into a materialized map. Used for changelog / stateful patterns.

---

## Common Kafka use cases

- Event-sourcing / audit log.
- Async pipeline glue (microservices).
- Stream processing (Kafka Streams, ksqlDB, Flink).
- Change-data-capture (Debezium → Kafka).
- Log aggregation.

---

## Spring Kafka

```java
@Bean
KafkaTemplate<String, Trade> kafkaTemplate(ProducerFactory<String, Trade> pf) {
    return new KafkaTemplate<>(pf);
}

@KafkaListener(topics = "trades", groupId = "trade-processor")
void listen(Trade trade) {
    process(trade);
}
```

Configuration via `spring.kafka.*` in `application.yml`.

---

## Common Karat-style Kafka question

*"How would you handle exactly-once processing?"*

**Answer template:**
1. Producer: `enable.idempotence=true` + `acks=all` (dedup by producer ID + sequence).
2. If pipeline crosses topics: transactions (`producer.initTransactions()`, `beginTransaction()`, `commitTransaction()`).
3. Consumer: `isolation.level=read_committed`.
4. If sink is external (DB), use idempotent sink writes (upsert by key) or transactional-writer-and-reader.

---

## When asked "why partitions?"

*"They enable horizontal scaling and parallelism. Multiple consumers in a group split partitions between them. More partitions = more consumer parallelism. Ordering is preserved per partition, so keyed data goes to the same partition."*

---

## What to say if you don't know Kafka well

*"I've read the concepts and used it lightly — producer/consumer via Spring Kafka, at-least-once semantics with idempotent sinks. I haven't deeply operated a Kafka cluster. If this role needs deep Kafka ops, I'd be transparent about ramp-up needed."*

Honest signal.

---

[← Strategy](../00_STRATEGY.md) · [← Spring panic sheet](./spring_panic.md)
