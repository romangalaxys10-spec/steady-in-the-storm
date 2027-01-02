# Generative UI in Steady in the Storm

This app uses a small, native Compose generative UI layer inspired by the current agent-driven UI standards on GitHub.

## What we studied

- [google/A2UI](https://github.com/google/A2UI): Apache 2.0 agent-to-UI protocol. The agent sends layout data from a strict component catalog, never executable code. v1.0 supports native renderers, including Jetpack Compose.
- [Android Jetpack Compose A2UI](https://developer.android.com/develop/ui/compose/agentic): official AndroidX Compose A2UI renderer architecture with a component catalog, schema validation and graceful hallucination handling.
- [ag-ui-protocol/ag-ui](https://github.com/ag-ui-protocol/ag-ui) and [CopilotKit/generative-ui](https://github.com/CopilotKit/generative-ui): controlled generative UI (fixed catalog) versus declarative shared control, plus agent-to-user action events.
- [assistant-ui/assistant-ui](https://github.com/assistant-ui/assistant-ui): rendering tool results and structured assistant output as native UI components.

## What we built

`ai/SteadyUi.kt` defines a strict, allowlisted catalog (`catalog: "steady.v1"`) that the model can emit in a single fenced `steady-ui` JSON block at the end of a reply:

- `actionChips`: one-tap words to put in the composer or copy.
- `checklist`: interactive steps the user can tick off.
- `ifThen`: a trigger plus exact words or a physical action.
- `launch`: one-tap access to the 30-second reset, Toolbox saving, or copying.

`ui/generative/SteadySurface.kt` renders these as native Compose components with the app's own design system, spring press and haptics. Only four component types and four actions are allowed. Unknown types, unknown actions, bad catalogs, non-JSON blocks and oversized strings are dropped without affecting the reply text.

The prompt block `GENERATIVE_UI_INSTRUCTIONS` in `AiPrompts.kt` teaches cloud models the catalog. Local models keep plain text replies so small on-device models never break on JSON.

## Where it appears

Coach chat assistant bubbles, Quick SOS, Reply Lab, Debrief and Daily Loop AI results all render `SteadySurface`. The chat action handler fills the composer, copies text, saves a Toolbox item or opens the reset overlay. Other panels copy, save to Toolbox or open the reset overlay.

## Why this fits the app

- No new runtime dependency, no WebView, no HTML or JavaScript execution, no remote UI server.
- Works with every provider and stays inside the same privacy boundary as ordinary chat.
- Structured output is validated before rendering, so a hallucinated block cannot break the UI.
- Actions map to safe capabilities the app already owns.
