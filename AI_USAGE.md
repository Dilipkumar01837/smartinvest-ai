# AI usage (development disclosure)
- ChatGPT/Codex generated the initial architecture, implementation, UI, tests and documentation at Dilip’s request.
- AI was used to inspect the supplied requirements and preserve the three sample data rows.
- The original AI-generated budget regex could parse “Rs 1.5 lakh” as Rs 1; this was corrected by rejecting decimal input and adding a regression test.
- The live assistant optionally uses an LLM to classify intent; all displayed investment facts and calculations come from database-backed Java code.
- The repository history records actual development stages, with AI authorship identified; no human-only authorship is claimed.
- Dilip should run, review and understand the code before representing this work or submitting it.
