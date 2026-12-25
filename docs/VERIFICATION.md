# Verification status

## Executed locally
- Nuxt production build succeeded after aligning the Vue version used by Nuxt and the root package.
- Nuxt server HTML contained all three seeded opportunity names, and both the budget and assistant Nitro proxies responded correctly against a local HTTP fixture; these were not Spring Boot responses.
- Eleven standalone Java checks passed with the actual AnalysisService and IntentRouter classes and a fixture catalog / minimal framework stubs: inventory cap, remaining funds, insufficient funds, Indian comma grouping, decimal rejection, natural-language budget, comparison, liquidity, unknown ID, guarantee caveat and capital-loss caveat. The Java compiler used source/target 17 with Java 21.
- Original budget regex reproduced the partial-match bug for "Rs 1.5 lakh"; the updated guard rejects decimal inputs.
- Git tree hashes were used to compare the published project snapshot against the local source.

## GitHub Actions
- The first CI run passed the complete Spring Boot Maven test job. The Docker build exposed an incomplete transitive npm lockfile after the Vue upgrade; a clean lockfile and consistent Node runtime address that failure.

## Still requires runtime verification
- Maven dependency downloads were slow in the restricted execution environment; the complete Spring Boot integration suite was not confirmed locally.
- Docker and the PostgreSQL service were unavailable locally. The CI workflow is intended to build and test the real stack on an Actions runner.
- Chromium runtime was unavailable locally, so no interactive viewport test or screenshot is claimed.
- No live AI provider key was supplied; optional LLM routing has not been verified against an external provider.
