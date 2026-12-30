# Testing and Verification

## Verification policy

Keep test claims tied to recorded command output or runtime evidence. Source inspection is not a build result; a successful APK build is not proof of emulator launch; a screenshot alone is not proof of interaction or accessibility.

## Test layers

1. **Unit tests (JUnit):** scene JSON decoding, schema/version checks, validator boundaries, duplicate IDs, unsupported entity types, coordinate/dimension limits, reference integrity, prompt bounds, and planner fallback behavior.
2. **Application/ViewModel tests:** StateFlow transitions for prompt submission, loading, success, selection, reset, cancellation, network failure, and offline lessons. Use deterministic fake repositories and `AiGateway` implementations.
3. **Android instrumentation:** launch/liveness coverage for the generated entry Activity and focused UI state checks where the generated SpatialUI test environment supports them.
4. **PICO emulator checks:** install and launch on a runtime whose OS version is compatible with the SDK version declared by the generated project. Verify dashboard visibility, prompt flow, scene appearance, selection feedback, explanation panel, navigation, and reset. Record target/runtime and evidence.
5. **Physical device checks:** required for comfort, real tracking, perceived scale, and any capability whose emulator behavior is not representative.

## Scene validator minimum cases

- Accept a valid v1 scene at each documented boundary.
- Reject malformed JSON and unsupported schema versions.
- Reject unsupported entity types and invalid identifier syntax.
- Reject duplicate IDs and lesson references to missing entities.
- Reject NaN/infinite or out-of-range positions and dimensions.
- Reject entity count and text length over configured limits.
- Confirm rejected data never reaches the spatial renderer.
- Confirm no generated code is interpreted or evaluated.

## Build checks

The PICO-generated project uses its Gradle wrapper:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
```

The baseline `assembleDebug` build succeeded. The template includes example unit and instrumentation test sources, but application-specific tests have not been added. `testDebugUnitTest` and `connectedAndroidTest` have not yet been run; run device tests only through the validated PICO emulator/device workflow.

## SpatialUI and SDK checks

- Confirm the root is wrapped with `PicoTheme`.
- Confirm app source and build files contain no Android Material/Material3 UI usage or dependency.
- Confirm all PICO symbols and dependencies are supported by the exact SDK version in project files.
- Confirm entity/resource creation has a matching cleanup path.
- Confirm entity selection has both documented input and collision prerequisites.
- Recheck runtime compatibility when changing the SDK or emulator line.
