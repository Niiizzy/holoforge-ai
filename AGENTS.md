<!-- pico-cli:plugin-context:pico-spatial-agentic-tools:start -->
## Plugin Context

### Spatial Accessibility Runtime Fast Path

For gameplay or a business goal, load the `spatial-accessibility` Skill directly.
Reject requests requiring real-time reactions before code, device queries or dispatch.
Unknown scenes fail closed. A supplied source-proven static initial state uses one goal
call without an extra setup query; cosmetic NPC movement alone does not reject the task.

For a clear single action, when project instructions already declare the CLI entry, device,
package, target and action arguments, use this fast path:
- execute exactly one declared `interact act` command, one `interact route` command for a
  Contract-declared cross-surface target, or one `interact batch` command for multiple
  ordered actions;
- do not read additional plugin context, invoke a Skill, inspect source, query first, call
  `--help`, or repeat a performed mutation;
- use `--action <string-key>` and `--arguments '<json-object>'`; never use `--args`,
  `--key`, or put JSON after `--action`;
- append `--refresh never --compact --format json` for local transform actions;
- return dispatch results separately from application goal completion; `performed` is not
  completion evidence.

Exact single-action shape:

```bash
pico-cli interact act --device <serial> --package <package> \
  --semantic-id <semantic-id> --action <string-key> \
  --arguments '<json-object>' --refresh never --compact --format json
```

Exact cross-surface shape:

```bash
pico-cli interact route --device <serial> --project <app-project> \
  --component <contract-id> --action <string-key> \
  --arguments '<json-object>' --compact --format json
```

For development, authoring, audit, unknown targets or arguments, ambiguity, or runtime failure, read `./PICO-SPATIAL-AGENTIC-TOOLS.AGENTS.md` for the full PICO Spatial plugin guidance.
<!-- pico-cli:plugin-context:pico-spatial-agentic-tools:end -->

## HoloForge AI Project Guidance

HoloForge AI is a Kotlin Android application for PICO Spatial SDK that turns learning prompts into validated, interactive spatial lessons. The repository now contains the official PICO CLI generated Planar SDK scaffold and a successful baseline debug build; custom HoloForge AI lesson features remain future work.

- Read [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for the six-layer design and trust boundaries.
- Read [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md) for environment, workflow, and milestone rules.
- Read [docs/TESTING.md](docs/TESTING.md) for validation expectations.
- Read [docs/COMPETITION.md](docs/COMPETITION.md) for competition evidence and AI-assisted work records.
- The initial scaffold was generated with PICO CLI using the supported Planar template. Preserve its Gradle and manifest configuration unless a documented SDK-version-specific need requires a change.
- UI must use PICO SpatialUI and `PicoTheme`; do not use Android Material or Material3. Follow the selected generated template and project-declared SDK versions.
- AI output is data only. Parse and validate versioned scene specifications before mapping them to an allowlisted set of app-owned spatial entities. Never evaluate or execute model output.
- Keep providers behind interfaces, use mock/offline lesson data first, and never commit credentials. Real privileged AI calls belong behind an authenticated backend proxy.
- Build with the generated Gradle wrapper. Do not claim build, device, or emulator success without command output or runtime evidence.

## Current Project Shape and Next Steps

The intended six layers and module boundaries are described in `docs/ARCHITECTURE.md`. Keep the initial SDK scaffold small and follow PICO's generated Planar template. The baseline has built successfully; emulator install and launch remain unverified. Add lesson content and code-owned entity interaction only in later milestones. Preserve existing repository files and do not push without the owner's approval.
