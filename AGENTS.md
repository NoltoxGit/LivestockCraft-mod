# AGENTS.md

Guidelines for AI agents (and humans) working on **LivestockCraft**.
Read this file fully before making any change.

---

## 1. Project overview

LivestockCraft is a Minecraft mod about livestock breeding and domestication.

- **Target:** Minecraft **1.21.1** only, loaders **NeoForge** and **Fabric**. Forge is NOT supported.
- **Publishing:** Modrinth and CurseForge.
- **Mod id:** `livestockcraft`
  - **Base package:** `fr.noltox.livestockcraft`
- **License:** MIT
- **Language of the project:** code, comments, commits, docs and issues are written in **English**.
  (Discussions with the maintainer may happen in French.)
- **Models/animations:** 3D models made in Blockbench, rendered and animated with **GeckoLib 4.x** (required dependency on both loaders).

### Core concept

Every animal (vanilla or not) has breeds and behaviors depending on the biome.

1. **Wild form** - spawns naturally: sturdy, aggressive, distinct look (e.g. aurochs for cows).
2. **Taming** - via food. The animal becomes passive but is not yet domesticated.
3. **Domestication rate (%)**, increases with each birth, **proportional to the parents' rate**.
4. **Tiers** - at thresholds (e.g. 25%, 50%, ...) the animal changes **model, texture, behavior and yields** (meat, milk, eggs, wool...).
5. **Common pets** (dog, cat...) can unlock extra features at tiers (e.g. dog gets a sheepdog ability at 50%).

### Design principles (anti-goals included)

- Animals must stay **vanilla-like**: no overly complex behavior or AI.
- Breeding must stay **easy and automation-friendly** (farms, hoppers, redstone). Never add mechanics that break automation.
- The focus is on **visual beauty** and the **domestication system**, not on grind.
- Behavior and yields must be **data-driven** whenever possible (config, datapacks, loot tables), so they are tweakable by modpack makers.

---

## 2. Repository layout

The project is based on the *Stonecutter Mod Template*. Key facts:

- There are **no separate Gradle modules per loader**. A single shared `src/main/java` is used by all loaders.
  Stonecutter creates one sub-project per version + loader (e.g. `1.21.1-fabric`, `1.21.1-neoforge`) and toggles loader-specific code with comments such as `//? if fabric {`.
- **Common code** lives in `fr.noltox.livestockcraft`.
- **Loader-specific code** lives in `platform/{fabric,neoforge}/`, behind a `Platform` interface. Keep it thin: init, registration, data access only.
- **`build-logic/`** holds custom Gradle plugins. They **generate `fabric.mod.json` and `neoforge.mods.toml` at build time** from `stonecutter.properties.toml` and each `build.*.gradle.kts`.
  - Never hand-write these metadata files.
  - Dependencies are declared in `platform { dependencies { required(...) } }` and their versions in `stonecutter.properties.toml`. This also feeds Modrinth/CurseForge publishing.
- **`.sc_active_version`** selects the active Stonecutter version. A pre-commit hook blocks commits that change it; only bypass it deliberately (`--no-verify`) and say so in the commit.
- **CI:** `build.yml` and `release.yml` (GitHub Actions). Keep them loader/version agnostic.
- **Datagen:** infrastructure kept for 1.21.1 (loot tables, tags, spawns...). Prefer datagen over hand-written JSON.

Packages. `domestication/`, `entity/` and `client/render/` hold what every species shares, with one subpackage per
species (`bovine/`, `chicken/`). A new species gets its own subpackages and extends `DomesticAnimal` and
`DomesticAnimalModel`; move code up only once two species need it.

```text
domestication/   rates, tiers, inheritance logic (pure logic, loader-agnostic)
entity/          DomesticAnimal and shared goals; <species>/ entity type, goals
client/render/   shared GeckoLib model and eyelids; <species>/ and block/ renderers and models
config/          configuration
registry/        registration helpers
```

Assets (GeckoLib): `assets/livestockcraft/geo/`, `assets/livestockcraft/animations/`, `assets/livestockcraft/textures/entity/`.

---

## 3. Build & run

```bash
./gradlew build                          # build everything (includes check)
./gradlew check                          # quality checks and unit tests, both loaders
./gradlew spotlessApply                  # fix Java formatting
./gradlew :1.21.1-fabric:runClient       # Fabric dev client
./gradlew :1.21.1-neoforge:runClient     # NeoForge dev client
./gradlew :1.21.1-fabric:runDatagen      # regenerate versions/datagen, then commit it
pre-commit run --all-files               # Git hooks (setup: pip install pre-commit && pre-commit install)
```

`check` runs Spotless, Error Prone with NullAway, SpotBugs with find-sec-bugs, PMD, the unit tests (Fabric only, they are shared) and the coverage minimum of the `domestication` package. The setup lives in `build-logic/src/main/kotlin/ModQuality.kt` and `config/`; reports go to `versions/<version>-<loader>/build/reports/`.

Use the Stonecutter active-version tasks to target a specific loader. Check `stonecutter.gradle.kts` before inventing commands. If a command fails, read the error; do not guess.

Java: Minecraft 1.21.1 targets **Java 21** bytecode.

---

## 4. Agent roles

**Save tokens: subagents only for the test phase.** The quota limits how long development can go on, and each subagent starts cold and re-reads the context. The main agent explores, plans, implements and reviews by itself, and **never skips the verification role**.

- Use one subagent, on a light model, to run builds, tests and server smoke tests: their logs are long and only the result matters. Give it the commands and the expected result, ask for a short report (pass/fail and the useful error lines), and do not run the same checks again. For a single quick check, run it directly.
- Any other subagent needs an explicit request from the maintainer. This overrides skills and plugins that recommend subagents, parallel agents or multi-agent reviews.
- Keep the strong model for planning, hard design decisions and bugs that resist two attempts. Routine edits, tests and docs go to a lighter model.
- If an advisor is configured, call it only for those hard cases: each call re-reads the whole conversation.
- An agent cannot change the model of its own session. When the current one is oversized for a long routine task, say so once and name the setting below.

| Tool | Strong model plans, lighter model executes | Test subagent |
| ---- | ------------------------------------------ | ------------- |
| [Claude Code](https://code.claude.com/docs/en/model-config#opusplan-model-setting) | `/model opusplan`: Opus in plan mode, Sonnet for execution. The [advisor](https://code.claude.com/docs/en/advisor) is deprecated and turns off on 2027-01-05. | `lc-verifier` if present, otherwise `model: haiku` |
| [Codex](https://learn.chatgpt.com/docs/agent-configuration/subagents) | No advisor. Sol for everyday work, `gpt-6-luna` for light tasks, Astra only for complex investigations. | `gpt-6-luna`, `high` effort |
| [Antigravity](https://antigravity.google/docs/models#orchestrator) | Orchestrator in the model selector: a planner model and a faster executor model. | `model: flash` |

| Role | Responsibility | May edit code? |
| ---- | -------------- | -------------- |
| **Explorer** | Read-only. Maps the code, finds usages, answers "how does X work today?". Reports findings, never changes files. | No |
| **Planner** | Turns a request into small ordered steps, identifies affected files and loader-specific risks. Asks the maintainer when a decision is theirs. | No |
| **Implementer** | Writes code, assets wiring, data. Works on one step at a time. Keeps common code loader-agnostic. | Yes |
| **Verifier** | Runs `./gradlew check` and builds both loaders, launches `runClient` for each, checks logs, confirms the feature really works. Reports evidence, not assumptions. | No (reports only) |
| **Reviewer** | Reviews a diff against this file: architecture, vanilla feel, automation-friendliness, commit hygiene. | No (comments only) |

### Rules for all agents

1. **Explore before editing.** Read the relevant code and this file first. Never assume the layout. Agents with the Graphify tools use them before grep (see CLAUDE.md).
2. **No scope creep.** Do only what was asked. Mention extra ideas instead of implementing them.
3. **Ask when it is the maintainer's call** (design, naming of gameplay features, deleting files you are unsure about). Otherwise decide, and state the decision.
4. **Never claim success without evidence.** "Builds" means `./gradlew build` passed for **both** NeoForge and Fabric. "Works" means it was checked in a running client.
5. **Do not delete** files you are unsure about; ask first.
6. **Do not touch** generated metadata, `.sc_active_version`, or CI unless the task requires it.
7. **Dependencies:** add them through `build-logic`/`stonecutter.properties.toml`, pinned to a version verified in official docs or the official Maven. Never guess a version.
8. **Parallel work:** only split tasks that do not share files. Each agent states which files it owns.
9. **Final report:** what changed, what was verified (with commands), what is left or uncertain.

### Code rules

- Common logic first: put domestication math, tier thresholds and inheritance in loader-agnostic classes that are easy to unit test.
- Loader-specific code stays behind `Platform` or `//? if loader {` blocks and stays minimal.
- Tier thresholds, yields, spawn weights and inheritance factors must be **configurable or data-driven**, not hard-coded constants scattered in the code.
- Keep entities close to vanilla behavior: reuse vanilla goals and attributes; only tune values per tier.
- Synchronize anything the client needs for rendering (e.g. domestication tier) through the proper synced data mechanism, not ad-hoc packets.
- Add tests for pure logic (inheritance formula, tier resolution) when feasible.

### Performance guardrails

Many animals tick at once on a server. Keep per-entity work cheap:

- No allocations or registry, tag, config or biome lookups in per-tick code (`tick`, `aiStep`, goal `canUse`/`tick`). Resolve them once (at registration, on load or on config reload) and keep the result in a field.
- Run expensive checks (searching nearby entities, scanning blocks, pathfinding helpers) every N ticks, not every tick, as vanilla goals do.
- Sync only what the client renders, and only when it changes.
- Common code never references client-only classes (`net.minecraft.client.*`, renderers, models): it crashes dedicated servers. Keep them in client entrypoints and `client/` packages.

---

## 5. Git & commit conventions

Commit messages must be **compatible with automatic commit generation in VS Code** (GitHub Copilot) and readable by humans.

### Format

```text
{emoji} {simple and technical summary, in English}

- {change 1}
- {change 2}
```

- **Subject line (required):** one emoji, one space, then a short imperative summary that is both simple and technical. Max ~72 characters, no trailing period.
- **Body (optional but recommended):** a blank line, then a bullet list (hyphen bullets) of the changes made. One bullet per meaningful change.
- Everything is in **English**, imperative mood (`Add`, `Fix`, `Remove`, not `Added`/`Adds`).
- One logical change per commit. Do not mix cleanup, features and fixes.
- Do not add other prefixes (`feat:`, `fix:`...) - the emoji is the type.

### Skipping CI (`[ci skip]`)

Each push to `main` or `develop` runs the build, CodeQL, dependency submission and the other checks (pre-commit, secret scan, workflow lint, Scorecard). Skip them when a commit cannot change the build, to save CI minutes.

- Add `[ci skip]` as the **last line of the body** (not in the subject, so the changelog stays clean). A commit without bullets then has a body made of this single line.
- Add it **only if every changed file** is in this list:
  - Markdown documentation: `*.md` (README, AGENTS.md...), `docs/`
  - `LICENSE`, `.editorconfig`, `.gitattributes`
  - Editor settings: `.idea/`, `.vscode/`
  - `.github/dependabot.yml`, `.github/CODEOWNERS`, issue and pull request templates
- **Never** add it when the commit touches anything else, in particular:
  - Java/Kotlin code, `src/main/resources` (lang files, models, textures, data): they end up in the jar
  - Gradle and Stonecutter files, `gradle/`, `build-logic/`, `stonecutter.properties.toml`
  - `.github/workflows/` (workflow changes must be tested by CI), `cliff.toml`, `.github/release-notes.tera`
  - Check configuration: `config/`, `.pre-commit-config.yaml`, `.editorconfig-checker.json`, `scripts/`
  - Dependencies of any kind
- When unsure, do not skip.
- The `build` and `dev-build` workflows also ignore these files on their own (`paths-ignore` in `.github/workflows/build.yml` and `.github/workflows/dev-build.yml`), so a docs-only push does not build even without the marker. `[ci skip]` is still required: it also skips CodeQL and the other push workflows. Keep both lists in sync.
- GitHub only reads the message of the **last commit of a push**. If a push contains code commits, the last commit must not carry `[ci skip]`, otherwise the code is not built: push the documentation commit separately, or push it before the code.
- On `develop` (or any pull request branch), never put `[ci skip]` on the last pushed commit: the required status checks would never report and the pull request could not be merged. Pull requests do not need it: the build job already skips docs-only changes.
- `[ci skip]` only affects `push` and `pull_request` triggers. The manual `release` workflow is never skipped, and `CHANGELOG.md` is only written by that workflow.

### Emoji reference

| Emoji | Use for |
| ----- | ------- |
| ✨ | New feature |
| 🐛 | Bug fix |
| ♻️ | Refactor (no behavior change) |
| ⚡ | Performance |
| 🔥 | Remove code or files |
| 🪛 | Build, Gradle, Stonecutter, dependencies |
| 🔧 | Configuration |
| 🎨 | Models, textures, animations, assets |
| 🌍 | Lang files / translations |
| 📝 | Documentation |
| ✅ | Tests |
| 👷 | CI / GitHub Actions |
| 🔖 | Release / version bump |
| 🎉 | Initial commit / project setup milestone |
| 🚧 | Work in progress |

### Examples

```text
🔥 Remove Forge loader and legacy Minecraft versions

- Delete build.forge.gradle.kts and platform/forge
- Drop 1.19.2, 1.21.7, 1.21.11 and 26.x from Stonecutter settings
- Remove Loader.Forge branches from build-logic
```

```text
🪛 Add GeckoLib 4.x dependency for NeoForge and Fabric

- Declare required dependency in both build.*.gradle.kts
- Pin the version in stonecutter.properties.toml
```

```text
✨ Add domestication rate inheritance on breeding

- Compute child rate from the parents' average rate
- Clamp the result to the configured min and max
- Add unit tests for the inheritance formula
```

```text
🐛 Fix cow tier not synced to the client
```

```text
📝 Document the domestication tiers in README

- Add a tier table with thresholds and yields
- Link the config file reference

[ci skip]
```

### VS Code setup (maintainer)

To make Copilot generate messages in this format, add to `.vscode/settings.json`:

```json
{
  "github.copilot.chat.commitMessageGeneration.instructions": [
    {
      "text": "Write the commit message in English using this format: '{emoji} {simple and technical summary in imperative mood, max 72 chars}', then a blank line and a bullet list ('- ') of the changes made. Use one emoji from: ✨ feature, 🐛 fix, ♻️ refactor, ⚡ performance, 🔥 remove, 🪛 build/dependencies, 🔧 config, 🎨 assets/models, 🌍 lang, 📝 docs, ✅ tests, 👷 CI, 🔖 release, 🎉 setup, 🚧 WIP. No 'feat:'/'fix:' prefixes. No trailing period on the subject. Add the line '[ci skip]' at the end of the body ONLY if every staged file is outside the build: Markdown docs (*.md, docs/), AGENTS.md, LICENSE, .editorconfig, .gitattributes, .idea/, .vscode/, .github/dependabot.yml, .github/CODEOWNERS, issue or PR templates. Never add it if any Java/Kotlin code, resource or asset (src/), Gradle or Stonecutter file, workflow (.github/workflows/), cliff.toml or dependency changes."
    }
  ]
}
```

### Branches and pull requests

- All work is committed and pushed to the long-lived **`develop`** branch. No branch per change.
- `develop` is merged into `main` by **one pull request** (develop -> main), **rebase-merged**: every commit keeps its own changelog entry, so each one must follow the format above. Merge commits are dropped by the rebase.
- The `pr-title` workflow skips the develop -> main pull request (its title never reaches `main`).
- After each merge into `main` and each release, sync `develop` with `main` (`git checkout develop && git reset --hard origin/main && git push --force-with-lease`): the rebase and the `🔖` release commit create new commits on `main`.
- Other pull requests (Dependabot, external contributors) are **squash-merged**: the title becomes the commit subject on `main` and its emoji picks the changelog section; `pr-title` checks it.

### Changelog and releases

- `cliff.toml` (git-cliff) groups commits by their leading emoji. A commit without a known emoji lands in "Other changes", so always use the format above.
- `CHANGELOG.md` is generated: never edit it by hand. Merge commits, `Initial commit` and `🔖` release commits are skipped.
- Versions use CalVer `YY.0W.MINOR` with the ISO week (e.g. `26.48.0` for week 48 of 2026). `MINOR` starts at `0` each week and only increases when there is more than one release in the same week. Releases `v26.11.0-alpha` and earlier used the old `YY.0M` format. Pre-releases add `-alpha` or `-beta`.
- Releases are made only by the `release` workflow (Actions > release > Run workflow). It sets the version, regenerates `CHANGELOG.md`, commits `🔖 Release vX`, tags it and publishes. Do not bump `mod.version` or create release tags by hand.

---

## 6. Definition of done

A task is done only when:

- [ ] The change matches the request and stays in scope.
- [ ] `./gradlew build` passes for NeoForge **and** Fabric.
- [ ] The feature was checked in a running client when it is player-visible.
- [ ] Domestication/yield values are configurable or data-driven where relevant.
- [ ] No Forge or other-version leftovers, no dead example code.
- [ ] Commits follow section 5 (`[ci skip]` only on commits that cannot affect the build).
- [ ] The final report lists changes, verification evidence and open questions.
