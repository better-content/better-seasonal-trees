# Better Seasonal Trees

Minecraft 1.20.1, Forge 47.4.22, Java 17 (existing SDKMAN 17.0.17-tem at $HOME/.sdkman/candidates/java/17.0.17-tem; use ./gradlew), Dynamic Trees 1.4.10, Serene Seasons 9.1.0.2.

## Current operating policy

Follow the workspace `AGENTS.md` and the current request for permissions and coordination. Preserve the foliage, calendar, first-visibility and persistence invariants below. The following grants and worker assignments applied only to the named operations.

## Historical consolidation scope (2026-11-03)

The later, explicit Better Content consolidation authorization for the November 3 operation superseded the older implementation-only/no-commit/no-push batch restrictions below for that operation. It selects a fresh source rebuild, local candidate commits, fresh-world experimental pack activation, and existing source/unit checks plus exact-artifact pack Smoke. Gate-controlled source publication may follow only after every applicable publication gate passes; this is no gate waiver or permission to upload restricted pack binaries. The coordinator owns builds, runtime, commits and publication. This scope change itself proves no qualification or publication. Preserve all foliage, first-visibility, calendar, budget and persistence invariants. Do not repair/reset existing worlds or claim owner-native seasonal-cycle, Soak, Tele Soak or visual acceptance.

## Historical source-batch work contract
User approved the full seasonal addon. On 2026-11-02 at09:04 UTC they clarified the target: an experimental build ready for a sacrificial survival playthrough of the actual modpack, not exhaustive release qualification. Pilot seasonal-cycle and two-JVM partial-autumn proofs already obtained permit proceeding with requested feature coverage. Real leaf removal, living dormant wood, one-use randomized seven-day restoration and Codex-generated artwork remain required; no feedback repair loop. Finish production features and document known issues. The latest user clarification, relayed by the progress-audit coordinator at10:41 UTC, is **implementation and UNIT TESTS ONLY**. It supersedes the blanket testing halt only for focused, isolated unit tests and necessary compilation: no game/mod-loader bootstrap, integration/end-to-end/native tests, Forge GameTests, client/server/world launches, loader probes, smoke runs, visual harnesses or qualification campaigns. Do not invoke aggregate tasks that also run prohibited tests. Compilation/assembly is not gameplay verification. Do not deploy while completing this source batch. Stop storage redesign and stress campaigns. Historical gates are follow-up, not playtest prerequisites. Preserve failures honestly. No existing player worlds, fresh distribution or push.

Full implementation requirements live in docs/implementation-contract.md. Record blockers honestly; compilation or synthetic tests are NOT native/visual acceptance. Never mark a gate passing with skipped/zero tests.

## Historical spring-generation source batch — authorized 2026-11-02 11:51 UTC
The edit, test and deployment limits in this section governed that source batch; its first-visibility and generation invariants remain binding.
Source/integration handoff completed13:29 UTC: bounded compilation plus21 isolated units pass (`evidence/build/spring-birth03/`), no game/native/visual acceptance or new JAR packaging. `docs/spring-generation.md` records the pinned pre-publication path, geometry-derived limits, terminal unsupported intents and exceptional clock policy. Existing runtime64/2048 budgets remain; synchronous initial generation work is separately bounded by actual chunk geometry.
The user explicitly authorized newly generated eligible deciduous trees to begin with season-correct foliage, including bare early spring and gradual existing species-specific seven-day leaf-out. This is generation-only provenance, not a repair/reconstruction allowance for old, stripped or burnt trees. Ordinary discovery/chunk reload must not mint new opportunities. Preserve actual intended states, idempotence/restart safety, native support, branches, yields, obstructions and budgets; use a safe worldgen/server boundary. The subsequent HARD user requirement forbids visible leaf generation followed by stripping: apply season-correct foliage BEFORE chunk publication/first visibility, with safely persisted immutable intended-canopy metadata. An event name or pure unit test is not timing proof. A later tick stripping queue alone is unacceptable; report actual blockers, never downgrade to that fallback. Summer-generated trees must not all start bare. Evergreen/UNCHANGED remain native; tropical profiles use the actual eligible biome's wet/dry calendar. Reuse existing blossoms; no storage redesign.

Only `/home/dev/better-content-modpack/config/sereneseasons/seasons.toml` may change in the pack: `starting_sub_season=2` to `1` for NEW worlds. Never reset an existing calendar. No JAR installation/deployment/manifest refresh/distribution/commit/push or player-world changes. Compile and isolated units only, under `/home/dev/.tmp/better-content-gradle.lock`, `--offline --no-daemon --max-workers=2`. No aggregate tasks invoking prohibited native/integration/loader/visual runs.

## Historical parallel ownership
Handed-off GPT-6 assignments for the spring extension (no further edits/runs without a new bounded task):
- /seasonal-coordinator, bettercontent wJ:p2A: shared build/entrypoint/mixin resources/docs and exact pack config above; sole bounded compile/unit runner.
- /seasonal-spring-runtime, bettercontent w11:pF: runtime/**, scheduler/**, mixin/** Java and generation-only ledger changes. Publish pure helper signatures to test owner.
- /seasonal-spring-tests, bettercontent w11:pG: src/test/** only, isolated units; no production edits.

Old seasonal-core/data/art assignments below are historical, released and must not be dispatched. Preserve resource coordination and the four-family-writer limit; do not duplicate another assignment.

- /seasonal-coordinator (Herdr bettercontent wJ:p2A): build files, entrypoint, shared mixin config, native fixture source/test runner, acceptance reports; sole coordinated Gradle runner; native execution is currently prohibited.
- /seasonal-core: src/main/java/com/bettercontent/seasonaltrees/runtime/**, scheduler/**, mixin/** and corresponding src/test/**; notify coordinator of required mixin names/hooks. No shared build/resources edits.
- /seasonal-data: src/main/java/com/bettercontent/seasonaltrees/catalogue/**, catalogue resources, matching tests. The full48-profile catalogue is active; the pilot-only restriction and Gate A prerequisite are historical.
- /seasonal-art: src/main/java/com/bettercontent/seasonaltrees/client/**, network/**, assets/**, art/** and scripts/art_*.py. ALL new art must come through Codex native image generation. Scripts may resize, crop, alpha-key and package, not draw/generate pixel art.

No worker runs Gradle or test JVMs until coordinator grants a bounded run. Read claim files/live agents before changes and create own claim. Use /home/dev/.tmp for temporary data. No SDK installation needed. Keep game tests out of shipping JAR. Require real source identity metadata. Do not touch sibling mods or pack files except the coordinator's exact starting_sub_season change above.

## Initial shared API
Package com.bettercontent.seasonaltrees; entrypoint BetterSeasonalTrees.MOD_ID = "better_seasonal_trees".
Catalogue owner provides immutable SpeciesProfile with speciesId, habit, leafOutStart/leafOutDuration (units 0..12 sub-seasons), shedStart/shedEnd, bloomStart/bloomEnd, autumnColor int, bloomVisual string; habit enum UNCHANGED, EVERGREEN, TEMPERATE, TROPICAL; Json parsing must validate. SeasonalCatalogue.profile(ResourceLocation), all(), revision(); atomic reload listener registered by coordinator. Pilot profiles birch leafOut0..1/3, cherry1/3..2/3, shed8..9 (year spring0 summer3 autumn6 winter9), spruce unchanged. No giant registry dependencies needed for these.
Runtime owner exposes static SeasonalRuntime.register() for Forge event listeners; inspect(ServerLevel, BlockPos) for debug; development testing hooks must not be public production season overrides. Use Serene Seasons actual provider and typed/narrow Mixin access. Collaborate with data owner as necessary. Client art initially can use synced calendar plus pilot leaf identity; must not apply globally to decorative static leaves. Coordinate network contract with runtime owner, no reflection.
