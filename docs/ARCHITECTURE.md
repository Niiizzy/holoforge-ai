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
Prompt UI -> CuratedOfflineScenePlanner -> SceneValidator -> ValidatedScene
          -> NeuralLesson adapter -> existing NeuralExplorer / SpatialView
```

1. The dashboard bounds the prompt to 500 characters and submits it to the offline planner.
2. The current planner recognizes a small set of neural-network terms and returns one curated typed scene; unsupported topics receive a typed rejection.
3. `SceneValidator` checks IDs, entity allowlists, finite coordinates, dimensions, entity count, and text limits.
4. The presentation adapter maps the validated scene to `NeuralLesson`; the existing explorer renders those app-owned nodes and connections through PICO SpatialView.
5. Neuron selection routes to an educational explanation and concept navigation; reset restores the initial selection and concept.
6. Scene resources are retained for the explorer lifetime and released on composition disposal.

This is a prompt-to-curated-scene prototype, not live or general-purpose AI generation. A remote provider, JSON decoder, and renderer for arbitrary validated scene types remain future work.

The AI never returns Kotlin, scripts, shaders, class names, resource URIs, or arbitrary SDK calls. The renderer maps a small set of data types to app-authored creation routines.

## Scene specification contract (v1)

The schema is an application contract, not an SDK contract. `domain/scene/SceneSpec.kt` defines typed Kotlin data models; `SceneValidator` rejects unsupported versions, malformed or duplicate IDs, unallowlisted entity/relationship kinds, invalid references, non-finite or out-of-range coordinates/scales, and oversized collections or text. Positions are expressed in meters; scale is dimensionless. Entity kinds map only to app-owned shapes, never SDK class names or resource paths.

The current `CuratedOfflineScenePlanner` accepts a bounded prompt and maps a small set of neural-network terms to a deterministic starter scene. The dashboard is connected to this planner, and an adapter maps only validator-approved sphere/connection scenes into the existing Neural Explorer lesson model. It is not a live AI provider and does not support arbitrary prompt generation. There is no JSON decoder or generic renderer for every validated scene type.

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
