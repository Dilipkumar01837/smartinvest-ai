# SmartInvest — Opportunity Lab

A software engineering assessment prototype for exploring three supplied alternative investment opportunities. It is an educational research tool, with no real investments, live market data, transactions or financial advice.

## Run locally

Prerequisites: Docker with Compose v2. Clone this repository, then:

```bash
cp .env.example .env
docker compose up --build
```

Open http://localhost:3000. Stop with `docker compose down`. PostgreSQL data persists in the named volume. The default credentials are only suitable for local development.

Optional: set `AI_API_KEY`, `AI_MODEL`, and `AI_BASE_URL` in .env for an OpenAI-compatible chat-completions service. Restart the backend. Without a key the assistant uses deterministic natural-language pattern matching, which covers the common questions and keeps the application usable offline. Do not put keys in frontend code or commits. With a key, unrecognized questions may be sent to the configured provider; avoid personal information in prompts.

## Design

- Nuxt 3 / Vue 3 / TypeScript: responsive catalog, comparison selection, budget form and conversational assistant. Nitro provides same-origin API routes; the backend URL is server-side configuration.
- Java 17 / Spring Boot 3: validated REST endpoints, catalog repository, calculation and assistant service.
- PostgreSQL: Flyway creates and seeds the supplied opportunities, with constraints on unit price, inventory, risk and lock-in.
- The optional LLM classifies unfamiliar phrasing into a fixed set of labels. It has no access to the database or application writes. The Java service constructs answers from rows and fixed templates, so the model cannot invent a price, risk level or return. It falls back gracefully if the provider is unavailable or produces a label outside the allowlist.
- Whole units = min(floor(budget / unit price), available units). Cost = units × price; remaining = budget − cost. Each result uses the budget independently, not as a combined portfolio.
- The supplied expected return ranges lack a time basis. No compounding, annualized return, or guaranteed-profit estimate is inferred; exit restrictions and loss warnings remain visible.

## API

| Method | Path | Input |
|---|---|---|
| GET | /api/opportunities | — |
| POST | /api/budget | {"amount":100000} |
| POST | /api/ask | {"question":"Compare all three opportunities"} |

Budget is a whole-rupee integer from zero to 1 billion. Question length is 1–1000 characters. Responses include opportunity IDs as citations. The assistant is single-turn; questions should name an asset or ask about all of them.

## Test

```bash
cd backend
mvn test
cd ../frontend
npm ci
npm run build
```

Spring Boot integration tests use H2 in PostgreSQL compatibility mode to exercise migrations, API validation and catalog-grounded outputs. They do not replace a PostgreSQL runtime check; run the Compose stack and try the UI before submitting. Test cases include inventory caps, insufficient funds, invalid budgets, unknown IDs, liquidity caveats, and prompt manipulation.

## Demo walkthrough

1. Compare all three options and deselect any one of them.
2. Enter ₹100,000 in the budget planner. The independently affordable amounts are 4 cold storage units, 2 whisky units and 10 film units.
3. Enter ₹1,000,000. Whisky inventory caps the allocation at 3 units and leaves ₹850,000.
4. Ask "Can I sell whisky early?" and check the restriction and source ID.
5. Ask "Compare all three opportunities" and check the risk and loss caveats.
6. Ask "Explain OPP-999" and verify no nonexistent opportunity is invented.

## Tradeoffs and next steps

The intent-classifier design intentionally limits generative flexibility to protect financial facts. The rule fallback is English-only, handles whole-rupee budgets and does not maintain chat context. Future work would include richer entity extraction, validated multi-turn context, PostgreSQL integration testing in CI, authentication, rate limiting and accessibility testing with real users. This prototype is not production financial software.

See [AI_USAGE.md](AI_USAGE.md) for the assessment's AI disclosure and [docs/INTERVIEW.md](docs/INTERVIEW.md) for a study guide.
