# HoloForge AI Architecture

## Product boundary

HoloForge AI converts a learner's prompt into an educational scene plan, validates that plan, and presents an interactive spatial lesson. Generated output is declarative data. The application owns rendering, supported entity types, interaction behavior, and lifecycle.

## Architecture

The first app scaffold should remain a single Android application module. Keep package boundaries clear before splitting Gradle modules; introduce modules only when build ownership or independent reuse justifies them.

| Layer | Responsibilities | Initial boundary |
| --- | --- | --- |
| Presentation | Spatial dashboard, prompt input, lesson panels, progress, errors, controls | SpatialUI composables inside the SDK-generated container and `PicoTheme` |
| Application logic | ViewModels, `StateFlow`, prompt orchestration, session and selection state | Lifecycle-aware ViewModels and coroutine use cases |
| AI intelligence | Provider abstraction, prompt processing, structured scene planning, explanations | `AiGateway`, mock implementation first, explicit timeout and error result types |
| Spatial engine | Scene assembly, entity registry, transforms, selection, transitions, cleanup | Adapter over public APIs from the project-selected PICO Spatial SDK |
| Learning engine | Objectives, lesson steps, explanations, progression, offline lessons | Domain models and curated fallback lessons independent of rendering |
| Data and infrastructure | Scene definitions, preferences, persistence, SDK and network integration, logging | Repository interfaces with local/mock implementations initially |

Dependencies point inward: UI depends on application/domain interfaces; AI, persistence, and Spatial SDK adapters implement those interfaces. Domain models must not import Compose or PICO SDK types. A scene renderer consumes a validated domain scene model and an app-owned allowlist; it does not consume raw JSON.

## Prompt-to-scene flow

```text
Prompt UI -> PromptProcessor -> AiGateway / offline planner
          -> JSON decode -> SceneValidator -> ValidatedScene
          -> LearningSession -> SpatialSceneRenderer -> selectable lesson
```

1. Normalize and bound the learner prompt.
2. Request a versioned JSON plan through `AiGateway` with a timeout.
3. Decode into typed models; reject malformed JSON and unsupported schema versions.
4. Validate IDs, entity allowlist, finite coordinates, dimensions, entity count, and text limits.
5. Return a typed failure or render only the validated model.
6. Route selection to an educational explanation and lesson progression state.
7. On reset or disposal, remove owned entities and release loaded resources using the selected SDK's documented lifecycle.

The AI never returns Kotlin, scripts, shaders, class names, resource URIs, or arbitrary SDK calls. The renderer maps a small set of data types to app-authored creation routines.

## Scene specification contract (v1)

The schema is an application contract, not an SDK contract. Store it in typed Kotlin serialization models and document the JSON shape alongside the implementation. Proposed fields:

- `schemaVersion`: required integer, initially `1`.
- `id`: stable scene identifier, 1–80 characters, `[a-z0-9_]+`.
- `title`, `subject`: bounded plain text.
- `entities`: bounded list of entities with unique IDs, supported type, finite 3D position, and optional bounded label/description.
- Optional lesson objectives and steps reference known entity IDs only.

The validator must reject unknown entity types, duplicate or malformed IDs, non-finite/out-of-range positions and dimensions, excessive entity count, oversized text, invalid references, malformed JSON, and unsupported versions. Limits should be constants with boundary tests; begin conservatively and revise only with a measured product need. Keep positional units explicit in the contract and convert only at the SDK adapter boundary.

## AI and privacy boundary

`AiGateway` exposes a provider-independent suspend API returning typed success/failure. `MockAiGateway` and curated offline lessons make the first app useful without network access. A future remote implementation uses an authenticated backend proxy for privileged keys, request timeouts, bounded retries, cancellation, and user-visible fallback. No API credential belongs in the APK or repository. Avoid sending account identifiers or unnecessary learner data with prompts.

## PICO integration decisions

- Start from PICO's generated Spatial SDK template and preserve its manifest, application entry point, container declaration, Gradle plugins, dependency coordinates, and SDK version.
- Use the template's Planar WindowContainer for the first launchable milestone; expand to volumetric or Stage only when a concrete lesson interaction requires it.
- Build 2D UI with PICO SpatialUI and `PicoTheme`; do not use Material/Material3.
- Keep 3D work in documented public SDK APIs. The generated version catalog declares PICO Spatial SDK BOM 6.3.4; verify APIs against that SDK line.
- Keep 3D behavior in entities/components/systems where the selected SDK reference recommends it; Compose state is not the per-frame scene driver.

## Decisions and consequences

| Decision | Reason | Consequence |
| --- | --- | --- |
| Single app module for initial scaffold | The repository has no Android project yet; a generated template is the compatibility source of truth | Split only after stable package and dependency seams exist |
| Structured scene data, validated before rendering | Makes AI output bounded, testable, and non-executable | Schema changes require explicit versioning and migration/rejection policy |
| Mock and offline path before live AI | Keeps learning and emulator work independent of network/provider credentials | Early prompt planning is deterministic, not a claim of production AI quality |
| Repository and gateway interfaces | Allows local, mock, and remote implementations without coupling UI to providers | Avoid creating abstractions without an immediate second implementation |
| SpatialUI-only UI | Matches PICO Spatial SDK design and template constraints | Do not add Material dependencies or components |
