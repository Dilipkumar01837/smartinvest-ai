# Interview preparation

## 60-second explanation
This project explores the three sample opportunities through a Nuxt research dashboard, a Spring Boot API and a PostgreSQL catalog. Users can compare prices, expected ranges, risk, liquidity and available units; they can also calculate what fits an independent budget. The assistant uses intent routing and returns factual templates backed by the catalog. Optional AI classification supports unfamiliar language without allowing generated investment numbers. I would demonstrate the verified features and disclose the assistance used to build the assessment.

## Questions to practice
- **Why Spring Boot?** Dependency injection, request validation, REST controllers, service/repository boundaries, and integration testing. Trace the request through Api → AnalysisService → Catalog → PostgreSQL.
- **Why Flyway?** Repeatable, versioned schema setup and predictable initial data. The database stores each opportunity once.
- **Why not let a model answer directly?** A general LLM can hallucinate. Using an allowlisted intent and structured Java rendering constrains answers to supplied facts.
- **What is the hardest edge case?** Integer division alone is insufficient; cap units by inventory. The decimal parsing issue also showed why financial input needs explicit validation.
- **What happens without a key?** Common requests are handled through deterministic routing. Unknown questions return a capability prompt. No model call is made.
- **What happens if a model returns an unapproved label?** The router ignores it. Errors and timeout also fall back safely.
- **Why no ROI projections?** The return horizon is unspecified, and negative capital outcomes are possible even when a supplied range starts at zero.
- **What's the difference between SSR and CSR here?** Nuxt serves server-rendered content and hydrates browser interactions; Nitro proxies requests using server-side runtime config.
- **How would you scale it?** Add pagination, DB indexes for more assets, API rate limits, auth for personalized data, observability, and a real PostgreSQL integration test.
- **What did you implement yourself?** Be precise and honest about AI-generated work and any actual review, changes or testing you perform.

## Hands-on preparation
Clone the repo, run Compose, inspect SQL and each API, modify one test and rerun it, explain the rule precedence, and verify mobile behavior. Be ready to make a small change live. Never claim to have done tests or manual work that you haven't actually done.
