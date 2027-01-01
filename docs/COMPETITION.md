# PICO Space Program Competition Preparation

## Product demonstration

The competition build should show a learning task whose understanding improves through spatial inspection and direct interaction. A floating chat panel alone does not demonstrate the product. The demo should show prompt-to-scene planning, a meaningful selectable object, an explanation tied to that object, guided progress, and scene reset.

## Evaluation priorities

- **Innovation:** prompts create useful structured learning experiences.
- **Spatial interaction:** users inspect and select spatial objects with clear feedback.
- **Reliability:** validated plans, bounded resource usage, cancellation, and offline fallback.
- **Visual polish:** accessible hierarchy and comfortable spatial scale using SpatialUI and documented SDK patterns.
- **Meaningful AI:** provider-independent planning with transparent deterministic fallback.
- **Clear demonstration:** repeatable short demo and explicit learning outcome.
- **Reproducibility:** documented versions, build commands, runtime, and evidence.

## Submission readiness checklist

- [ ] Minimal app builds and launches on a compatible PICO runtime.
- [ ] Neural Network Explorer demonstrates a learning objective and interactive selection.
- [ ] Scene specs are versioned and validated before render.
- [ ] Offline fallback can complete the demo without a provider/network.
- [ ] Credentials are absent from repository, APK, and demo output.
- [ ] Prompt, scene generation, selection, explanation, reset, and failure path have recorded evidence.
- [ ] Demo script states what is deterministic and what uses a live AI provider.
- [ ] Accessibility and physical comfort checks are documented separately from emulator-only evidence.
- [ ] Competition package includes exact build/runtime versions and a known-good APK.

## AI-assisted development record

Maintain an append-only record for competition reporting with date, task, tool/model used, files or decisions affected, human review, and verification result. Do not claim autonomous validation where a person reviewed the change, and do not include secrets or private prompts.

| Date | AI-assisted work | Human review | Verification |
| --- | --- | --- | --- |
| 2026-12-29 | Initial architecture, milestone, and verification documentation drafted with Codex using the supplied product brief and official PICO documentation | Owner review pending | Repository inspected; no app build available because no Android scaffold/toolchain was found on PATH |
| 2026-12-30 | Official PICO CLI Planar scaffold created with Codex; baseline build run with approved JDK 17 | Owner authorized scaffold, environment setup, build, and initial commit; owner implementation review pending | Gradle 8.13 `assembleDebug` succeeded; APK package and SDK metadata verified; emulator install and launch not performed |
| 2026-12-31 | Dashboard/neural lesson source retained; added typed scene contract, validation boundary, and deterministic offline neural-scene planning interface | Owner review pending | Source inspection only for the new scene-domain files; no Gradle build, unit test, emulator launch, or runtime feature verification performed |
| 2027-01-01 | Restored a user-local JDK 17 toolchain, verified the dashboard-to-offline-planner-to-explorer changes, and built the debug APK | Owner review pending | `testDebugUnitTest`: 8 passed, 0 failures; `assembleDebug`: succeeded; APK metadata package verified as `com.holoforge.ai`; emulator/runtime intentionally not tested |

## Official PICO references

- [Create and run a spatial project](https://developer.picoxr.com/document/spatial-sdk/create-your-first-spatial-app/)
- [Project structure and dependency configuration](https://developer.picoxr.com/document/spatial-sdk/project-structure-and-dependency-configuration/)
- [Set up the development environment](https://developer.picoxr.com/document/spatial-sdk/set-up-development-environment/)
- [Port Android apps and configure SpatialUI](https://developer.picoxr.com/document/spatial-sdk/port-android-apps/)
- [PICO CLI quickstart](https://developer.picoxr.com/document/pico-cli/quickstart-common/)
