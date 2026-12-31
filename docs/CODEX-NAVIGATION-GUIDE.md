# Codex Repository Navigation Guide

This guide records the repository layout and verification workflow currently present in HoloForge AI. Keep project-specific claims aligned with the source files and the other `docs/` guides.

## Repository map

| Area | Location | Ownership and use |
| --- | --- | --- |
| Android application | `app/src/main/java/com/holoforge/ai/` | The repository currently has one app module. `Main.kt` is the generated Planar entry point; `content/` contains the app's home and lesson UI. |
| Spatial lesson | `app/src/main/java/com/holoforge/ai/content/neural/` | Neural lesson graph data and the code-owned SpatialView are in this package. |
| Unit tests | `app/src/test/java/` | JVM tests for application and lesson logic. |
| Instrumentation tests | `app/src/androidTest/java/` | Android runtime tests supported by the generated template. |
| Android and PICO configuration | `app/src/main/AndroidManifest.xml`, `app/build.gradle.kts`, `gradle/`, `gradlew.bat` | Generated launcher/container configuration, declared dependencies, and the Gradle wrapper. Preserve generated settings unless a documented SDK-specific need requires a change. |
| Project guidance | `docs/ARCHITECTURE.md`, `docs/DEVELOPMENT.md`, `docs/TESTING.md`, `docs/COMPETITION.md` | Architecture and trust boundaries, environment and milestones, verification expectations, and competition evidence. |

## Navigation

- Use `rg --files` to locate source and documentation, and `rg -n <pattern> app docs` to trace symbols or behavior.
- Read `docs/ARCHITECTURE.md` before changing layer boundaries or data trust boundaries.
- Read `docs/DEVELOPMENT.md` before changing project setup, SDK configuration, or milestone workflow.
- Read `docs/TESTING.md` before deciding what evidence supports a build, test, emulator, or device claim.
- Treat the generated Planar scaffold and its PICO/Gradle configuration as the compatibility source of truth.

## Change and verification packet

Before handing off a change, record:

1. The behavior or defect addressed and the relevant source and test files.
2. The exact verification commands run and their outcomes. Use the `testDebugUnitTest` and `assembleDebug` Gradle wrapper tasks from PowerShell; do not describe an up-to-date task as freshly executed unless it was forced to run.
3. For runtime claims, the PICO target/runtime used and direct launch, interaction, and log evidence. A successful APK build alone does not establish runtime behavior.
4. Remaining failures, unavailable tooling, or unverified behavior.

Review the working tree with `git status --short`, inspect relevant changes with `git diff`, and run `git diff --check`. Include untracked files in the handoff because ordinary `git diff` does not show them. Preserve existing user changes. Do not commit or push without the owner's approval.

This guide does not define additional module owners, release steps, or CI requirements; the current project documentation does not establish those conventions.
