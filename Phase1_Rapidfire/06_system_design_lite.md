# 06 — System Design Lite (Citi-flavored)

> Depth reference. community reports these questions asked ~12/10/7/5/4 times at Citi Karat: SQL vs NoSQL, CAP for banking, REST/GET-POST, DB index, load balancing.

---

## SQL vs NoSQL

### SQL (relational)
- Structured schema (tables, columns, types, constraints).
- ACID transactions.
- Rich query language + JOINs.
- Vertical scaling (bigger box).
- Horizontal scaling via sharding — added engineering cost.
- Examples: PostgreSQL, MySQL, Oracle, SQL Server.

### NoSQL (multiple families)
- **Document** — MongoDB, DynamoDB. JSON-like docs, flexible schema.
- **Key-value** — Redis, Riak. Simple `get`/`put`.
- **Wide-column** — Cassandra, HBase. Rows with millions of columns, distributed.
- **Graph** — Neo4j. Nodes + edges.

Features:
- Schemaless or flexible schema.
- Horizontal scaling native (add nodes).
- Often BASE (Basically Available, Soft state, Eventual consistency) vs ACID.
- Purpose-built for a query pattern.

### When SQL wins
- Complex JOINs across tables.
- Strong ACID transactions (banking ledger, order state).
- Well-known schema, evolves slowly.
- Reporting / ad-hoc analytics.

### When NoSQL wins
- Massive scale, willing to trade consistency.
- Denormalized read patterns.
- Flexible/evolving schema (user profiles with dynamic fields).
- Geo-distributed reads/writes.
- Extremely high write throughput.

### Citi banking answer
Default SQL for **core ledger, positions, trades, KYC**. NoSQL for **audit logs, session cache, market data ticks, user activity feeds, product recommendations**.

---

## CAP theorem

You can have at most 2 of 3 under network partition:

- **C**onsistency — every read gets the most recent write.
- **A**vailability — every request gets a response (not necessarily latest).
- **P**artition tolerance — system works despite network splits.

Since partitions happen in real networks, **P is not optional** in a distributed system. Real choice is **CP** or **AP** during a partition.

### CP systems
Sacrifice availability for consistency. Return errors or timeouts during partition rather than stale data.
Examples: HBase, MongoDB (default), etcd, ZooKeeper, RDBMS clusters with sync replication.

### AP systems
Sacrifice consistency for availability. Return possibly stale data during partition, reconcile later.
Examples: Cassandra, DynamoDB, CouchDB, DNS.

### **Banking answer (community's ~10 Citi reports)**
**"For a banking application I'd choose CP."**

Rationale: showing a stale balance that's since been debited invites over-withdrawal, fraud, regulatory violations. A brief unavailability window is safer. Modern architectures often add an availability floor via multi-region synchronous replication (Google Spanner, CockroachDB, YugabyteDB) — trading latency for both C and A.

For **non-critical services** (product recommendations, activity feed, market data cache): AP is fine.

### PACELC (senior-signal extension)
Even without a partition, there's a trade-off between Latency and Consistency. So:
- **PACELC:** If Partition, C or A; Else, L or C.
- Cassandra: PA/EL. Spanner: PC/EC.

---

## REST fundamentals

### What is REST?
Architectural style for networked applications. Not a protocol.

**Constraints (Roy Fielding, 2000):**
1. **Client-server** — separation of concerns.
2. **Stateless** — each request self-contained (no server-side session state).
3. **Cacheable** — responses labeled cacheable or not.
4. **Uniform interface** — resources identified by URIs, manipulated via representations, self-descriptive messages, HATEOAS.
5. **Layered system** — client doesn't know if it's talking to origin or a proxy.
6. **Code on demand** (optional).

### Resources + representations
- Resource: a domain concept (`User`, `Trade`).
- URI: identifies the resource (`/users/42`).
- Representation: JSON, XML, protobuf — the wire format.

### HTTP verbs
| Verb | Meaning | Idempotent | Safe |
|------|---------|:----------:|:----:|
| GET | Read | ✅ | ✅ (no side effects) |
| HEAD | Read metadata only | ✅ | ✅ |
| OPTIONS | Ask what's allowed | ✅ | ✅ |
| POST | Create or non-idempotent action | ❌ | ❌ |
| PUT | Replace | ✅ | ❌ |
| PATCH | Partial update | ❌ (usually) | ❌ |
| DELETE | Remove | ✅ | ❌ |

**Idempotent** = same request N times has same effect as once.
**Safe** = no server state change.

### GET vs POST — Karat-favorite

| Aspect | GET | POST |
|--------|-----|------|
| Purpose | Retrieve data | Submit / create / non-idempotent action |
| Payload | Query string / URL | Request body |
| Idempotent | ✅ | ❌ |
| Cacheable | ✅ | ❌ (by default) |
| Bookmarkable | ✅ | ❌ |
| Size limit | ~2 KB URL (browser) | Any |
| Security | Params visible in URL / logs | Body not in URL |
| Use for | Reads, filters, search | Writes, mutations |

### Status codes to name accurately
- **2xx** — success. 200 OK, 201 Created, 204 No Content.
- **3xx** — redirect. 301 Moved Permanently, 304 Not Modified.
- **4xx** — client error. 400 Bad Request, 401 Unauthorized, 403 Forbidden, 404 Not Found, 409 Conflict, 422 Unprocessable Entity, 429 Too Many Requests.
- **5xx** — server error. 500 Internal, 502 Bad Gateway, 503 Service Unavailable, 504 Gateway Timeout.

---

## Database index — purpose + trade-off

### Purpose
Speed up read queries by pre-building a sorted data structure over one or more columns. Typically a **B-tree** (or B+ tree). Some databases also offer hash, bitmap, GIN/GiST, full-text indexes.

### Trade-off
- ✅ Reads on indexed columns: fast (O(log n) instead of O(n) table scan).
- ❌ Writes slower: index must be updated on every INSERT/UPDATE/DELETE.
- ❌ Disk + memory space.
- ❌ Query planner cost decisions become more complex.

### When to add
- Columns frequently in `WHERE` clauses.
- JOIN keys.
- `ORDER BY` columns.
- Unique constraints (implicit index).
- High cardinality (many distinct values).

### When NOT
- Small tables (full scan fast anyway).
- Low-cardinality columns (boolean, small enum) — index scan may be slower than table scan.
- Write-heavy, read-rare tables (index maintenance overhead > benefit).
- Columns rarely queried.

### Composite index
`INDEX (a, b, c)`. Useful for queries filtering on `a`, `a AND b`, `a AND b AND c`. NOT useful for `b` alone (leftmost prefix rule).

### Covering index
Includes all columns needed by the query (in the index itself, no table lookup). Fastest for that query.

### Clustered vs non-clustered
- **Clustered** — table rows physically ordered by the index. Primary key usually. Only one per table.
- **Non-clustered** — separate structure pointing at rows.

---

## Load balancing

### Purpose
Distribute incoming requests across multiple servers to:
- Increase throughput.
- Tolerate individual server failures.
- Enable horizontal scaling.

### Layer 4 vs Layer 7

**Layer 4 (transport, TCP/UDP)**
- Routes by IP + port.
- Fast, protocol-agnostic.
- Can't inspect HTTP headers/paths.
- Example: AWS NLB.

**Layer 7 (application, HTTP)**
- Routes by URL path, hostname, headers, cookies.
- Enables sticky sessions, canary deployments, path-based routing, TLS termination.
- Slower per-request (parses HTTP).
- Example: nginx, HAProxy, AWS ALB.

### Algorithms
- **Round-robin** — cycle through backends.
- **Least connections** — send to backend with fewest open connections.
- **Weighted round-robin** — some backends get more traffic.
- **IP hash** — same client always to same backend (sticky).
- **Random** — surprisingly effective.
- **Least response time** — smart routing based on latency.

### Health checks
LB periodically pings each backend. Removes unhealthy ones from rotation. Adds back when healthy.

### Sticky sessions
LB routes a given user's requests to the same backend (via cookie or IP hash). Enables in-memory session state per server. Downside: uneven load, deploy issues.

**Modern practice:** avoid sticky sessions. Store session state in a shared cache (Redis) or as a JWT the client carries.

---

## Website slow — first 3 things to check (community reports asked ~3 times)

1. **Network.** Latency? Packet loss? DNS slow? `ping`, `traceroute`, browser dev tools waterfall.
2. **Server-side.** CPU? Memory? DB slow queries? App logs? APM (Datadog, New Relic).
3. **Client-side.** Page weight? Blocking JS? Cache misses? Render-blocking resources? Chrome Lighthouse.

Ordered by frequency-of-cause in practice: (1) DB slow query, (2) N+1 or missing index, (3) client-side render.

---

## Technical debt — is it always bad? (community ~3 reports)

**Definition.** Shortcuts taken for speed that cost more time to change later than they saved to build.

**Not always bad.** Deliberate, well-tracked debt taken to hit a deadline or validate a hypothesis is legitimate strategy. **Ward Cunningham** originally used "debt" to mean shipping a version and learning, then paying it back with what you learned.

**Bad when:**
- Undocumented and forgotten (the interest compounds silently).
- Taken to avoid learning rather than to buy time.
- Not paid back.

**Good practice:** track debt in tickets, review quarterly, budget 20% of engineering capacity for paydown.

---

## Deduplication logic for large files (community ~2 reports — "byte-to-byte is too slow")

**Interviewer expects:** *"Hash each file, compare hashes. Use SHA-256 or MD5 (MD5 is faster but has collisions — SHA-256 for correctness). For very large files, hash in chunks and short-circuit on first mismatch."*

Follow-up: *"What about a hash collision?"* → fall back to byte-by-byte for the tiny fraction with matching hashes. Cost is negligible.

---

## Storage growth estimation (community ~2 reports)

Answer shape: *"Current volume × growth rate × time × safety factor."*

Example: *"We log 500 GB/day today. Growing 40% YoY. In 1 year = 500 × (1.4) × 365 × safety(1.5x) ≈ 380 TB. Retain for 90 days per policy → 90 TB at peak. Add 20% headroom → 108 TB provisioned."*

---

## Deploys — canary vs blue-green

- **Blue-green** — two identical environments. Route all traffic to blue (new) after health check. Rollback = flip DNS/LB. Zero-downtime, but 2x infra cost during deploy.
- **Canary** — new version to a small % of traffic (1% → 5% → 20% → 100%). Watch metrics between steps. Cheaper than blue-green, catches issues early.
- **Rolling** — replace instances one at a time. Simple, most-common in Kubernetes.

---

[← 05_jvm_gc](./05_jvm_gc.md) · [→ 07_MOST_ASKED_QUESTIONS.md](./07_MOST_ASKED_QUESTIONS.md)
