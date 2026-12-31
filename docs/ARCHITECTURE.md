# HoloForge AI Architecture

## Product boundary

HoloForge AI converts a learner's prompt into an educational scene plan, validates that plan, and presents an interactive spatial lesson. Generated output is declarative data. The application owns rendering, supported entity types, interaction behavior, and lifecycle.

## Architecture

The first app scaffold should remain a single Android application module. Keep package boundaries clear before splitting Gradle modules; introduce modules only when build ownership or independent reuse justifies them.

| Layer | Responsibilities | Initial boundary |
| --- | --- | --- |
| Presentation | Spatial dashboard, prompt input, lesson panels, progress, errors, controls | SpatialUI composables inside the SDK-generated container and `PicoTheme` |
| Application logic | ViewModels, `StateFlow`, prompt orchestration, session and selection state | Lifecycle-aware ViewModels and coroutine use cases |
| AI intelligence | Provider abstraction, prompt processing, structured scene planning, explanations | Provider-independent `ScenePlanner`, offline implementation first, explicit timeout and error result types for remote providers |
| Spatial engine | Scene assembly, entity registry, transforms, selection, transitions, cleanup | Adapter over public APIs from the project-selected PICO Spatial SDK |
| Learning engine | Objectives, lesson steps, explanations, progression, offline lessons | Domain models and curated fallback lessons independent of rendering |
| Data and infrastructure | Scene definitions, preferences, persistence, SDK and network integration, logging | Repository interfaces with local/mock implementations initially |

Dependencies point inward: UI depends on application/domain interfaces; AI, persistence, and Spatial SDK adapters implement those interfaces. Domain models must not import Compose or PICO SDK types. A scene renderer consumes a validated domain scene model and an app-owned allowlist; it does not consume raw JSON.

## Prompt-to-scene flow

```text
Prompt UI -> PromptProcessor -> ScenePlanner (remote / offline)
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

The schema is an application contract, not an SDK contract. `domain/scene/SceneSpec.kt` defines typed Kotlin data models; `SceneValidator` rejects unsupported versions, malformed or duplicate IDs, unallowlisted entity/relationship kinds, invalid references, non-finite or out-of-range coordinates/scales, and oversized collections or text. Positions are expressed in meters; scale is dimensionless. Entity kinds map only to app-owned shapes, never SDK class names or resource paths.

The current `CuratedOfflineScenePlanner` accepts a bounded prompt and maps a small set of neural-network terms to a deterministic starter scene. It is not a live AI provider and does not support arbitrary prompt generation. There is not yet a JSON decoder, prompt UI connection, or renderer adapter for `ValidatedScene`; the existing Neural Network Explorer still renders its curated `NeuralLesson` directly. These are remaining implementation steps, not completed capabilities.

Keep validation bounds centralized and add boundary tests when verification work is authorized. External JSON must be size-bounded before decoding, decoded into these typed models, and validated before it reaches the renderer. Keep positional units explicit in the contract and convert only at the SDK adapter boundary.

## AI and privacy boundary

`ScenePlanner` exposes a provider-independent suspend API returning typed success/rejection. `CuratedOfflineScenePlanner` and curated lessons provide a deterministic no-network path; they do not claim live or general-purpose AI generation. A future remote implementation uses an authenticated backend proxy for privileged keys, request timeouts, bounded retries, cancellation, and user-visible fallback. No API credential belongs in the APK or repository. Avoid sending account identifiers or unnecessary learner data with prompts.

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
