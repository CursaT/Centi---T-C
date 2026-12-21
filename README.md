# Centi

Read the fine print so you don't have to. Paste (or share) terms & conditions and Centi flags the red flags in plain English.

## How it's built
- **UI** (`ui/MainActivity.kt`): one screen, built in code. Takes pasted text or text shared from other apps.
- **Domain** (`domain/`): `PolicyAnalyzer` is the only thing the UI talks to. `QuoteVerifier` checks every AI quote really appears in the pasted text.
- **Data** (`data/`): `GeminiClient` (Google Gemini API, free tier) and `ClaudeClient` (Anthropic), both behind `LlmClient`, `ResultParser` (JSON to models), `KeyStore` (API key on device).
- **Prompt**: `app/src/main/assets/system_prompt.txt`. Edit it without touching any Kotlin.
- **Model**: change `DEFAULT_MODEL` in `GeminiClient.kt`. To switch providers, change one line in `MainActivity.analyze()`.

## Before sharing publicly
Each person should use their own free Google AI Studio key. A shared key inside an app can be extracted and will hit the free limits fast. Put the key behind a small server (for example a Firebase Cloud Function), have the app call that, and add per-user limits.
