# Centi

Read the fine print before you sign your soul away. Paste, share, or photograph terms & conditions and Centi flags the red flags in plain English.

## How it's built
- **UI** (`ui/`): Jetpack Compose + Material 3. `CentiApp` (top bar, settings, scaffold), `InputScreen` (chips, text box, loading), `ResultScreen` (risk banner, TL;DR, expandable flags), `CentiViewModel` (screen state).
- **Domain** (`domain/`): `PolicyAnalyzer` is the only thing the UI talks to. `QuoteVerifier` checks every AI quote really appears in the scanned text. `SampleTrap` is a fake, sneaky EULA for testing.
- **Data** (`data/`): `GeminiClient` (Google Gemini, free tier) and `ClaudeClient`, both behind `LlmClient`. `ResultParser` turns the JSON into models. `KeyStore` keeps the API key encrypted with the Android Keystore. `OcrHelper` reads text from photos with ML Kit.
- **Prompt**: `app/src/main/assets/system_prompt.txt`. Edit it without touching any Kotlin.
- **Model**: change `DEFAULT_MODEL` in `GeminiClient.kt`.

## Dependencies
Compose (BOM 2024.06.00), Material 3, activity-compose, coroutines, and ML Kit text recognition. To drop photo scanning, delete the ML Kit line in `app/build.gradle` and `data/OcrHelper.kt`, and the Scan photo chip.

## Before sharing publicly
Each person should use their own free Google AI Studio key. A shared key inside an app can be extracted and will hit the free limits fast. Put the key behind a small server (for example a Firebase Cloud Function), have the app call that, and add per-user limits.
