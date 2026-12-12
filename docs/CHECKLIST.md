# WallosMobile — Build Checklist

The executable companion to [`IMPLEMENTATION_PLAN.md`](./IMPLEMENTATION_PLAN.md). The plan holds
the *why*; this file holds the *what next*. Every step is written to be doable in one fresh
context, with no memory of previous sessions.

**Progress:** M0 `7/7` · M1 `11/11` · M2 `7/7` — **v1 done** · M3 `12/12` — **Phase 2b done** ·
M4 `5/5` — **Phase 2c done** · M5 `6/6` — **M5 done** · M6 `2/2` — **M6 done** · M7 `9/9` ·
M8 `4/4` — **M8 done** · M9 `9/9` — **M9 done** · M10 `9/9` — **M10 done** · M11 `1/1` —
**M11 done** · M12 `3/3` — **M12 done** · M13 `2/2` — **M13 done** · M14 `2/2` — **M14 done** ·
M15 `4/4` — **M15 done** · M16 `5/5` — **M16 done** · M17 `8/8` — **M17 done** · M18 `2/2` —
**M18 done** · M19 `2/2` — **M19 done** · M20 `4/4` — **M20 done** · M21 `3/3` — **M21 done** ·
M22 `1/1` — **M22 done** · M23 `1/1` — **M23 done** · M24 `1/1` — **M24 done** · M25 `1/1` —
**M25 done** · M26 `1/1` — **M26 done** · M27 `5/5` — **M27 done** · M28 `11/11` — **M28 done** · M29 `7/7` — **M29 done**
**Current step:** none — M29 done; nothing unticked. Previously: 29.7 done 2026-12-11 — focus is restored only to a field that was on screen, so a focused field scrolled away no longer pulls the editor back. Before that: 29.6 done 2026-12-11 — `verticalScroll` on Settings, About, Interface and Startup screen; all reach their last item in folded landscape. Before that: 29.5 done 2026-12-11 — three foldable screenshots (`art/play-foldable/`) uploaded to Play Console by gregory; revisit #6 closed. Before that: 29.4 done 2026-12-11 — Tier 3 sign-off pass on the tablet and both foldables; findings 8–11 pass, two new gaps (four screens that don't scroll, and 29.3's focus restore moving the scroll). Before that: 29.3 done 2026-12-11 — `rememberRestoreFocusModifier` on every free-typing field, so the keyboard comes back after a rotation or fold. Before that: 29.2 done 2026-12-11 — the shell's top bar is always laid out, so a restored `verticalScroll` isn't clamped by a 64 dp-taller first frame. Before that: 29.1 done 2026-12-11 — picker open flags `rememberSaveable`, device test plus a tablet rotation pass. Before that: M28 (custom request headers, plan §4.5b) done 2026-10-27, all eight steps on one branch/PR; 28.8's device pass confirmed both login paths with and without the header, logos, the Settings edit and no regression on `:8282`. 28.9 (2026-10-28, user review of PR #107) moved the login-screen header editing onto the Settings screen, opened from a login button; 28.10 (2026-10-30) added Android 17's `ACCESS_LOCAL_NETWORK`, found by testing that PR on a real phone; 28.11 moved `Json` into DI. Previously: M27 done 2026-08-15. 27.5 closed
2026-08-15: device pass on `Medium_Phone_API_36.1`. Enabled TalkBack
(`com.google.android.marvin.talkback/com.google.android.marvin.talkback.TalkBackService`, found via
`dumpsys package`'s Service Resolver Table — see `docs/EMULATOR_TESTING.md`) and, since a headless
session can't hear audio, verified via `uiautomator dump`'s accessibility-node tree instead (the
same tree TalkBack itself reads): confirmed `content-desc="Menu"`/`"Back"` on `WallosTopAppBar`
(27.1) and confirmed all three `toggleable` rows (`SubscriptionEditorScreen`'s three switches,
`CrashReportingRow`, `PaymentMethodEditorScreen`'s `Enabled` row — 27.2) collapse to a single
`checkable="true" clickable="true"` node with `checked` matching the on-screen state, rather than
two separate nodes. Focus order (drawer opens with the current screen pre-focused, pushed screens
focus Back) read sensibly throughout. Separately, `font_scale 1.3` screenshots of Dashboard,
Subscriptions list, the editor and Settings/Interface found one real bug:
`InterfaceScreen.kt`'s `CrashReportingRow` Column had no `Modifier.weight(1f)`, so its two-line
description text wasn't constrained to leave room for the `Switch` and the wrapped text collided
with it at 1.3x scale — a one-line fix (added the `weight(1f)`), confirmed clean on-device after a
rebuild. `docs/revisit.md` gained one unrelated finding surfaced by the same pass: the Subscriptions
list's `LazyColumn` has no bottom `contentPadding` to clear the FAB, so the last row can render
underneath it (reproduces at any font scale, not layout-break-worthy to fix inline here — needs a
deliberate clearance value, not a guess). `docs/EMULATOR_TESTING.md` gained the TalkBack service
component name and the first-enable notification-permission-dialog gotcha; the generic
enable/disable/touch-exploration/dump-as-audio-substitute technique went into the shared
`emulator-testing` skill (`agentic-grappim`, left uncommitted for review). 27.4 closed 2026-08-15:
two new `androidDeviceTest`s in `feature:subscriptions:ui`. `WallosTopAppBarMenuTest.kt` renders
`WallosTopAppBar` directly (the
module has no other way to reach the drawer shell that actually hosts it) with
`NavigationIconConfig.Menu` and asserts `onNodeWithContentDescription` finds the now-localized
string — the 27.1 regression check. `SubscriptionEditorSwitchRowTest.kt` renders
`SubscriptionEditorContent` (now `internal`, same precedent as `SubscriptionsContent`) with
`notify = true`, asserts the row found by its label text is a single merged node via `assertIsOn`,
then `performScrollTo().performClick()`s it and asserts `onNotifyChange(false)` fired — the 27.2
regression check, proving both the merge and that the whole row is the hit target. The scroll
turned out to be load-bearing: `performClick` dispatches a real on-screen touch, and the notify row
sits below the fold in this long form, so the first run failed with the callback never firing until
`performScrollTo()` was added before it (`assertIsOn` needed no such fix, since a semantics
assertion reads state regardless of what's actually on screen). `./gradlew
:feature:subscriptions:ui:connectedAndroidDeviceTest` (10/10) and `./gradlew detekt ktlintCheck`
both pass. 27.3 closed 2026-08-15: a new `uikit` commonTest, `ContrastTest.kt`,
computes WCAG relative-luminance contrast directly from the `Color.kt` palette constants for all
ten on-color/color pairs across both `LightColorScheme` and `DarkColorScheme` (20 total) and
asserts each is `>= 4.5:1`. All twenty already pass — no `Color.kt` change needed; ratios ranged
5.46:1 (dark `surfaceVariant`/`onSurfaceVariant`, the tightest) to 16.73:1 (light
`surface`/`onSurface`). `./gradlew :uikit:testAndroidHostTest --tests
"com.grappim.wallosmobile.uikit.ContrastTest"` and `detekt ktlintCheck` both pass. 27.2 closed
2026-08-15: `InterfaceScreen.kt`'s `CrashReportingRow`,
`SubscriptionEditorScreen.kt`'s `SwitchRow` and `PaymentMethodEditorScreen.kt`'s `SwitchRow` now
put `Modifier.toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)` on
the `Row` and set the inner `Switch`'s `onCheckedChange` to `null`, matching the `RadioButton`
rows' `selectable` pattern. `detekt ktlintCheck` plus the three touched modules'
`testAndroidHostTest` all pass. 27.1 closed 2026-08-15: `uikit` now depends on `:strings`
(`implementation(projects.strings)`, matching every `feature:*:ui` module's own line), and
`WallosTopAppBar`'s two bare `"Back"`/`"Menu"` content-description literals are now
`stringResource(RString.uikit_back_content_description)` /
`stringResource(RString.uikit_menu_content_description)`, backed by two new entries in
`strings/src/commonMain/composeResources/values/strings.xml`. `:uikit:compileKotlin` and
`detekt ktlintCheck` both pass. 26.1 closed 2026-08-14: a new `detekt-rules`
module ports `UnstableCollectionInUiState` to a real detekt `Rule` (`UnstableCollectionInUiStateRule`,
registered under a new `WallosMobile` ruleset id), wired into every module via `configureLinting()`
the same way `composeRules-detekt` is — closing `docs/revisit.md` #1, since a `detektPlugins` rule
runs against the *consuming* module's own source, unlike the `:lint-rules` `lintChecks` version it
replaces. Verified live: a scratch `List<String>` planted in a real `feature:subscriptions:ui`
`*UiState` class was caught by `:feature:subscriptions:ui:detekt` (the module the old check
couldn't reach), and the same violation planted directly in `androidApp` was caught by
`:androidApp:detekt` too. `:lint-rules` is deleted (module, `settings.gradle.kts` entry, its
`android-tools-lint-*`/`androidToolsLint` `libs.versions.toml` entries, and its `lintChecks` line
in `Quality.kt`) — the recommendation in this step's own text, confirmed rather than assumed via
the verify above. 25.1 closed 2026-08-14: a new
`lint-rules` module adds one custom Android Lint detector (`UnstableCollectionInUiState`,
`List`/`MutableList` in a `*UiState` class or a public `@Composable` param), wired into every
module via `configureLinting()`. Landed alongside two unrelated pre-existing bugs it exposed and
fixed — `lint.abortOnError` had been `false` since the project's first commit, so
`lintFdroidDebug`/`lintGplayDebug` had never once failed a build on any real lint error despite
21.1 wiring them into CI; and 24.1's module-boundary check false-positived on AGP's own
`:composeApp -> :composeApp` self-dependency, which had been failing CI unnoticed since 24.1
itself. One real gap found and not closed: a dependency module's own `lintChecks` findings don't
reach a consuming app's report under AGP 9.3.1's KMP-library plugin, so the new detector currently
only guards `androidApp`'s own source, not the `feature:*:ui`/`composeApp`/`uikit` code it exists
for — filed as `docs/revisit.md` #1. See 25.1's own `Note:` for the full account.
24.1 closed 2026-08-14: the root
`build.gradle.kts` now enforces three module-boundary rules from `CLAUDE.md`'s Architecture section
as a real `GradleException` at configuration time (nothing depends on `:androidApp`, only
`:androidApp` depends on `:composeApp`, `:core:storage` never depends on any `feature:*:domain`),
ported from `duckduckgo-Android`'s own `subprojects { incoming.beforeResolve { ... } }` mechanism.
A fourth candidate rule ("no `androidMain` in feature modules") turned out not to hold — two
feature modules legitimately have one for real `expect`/`actual` implementations — and was dropped
from scope; see 24.1's own `Note:` for the full correction. 23.1 closed 2026-08-13:
`WallosEnvelopeParser`'s two `ERROR`-with-throwable catch blocks now log the real exception at
`WARN` (local Logcat only) and a scrubbed, body-free exception at `ERROR` (the one
`CrashlyticsTree` forwards) — closes the raw-response-body-to-Crashlytics leak found while
reviewing `docs/security/`-adjacent DDG infra. Two new regression tests confirm a planted marker
string reaches the `WARN` entry but not the `ERROR` one. 22.1 closed 2026-08-13: a third
button on the About screen ("Report an issue / suggestion") opens
`https://github.com/Grigoriym/Wallosmobile/issues`, same `LocalUriHandler` pattern as the existing
Project/Privacy Policy buttons. Verified on-device. 21.3 closed 2026-08-13:
`.github/workflows/guardrails.yml` now loops the five workflow YAML files through the same
`js-yaml` parse CLAUDE.md documents as a manual check, failing the job on a parse error. Verified
locally: all five real files parse clean, a deliberately-broken scratch copy fails with a non-zero
exit. (Removed with `guardrails.yml` after v1.2.0 — plan §3.6.)
21.1 closed 2026-08-12: `lintFdroidDebug` and
`lintGplayDebug -PgplayBuild` now run as CI steps in `.github/workflows/ci.yml` right after
"Run detekt and ktlint"; `androidApp/build.gradle.kts` gained a `lint { disable += ... }` block
trimming the two Renovate-redundant checks (`NewerVersionAvailable`, `GradleDependency`) — both
lint tasks re-verified clean (`BUILD SUCCESSFUL`, 0 errors) after the trim. 20.4 closed
2026-08-12: `kotlinx.datetime.LocalDate` trust-listed via a new `config/compose/stability_config.conf`
+ `configureComposeStabilityConfig()`, called unconditionally (never gated behind
`-PcomposeStabilityReport`) from the same three call sites `configureComposeStabilityReports()` uses
— see 20.4's own `Note:` for the module-list reasoning and the re-scan confirmation
(composables-with-unstable-parameters down to the single remaining `SavedStateConfiguration` entry).
20.3 closed 2026-08-12: new `wallosmobile.kmp.library.stability`
convention plugin (Compose Kotlin compiler subplugin only, `compileOnly compose-runtime`) applied
to `core/domain`, `feature/paymentmethods/domain` and `feature/subscriptions/domain` — the re-scan
confirmed no straggler beyond those 3 and the unstable-composable-parameter count dropped to just
the 2 independently-unstable foreign-type entries. 20.2 closed 2026-08-12: ran the aggregator
across all 15 targets, wrote `docs/compose/stability-reports.md`, and found the same domain-model
gap TaigaMobileNova hit, on a smaller scale (3 domain modules, not 11) — scoped as 20.3 rather than
filed to `docs/revisit.md`, at the user's choice. 20.1 closed 2026-08-12:
`configureComposeStabilityReports()` wired into both `KmpLibraryComposeConventionPlugin.kt` and
`AndroidApplicationConventionPlugin.kt` right after their `org.jetbrains.kotlin.plugin.compose`
apply — see 20.1's own `Note:` for the two extra report artifacts (`android/` subdir,
`*-composables.csv`) the plan doc didn't mention. M20 decomposed 2026-08-12, ported from
`TaigaMobileNova/docs/compose/`'s own same-day work. 19.2 closed 2026-08-12: `feature:subscriptions:ui`'s list screen now has real matrix
coverage — 8 instrumented tests across `SubscriptionsScreenTest` (loading/failed/empty/no-match/
loaded, the four `when`-block branches plus the ordinary case) and two new files,
`widgets/StaleBannerTest.kt`/`widgets/ConversionBannerTest.kt`, covering the two banners directly.
See 19.2's own `Note:` for a step-prose correction: the checklist text names `isStale` as one of the
four `SubscriptionsContent`-`when`-block states, but the block's real branches are `isLoading`,
`isFailed`, `isEmpty`, `isNoMatch` — `isStale` draws the banner alongside the rows with no branch of
its own, and is covered by the separate `StaleBannerTest` instead, matching what the step's very
next sentence already said. All 8 tests passing on-device (`Medium_Phone_API_36.1`). **M19 is done**
— both steps archived to `archive/CHECKLIST-DONE.md` in this same commit. 19.1 closed 2026-08-12:
`feature:subscriptions:ui`'s
`androidDeviceTest` source set is wired for Compose UI tests (same `withDeviceTestBuilder
{ sourceSetTreeName = null }` shape as 3.3's Room DAO suite), one test passing on-device against
`SubscriptionsContent` (now `internal`) rendering the empty state — see 19.1's own `Note:` for the
two artifact-resolution gotchas (the correct `ui-test-junit4`/`ui-test-manifest` coordinates, and a
transitively-pulled `espresso-core:3.5.0` crashing on this AVD's API 36 until forced to 3.7.0). 18.2 closed 2026-08-11: the Settings →
Trusted certificates screen shipped, verified end-to-end on-device against a throwaway TLS front —
see 18.2's own `Note:` for the full on-device trace (accept a real TOFU prompt, revoke it from the
new screen, confirm the same host re-prompts on the next connection). `docs/revisit.md` #1 (filed
during 17.3) is now deleted — the gap it filed is closed. 18.1 closed 2026-08-11: `TrustedCertStorage`
now stores the full `PendingCertTrust` JSON-encoded (was a bare `host|fingerprint` string) and
gained `getAllFlow`/`untrust`, matching TaigaMobileNova's own shape — see 18.1's own `Note:` for the
dependency-edge fallout (`core:storage` → `core:domain`, `:testing` → `core:domain`). M18 decomposed
2026-08-11 straight from `docs/revisit.md` #1: `TrustedCertStorage` had no way to list or revoke an
accepted TOFU pin short of clearing all app data. Picked over the Compose UI test setup M17 left
queued in "To review" because the user asked for this one directly; that stays next. 17.8 (Resilience) closed 2026-08-11: confirmed N/A,
even faster than Taiga's own task 7 — no OAuth flow anywhere in the app and no
`client_secret`/`CLIENT_SECRET`/`client_id` in source, `build-logic`, or the version catalogue.
`docs/security/masvs.md`'s header rewritten to state all eight MASVS categories were addressed
(seven reviewed in full, RESILIENCE excluded with its reasoning inline — no vendor asset for the
device owner to be the adversary of, since the user self-hosts the server this client talks to). No
code changed. **M17 is done** — all eight MASVS v2 categories reviewed, register created and
complete, no Open findings anywhere in it; one real gap (TOFU pin revocation) filed as
`docs/revisit.md` #1 rather than fixed inline. 17.7 (Privacy) closed 2026-08-11: all four MASVS-PRIVACY
controls Accepted, no Open findings. Both declared permissions (`INTERNET`,
`ACCESS_NETWORK_STATE`) trace to real call sites, no analytics/ad-ID dependency anywhere in the
catalogue. Crash-reporting disclosure confirmed structurally real (fdroid's `CrashReporterImpl`
is a total no-op and the settings toggle is absent, not disabled, on that flavor; both
`PRIVACY_POLICY*.md` docs mirror the split). `ApiKeyStorage.clear()` deletes all three Room tables
the app has before removing the key, confirmed at all three call sites (disconnect, both login
paths) — no account's cache survives into the next login. No code changed. 17.6 (Code quality)
closed 2026-08-11: all four MASVS-CODE
controls Accepted, no Open findings. `minSdk = 24` ported from TaigaMobileNova's own catalogue at
this project's first commit, no independent rationale documented (same absence Taiga's own row
recorded). `renovate.json`'s `osvVulnerabilityAlerts` still set (since M14); GitHub's native
Dependabot alerts confirmed OFF (`vulnerability-alerts` → 404), an optional separate lever, not
required. `WallosEnvelopeParser` is the app's only JSON config, already tolerant
(`ignoreUnknownKeys`/`isLenient`). Both `LocalUriHandler.openUri()` call sites (`AboutScreen.kt`)
resolve to fixed `RString` resources, never user/server-supplied text — doesn't reproduce Taiga's
own scheme-allowlist finding since nothing here feeds untrusted text into `openUri` today. No code
changed. 17.5 (Platform) closed 2026-08-11: IPC surface is `MainActivity`
alone (only component in either manifest, plain `MAIN`/`LAUNCHER`, no deep link); password field
has a working Show/Hide toggle, hidden by default. `FLAG_SECURE` decided with the user directly
rather than assumed: they don't want it — same reasoning as Taiga's maintainer, since it would
block screenshots app-wide on a single-`Activity` app they use themselves, not just on login —
recorded Accepted. No code changed. 17.4 (Authentication) closed 2026-08-11: login bridge reviewed
clean — password lives only in an in-memory `MutableStateFlow`, never persisted or logged, sent
once as a form-body param over the same `RedactingLogger`-covered engine; scrape target confirmed
always the user's own configured host (`BaseUrlProviderImpl` reads the same `ServerUrlStorage`
value `SetupRepositoryImpl` saves before any web call); no `WebView` anywhere, so RFC 8252 doesn't
apply; AUTH-2/3 re-confirmed N/A (no biometric anywhere). One design tradeoff recorded Accepted:
`LoginThrottle`'s backoff is client-side only, since Wallos itself enforces no lockout. No code
changed. 17.3 (Network) closed 2026-08-11: `CompositeTrustManager`
reviewed against all three `kmp-checks.md` TOFU questions — falls through to the platform default,
requires a hostname match before ever offering trust, pins per-`(host, fingerprint)` not per-host,
still checks expiry on a pin hit, only activates from an explicit user Confirm tap — all backed by
existing `CompositeTrustManagerTest` cases, no gap. `usesCleartextTraffic="true"` recorded as
Accepted: the API key does cross an `http://` instance in the clear (form-body, never a URL param),
bounded by `RedactingLogger` and the existing login-screen cleartext warning. One real, non-security
gap found: no in-app way to revoke an accepted TOFU pin — filed `docs/revisit.md` #1 (new file), not
fixed (needs a new storage method + UI screen, not small/isolated). No code changed. 17.2
(Cryptography) closed 2026-08-11: `KeystoreSecretCipher`'s
`KeyGenParameterSpec` reviewed clean — AES/GCM, no padding, 128-bit tag, IV reuse not just
defaulted-away but platform-*enforced* against (no `setRandomizedEncryptionRequired(false)`, no
IV ever supplied by the code), key never exported, no key/secret literal anywhere in source/
build-logic/version catalogue. One real gap needing a device, not a source read — key size isn't
pinned via `.setKeySize()` — added to the Needs-a-device table. No code changed. 17.1 (Storage)
closed 2026-08-11: `docs/security/masvs.md`
created, both leads from the milestone preamble resolved as **Accepted deviations**, not Open
findings — the `allowBackup`/no-extraction-rules gap is bounded by the cipher already in place
(ciphertext-only file, Keystore key doesn't travel with a backup), and `ServerUrlStorageImpl` holds
only a bare URL. No code changed. M16 done; the "TaigaMobileNova recently did a security review"
"To review" entry (filed 2026-08-10) was investigated 2026-08-11 and decomposed into M17 — see the
milestone's own preamble below for what that investigation found (short version: Taiga's MASVS
register mechanics apply directly and WallosMobile starts from a better position on Storage/Crypto/
Network than Taiga did; Taiga's *testing* overhaul doesn't transfer as-is — no `jvm()` target here
for its `jvmTest`-based Compose UI test technique to attach to — so a testing-setup milestone is
next after M17, not folded into it).
Previous **Current step** note on 16.5 moved to `archive/CHECKLIST-DONE.md` with the rest of M16
(M16 shipped `gplay`-only crash reporting and a Play In-App Update prompt; see the archive for all
five steps' full detail).

---

## How to use this file

1. Start a fresh session.
2. Say: **"Read `docs/CHECKLIST.md` and do step N."**
3. When it passes its *Verify* line: tick the box, update **Current step** above, add a one-line
   note under the step if anything deviated from the plan.
4. Commit, PR into `dev`, merge once checks pass (Ground rules below). Clear context. Repeat.

**Rules:**
- Never start a step whose dependencies aren't ticked.
- If a step turns out to be wrong or too big, don't push through — amend it here, note why, and
  say so. The checklist is the source of truth for what's left.
- Notes are for surprises that affect *later* steps (an API that behaved differently, a version
  that had to change). Not a work log.
- **Tick a step in place; move it out when its milestone closes.** A ticked step goes to
  `archive/CHECKLIST-DONE.md` verbatim, in one move per milestone — not one per step, which would
  put a file rename in every commit. **The move rides in the same commit as the closing step
  itself** (confirmed from git history — M8's archival is inside 8.4's own commit, not a follow-up
  one), so the session that ticks the last box also does the move, in the same pass.

## Ground rules (apply to every step)

**`CLAUDE.md` at the repo root holds the coding conventions** — KMP/DI/nav3 rules, Compose rules,
error handling, strings, and the think-before-coding / simplicity / surgical-changes guidelines.
It loads automatically; don't duplicate it here. Checklist-specific rules only:

- Do **exactly** the step. Don't pull work forward from a later step because it's convenient.
- **A step's prose is a sketch; `CLAUDE.md` is the spec.** Where they disagree, the convention
  wins and the step's `Note:` records the override — this has now happened four times (1.10 and
  2.3 on "fakes go in `:testing`", 3.1 on "seed from `ServerUrlStorage`", which would have been a
  `ui` → `core:storage` reach past this feature's own repository, and 3.3 on "entities mirror the
  domain model", which taken literally would have put a `feature:*:domain` dependency inside
  `core:storage`). The steps were written before
  the code existed; the rules were written from it.
- **A step that says it already checked an API still gets checked.** 4.5's text carried "the API
  confirmed against the artifact on disk … no need to read Coil's sources", and both API claims in
  it were wrong — the factory's Kotlin name (`KtorNetworkFetcher.factory` is a `@JvmName`) and
  `AsyncImage`'s `error` slot, which takes a `Painter` and cannot hold the fallback the step wanted.
  A step's confirmation is the previous session's reading, exactly like a `Ref:` into
  `WALLOS_API.md`; the `unzip`-the-sources-jar read that settles it takes seconds.
- `./gradlew detekt ktlintCheck` must pass before a step is ticked.
- A step that adds logic adds its tests in the **same** step — hand-written fakes in `:testing`,
  no mocking library (plan §6.1).
- Read the reference projects rather than guessing:
  `/home/gregory/proj/grappim/TaigaMobileNova` (structure, build-logic, networking)
  `/home/gregory/proj/grappim/MealieMobile` (nav3, drawer, top bar, templates in its `CLAUDE.md`)

---

Completed steps live in [`archive/CHECKLIST-DONE.md`](./archive/CHECKLIST-DONE.md) — **all of M0
through M8, and now M10, M9, M11, M12, M13, M14, M15, M16, M17, M18, M19, M20, M21, M22 and M23**,
verbatim. M20 and M21 both closed 2026-08-12/13 but sat un-archived in this file for two sessions
before being moved on 2026-08-13, alongside M22 — the "same commit as the closing step" rule
(above) was skipped twice in a row; caught and backfilled, not a recurring problem to watch for
beyond this note. M10 was archived once before too (2026-08-08, its first seven
steps) and pulled back out the same day once two more real gaps turned up (10.8/10.9, below); once
those two closed it, it was archived again for good, same day. On 2026-08-06 the per-step
Deviations log that used to sit at the bottom of this file moved to
[`archive/DEVIATIONS.md`](./archive/DEVIATIONS.md), **frozen** rather than carried forward: almost
every row already had a permanent home in `IMPLEMENTATION_PLAN.md` (`now in plan §X`), so the
practice of appending one was retired as pure duplication — the fold into the plan is what future
sessions actually read. A step's own `Note:` is still where a deviation gets written down, same as
always.

**M5 is done**: the list below filed six defects and all six are now closed, so what remains is
policy and deferred *features* rather than known-wrong behaviour. **M6 is done** too — the
launcher icon and the store flavours, the two things only visible from outside the code. **M7 is
done** too — plan §8's Phase 3 (subscription writes, reference-data pickers), decomposed the way
Phase 2b became M3; see `archive/CHECKLIST-DONE.md` for its nine steps. **M8 is done** too — plan
§8's Phase 4 (Dashboard: monthly cost, period budget, upcoming payments), the app's first use case
and its new landing screen; see `archive/CHECKLIST-DONE.md` for its four steps. **M10 is done**
too — inserted out of phase order the same way M5 was, to close a defect the app's own use
uncovered: comparing 8.4's dashboard against the real Wallos web UI found it didn't show what the
web shows, and later that the numbers it did show didn't match either; see
`archive/CHECKLIST-DONE.md` for its nine steps. **M9 is done** too — plan §8's Phase 5 (Management
screens: add/edit/delete for categories, household, payment methods and currencies, plus the
budget editor), deliberately parked until M10 had nothing left in it, decided with the user
2026-08-08 so dashboard work didn't hand off to M9 piecemeal one gap at a time; see
`archive/CHECKLIST-DONE.md` for its nine steps. **M11 is done** too — its one step, decomposed
straight from "To review" rather than from a plan phase, showing the connected server on the
Settings screen; see `archive/CHECKLIST-DONE.md`. **M12 is done** too — its three steps, also
decomposed straight from "To review", replacing the hard-coded start destination with a
user-configurable one; see `archive/CHECKLIST-DONE.md`. **M13 is done** too — its two steps
shipped the `:benchmark` module and extended its generator to all three cold-JIT'd journeys; see
`archive/CHECKLIST-DONE.md` for the honest measurement result (JIT lock contention eliminated,
aggregate frame-jank on this AVD not improved). **M14 is done** too — its two steps, filed
directly by the user rather than decomposed from "To review", wired Codacy, Renovate and Codecov
the way `TaigaMobileNova` already has them; see `archive/CHECKLIST-DONE.md`. **M15 is done** too —
its four steps, filed directly by the user the same session the repo went public, ported Taiga's
branch model and release automation: `dev` as the default branch, `release-prepare`/
`release-finalize` for the version-bump and tag mechanics, `signingConfigs` for release signing,
and `release.yml` to build and publish the signed artifacts; see `archive/CHECKLIST-DONE.md` for
its four steps. **M16 is done** too — its five steps ported Taiga's Firebase Crashlytics (with a
user-facing opt-out) and Play In-App Update to the `gplay` flavor only, structurally absent from
`fdroid`; see `archive/CHECKLIST-DONE.md` for its five steps, including 16.5's Compose snackbar
shell surface (`SnackbarHostController`, mirroring `TopBarController`) that Taiga itself never had.
**M17 is done** too — its eight steps ran the `masvs-review` skill once per MASVS v2 category,
creating `docs/security/masvs.md`; every category came back Accepted/N/A with no Open findings, one
real gap (no in-app way to revoke an accepted TOFU pin) filed as `docs/revisit.md` #1 rather than
fixed inline; see `archive/CHECKLIST-DONE.md` for its eight steps. **M18 is done** too — its two
steps closed that gap: `TrustedCertStorage` gained `untrust`/`getAllFlow` and a Settings → Trusted
certificates screen shipped, verified end-to-end on-device against a throwaway TLS front (accept a
real TOFU prompt, revoke it, confirm the next connection re-prompts); `docs/revisit.md` #1 is
deleted. See `archive/CHECKLIST-DONE.md` for both steps. **M19 is done** too — its two steps wired
`feature:subscriptions:ui`'s `androidDeviceTest` source set for Compose UI tests (no `jvm()` target
here for TaigaMobileNova's own desktop technique to attach to) and covered the subscriptions list
screen's four `when`-block states plus both banners, 8 tests total, all passing on-device; see
`archive/CHECKLIST-DONE.md` for both steps.

---

## M26 — Port `UnstableCollectionInUiState` to detekt, closing `docs/revisit.md` #1 (not in plan §8's phase order)

Decomposed 2026-08-14, from `docs/revisit.md` #1 (filed the same day, during 25.1): the Lint
detector 25.1 shipped only ever sees a violation written directly in `androidApp`'s own source —
`lintChecks` from a dependency module never reaches a consuming app's report under AGP 9.3.1's
`com.android.kotlin.multiplatform.library` plugin, so the `feature:*:ui`/`composeApp`/`uikit`
code the rule actually exists for is unguarded. Investigated the same day (chat, not a separate
doc): confirmed via `javap` against the real `dev.detekt:detekt-api-2.0.0-alpha.5.jar` (no
sources jar published for this version — same technique CLAUDE.md documents for AGP/Gradle APIs)
that `dev.detekt.api.Rule extends DetektVisitor extends org.jetbrains.kotlin.psi.KtTreeVisitorVoid`
— plain Kotlin PSI, no UAST, no `BindingContext`/type resolution needed, unlike the Lint version.
`RuleSetProvider` registration mirrors `lint-rules`' own `IssueRegistry` shape
(`META-INF/services/dev.detekt.api.RuleSetProvider`, confirmed against the exact file name shipped
inside `io.nlopez.compose.rules:detekt`'s own jar — already a `detektPlugins` dependency of every
module via `configureLinting()`). Both `dev.detekt:detekt-test` and `detekt-test-utils` publish at
`2.0.0-alpha.5` on Maven Central, confirmed directly rather than assumed. `:lint-rules` is
deliberately absent from the root `kover {}` list (build tooling, not production code, same as
`:testing`) — `:detekt-rules` follows the same precedent.

Why this closes the gap 25.1 couldn't: detekt already runs correctly against every module's own
`commonMain`/`commonTest` via `configureLinting()`'s
`source.setFrom(layout.projectDirectory.dir("src"))` — the exact mechanism
`io.nlopez.compose.rules:detekt` already relies on today to catch a `feature:*:ui` violation.
There is no cross-module propagation gap to work around the way there is for Android Lint's
`lintChecks` under the KMP-library plugin.

- [x] **26.1 — A `detekt-rules` module porting `UnstableCollectionInUiState` to a real detekt
  `Rule`, closing `docs/revisit.md` #1**
  New top-level module `detekt-rules/` — plain `java-library` + Kotlin JVM plugin, no AGP, same
  shape as `lint-rules/build.gradle.kts`: explicit `config.setFrom(File(rootDir,
  "config/detekt/detekt.yml"))` + `source.setFrom(layout.projectDirectory.dir("src"))` +
  `detektPlugins(libs.composeRules.detekt)`/`ktlintRuleset(libs.composeRules.ktlint)` — needed for
  the same reason `lint-rules` needed it (25.1's `Note:` point 3): detekt auto-discovers the
  shared config regardless of `config.setFrom`, and its `Compose:` section fails at configuration
  time without compose-rules on the classpath. `compileOnly("dev.detekt:detekt-api")` as a new
  `gradle/libs.versions.toml` library alias under the existing `detekt` version key (no version
  bump). `testImplementation("dev.detekt:detekt-test")` + `testImplementation("dev.detekt:detekt-test-utils")`
  (both confirmed published at `2.0.0-alpha.5` on Maven Central, 2026-08-14). Add
  `include(":detekt-rules")` to `settings.gradle.kts`.

  One rule class, `UnstableCollectionInUiStateRule : Rule(config, description, url)`, overriding
  `visitParameter(parameter: KtParameter)`: match `parameter.typeReference`'s simple type name text
  against `List`/`MutableList` — a **text** check, not the Lint version's PSI-*resolved*-class
  check, and safe here for a reason that doesn't apply to Lint's UAST layer: `ImmutableList` is
  never spelled `List` in source, so there is no erasure collision to guard against the way
  `resolve()`-to-`java.util.List` was needed for (25.1's `Note:` point 1). Then the same two
  containment checks as the Lint detector: constructor param of a class whose simple name ends
  `UiState` (via `parameter.ownerFunction` as a `KtPrimaryConstructor`, its
  `containingClassOrObject`), or a parameter of a function carrying `@Composable` and not
  explicitly `private` (mirroring 25.1's `Note:` point 2 — no public/internal distinction,
  `internal` has no real JVM modifier to check). Activation and severity are config-driven in this
  detekt version, not an `Issue.create(..., Severity.ERROR)` call the way Lint has — see the
  `config/detekt/detekt.yml` block below.

  Registration: a `RuleSetProvider` implementation (`RuleSetId("WallosMobile")`, one entry in its
  `RuleSet`'s rule map) plus `detekt-rules/src/main/resources/META-INF/services/dev.detekt.api.RuleSetProvider`.

  Wiring: one line in `Quality.kt`'s `configureLinting()`, next to the existing
  `"detektPlugins"(libs.findLibrary("composeRules-detekt").get())` line:
  `"detektPlugins"(project(":detekt-rules"))`. New activation block in
  `config/detekt/detekt.yml`, mirroring the existing `Compose:` block:
  ```
  WallosMobile:
      UnstableCollectionInUiState:
          active: true
  ```
  (a new ruleset id — `buildUponDefaultConfig: true` doesn't know about it otherwise).

  Tests: `detekt-rules/src/test/`, mirroring `UnstableCollectionInUiStateDetectorTest.kt`'s four
  cases (`*UiState` + `List<T>` fails, `*UiState` + `ImmutableList<T>` clean, public `@Composable`
  + `List<T>` fails, `private` `@Composable` + `List<T>` clean) via `detekt-test`/
  `detekt-test-utils`'s harness — read `io.nlopez.compose.rules:detekt`'s own compiled classes for
  the harness shape if it isn't self-evident from the artifact alone (no sources jar for either;
  `javap` is the fallback, same as this milestone's own investigation used).

  Decide `:lint-rules`' fate as part of this step, not left open: once `:detekt-rules` is
  confirmed catching the violation in `androidApp` too (verify below), `:lint-rules`'s real-world
  catch surface is fully subsumed — its `lintChecks` wiring only ever exposed a violation written
  directly in `androidApp`'s own source (`docs/revisit.md` #1), which `:detekt-rules` also covers
  via `configureLinting()`. Recommendation: drop `:lint-rules` (module, `settings.gradle.kts`
  entry, the `lintChecks(project(":lint-rules"))` line in `Quality.kt`, its `libs.versions.toml`
  `lint-api`/`lint-checks`/`lint-tests` entries) rather than keep two tools flagging the same
  thing — but this is a real call about deleting working infra, not a mechanical step; if it reads
  differently once both are in hand, say so in the `Note:` and keep both.

  *Verify:* `./gradlew -p detekt-rules test` passes. Re-run `docs/revisit.md` #1's own prescribed
  check: temporarily add a `List<String>` to a real `*UiState` class in `feature:subscriptions:ui`,
  run `./gradlew :feature:subscriptions:ui:detekt --rerun-tasks`, confirm the report shows
  `UnstableCollectionInUiState` — this is the actual close of the gap, since
  `feature:subscriptions:ui` is exactly the module the Lint version couldn't reach. Also add the
  same violation directly in `androidApp`'s own source, run `./gradlew :androidApp:detekt --rerun-tasks`,
  confirm it fires there too (the overlap that justifies the `:lint-rules` call above). Revert both
  scratch changes, confirm `./gradlew detekt ktlintCheck` (root) passes clean against the real
  codebase. Delete `docs/revisit.md` #1.

  ·  *Ref:* `lint-rules/build.gradle.kts` and `Quality.kt`'s `configureLinting()` for the parallel
  wiring shape; `io.nlopez.compose.rules:detekt`'s own jar
  (`~/.gradle/caches/modules-2/files-2.1/io.nlopez.compose.rules/detekt/0.6.3/`) for a real
  `RuleSetProvider` registration and rule-writing precedent already on this project's own
  classpath.

  Note: two real deviations from the plan text above, both confirmed by digging into the actual
  jars rather than assumed from the plan's "confirmed published" line. (1) `detekt-test`'s
  `runtimeElements` variant requests the `detekt-api-test-fixtures` Gradle capability from
  `detekt-api`, but `detekt-api` only ever publishes a **sources** jar under that capability —
  confirmed on both `2.0.0-alpha.5` and the newer `2.0.0-alpha.6` on Maven Central by fetching and
  reading each one's `.module` metadata directly, so a plain `testImplementation(detekt-test)`
  fails resolution outright ("No matching variant ... with capability
  'dev.detekt:detekt-api-test-fixtures' was found") on every currently-published `2.0.0-alpha.x`.
  This is a real upstream publishing gap, not a version problem a bump would fix. Worked around in
  `detekt-rules/build.gradle.kts` by declaring `testImplementation(libs.detekt.test) { isTransitive
  = false }` plus the module's own real transitive needs by hand (`detekt-api`,
  `detekt-test-utils`, `kotlin-compiler:2.4.0`, `kotlin-reflect:2.4.0`) — the two things this
  module's tests actually reach into `detekt-test` for (`TestConfig`, the `Rule.lint(String)`
  extension) need nothing from the missing artifact. Tests use the plain `rule.lint(code: String)`
  overload directly rather than `detekt-test-utils`' `compileContentForTest` + the `KtFile`-typed
  overload — simpler, and confirmed to catch all four cases without needing a compiled
  `KotlinEnvironmentContainer`. (2) `KtConstructor.getContainingClassOrObject()` (and several other
  `KtElement` accessors) is declared as a plain Kotlin `fun`, not a `val`/property, in its own
  `.kt` source (confirmed by fetching `kotlin-compiler:2.4.0`'s `-sources.jar` and reading
  `KtConstructor.kt` directly) — Kotlin's Java-interop synthetic-property sugar (`.foo` for a
  Java-style `getFoo()`) only applies when the declaring class originates from Java bytecode
  without Kotlin metadata, not when calling from Kotlin into another Kotlin class. Property-style
  `ownerFunction.containingClassOrObject` fails as "Unresolved reference"; the working call is
  `ownerFunction.getContainingClassOrObject()`. Worth remembering for any future PSI-walking detekt
  rule written against `org.jetbrains.kotlin.psi.*` — a `get`-prefixed name on a PSI class is not
  automatically a Kotlin property. `:benchmark` and `:detekt-rules` itself both needed their own
  `detektPlugins(project(":detekt-rules"))` line (`:detekt-rules`' own is a real, non-cyclic
  self-dependency — `detektPlugins` only consumes the project's `jar` output, which its own
  `detekt` task doesn't feed into) for the same reason `:benchmark` already needed
  `detektPlugins(libs.composeRules.detekt)` for `Compose:` (25.1/pre-existing): a module's own
  `detekt` task validates the shared config's every top-level ruleset key against only the
  providers actually on *that module's* `detektPlugins` classpath, not against what
  `configureLinting()` wires into other modules. `:lint-rules` dropped as recommended, confirmed
  rather than assumed — see the header `Note:` above for the verify.

---

## M27 — Accessibility audit and fixes (not in plan §8's phase order)

Decomposed 2026-08-15, from a general "what's needed for accessibility" survey the user asked for
in chat — not a `docs/issues/` investigation, since nothing here started as a reported bug. The
survey read the source rather than driving a device, and found the app already gets a fair amount
right for free: no fixed `sp` font sizes anywhere (system font-scale works by default),
`android:supportsRtl="true"`, `SubscriptionLogo`/`PaymentMethodIcon` correctly pass
`contentDescription = null` on decorative logos (the name is already adjacent text), `LoginScreen`
already sets `semantics { contentType = ... }` for autofill, and the `RadioButton` rows in
`InterfaceScreen.kt`/`StartDestinationScreen.kt` already use the whole-row-is-the-target pattern on
purpose (there's a comment explaining why). Android Lint is already wired into CI with
`abortOnError = true` (M21/M25), which enforces some baseline a11y checks for free. Four real,
independently-fixable gaps survived that read, plus one thing (an on-device pass) no amount of
source-reading can substitute for — five steps below, in dependency order: 27.1/27.2 are
independent source fixes, 27.3 is independent of both, 27.4 depends on 27.1 and 27.2 having
landed, and 27.5 (the device pass) goes last since it's the cheapest way to confirm all four at
once rather than booting the emulator repeatedly.

- [x] **27.1 — Localize `WallosTopAppBar`'s hardcoded "Back"/"Menu" content descriptions**
  `uikit/.../widgets/topappbar/WallosTopAppBar.kt` lines 77 and 97 pass
  `contentDescription = "Back"` / `"Menu"` as bare literals — the only two content descriptions in
  the entire codebase not routed through `RString`/`stringResource` (every sibling on the same
  screen — `NavigationIconConfig.Custom`, both `TopBarActionIconButton`/`TopBarActionVectorButton`
  — takes an already-resolved `String` from its caller, which *does* go through `RString` at the
  call site). Two real costs: these two never get translated when the app localizes, so a TalkBack
  user on a non-English device still hears English for exactly these two controls; and it
  contradicts this project's own "Each string is imported by name" rule.

  `uikit` does not currently depend on `:strings` (zero `RString` usage anywhere under
  `uikit/src`, confirmed by grep) — add `implementation(projects.strings)` to
  `uikit/build.gradle.kts`, the same line every `feature:*:ui` module already has, rather than
  giving `uikit` a second, separately-packaged string catalog (it already generates its own `Res`
  class for `RDrawable`, but reusing the one catalog every other string in the app goes through is
  the better precedent). Add two entries to
  `strings/src/commonMain/composeResources/values/strings.xml` — existing names are
  feature-prefixed (`login_username_label`, `settings_crash_reporting`); `uikit` isn't a feature,
  so prefix with the module name the same way: `uikit_back_content_description` /
  `uikit_menu_content_description`. Replace both literals in `WallosTopAppBar.kt` with
  `stringResource(RString.uikit_back_content_description)` /
  `stringResource(RString.uikit_menu_content_description)` — both call sites are already inside a
  `@Composable` context.

  *Verify:* `./gradlew :uikit:compileKotlin` (a missing/misspelled resource fails as `Unresolved
  reference` at the `RString.x` usage, not the import — CLAUDE.md's own note on this). Then
  `./gradlew detekt ktlintCheck`. A live TalkBack confirmation that these now announce correctly
  happens in 27.5, not repeated here.

- [x] **27.2 — Give the three `Switch` rows the same whole-row-is-the-target pattern the
  `RadioButton` rows already use**
  Three call sites, each a `Row { Text(label[, description]); Switch(checked, onCheckedChange) }`
  with only the `Switch` itself clickable/focusable: `InterfaceScreen.kt`'s `CrashReportingRow`
  (~line 114), `SubscriptionEditorScreen.kt`'s `SwitchRow` (~line 298), and
  `PaymentMethodEditorScreen.kt`'s `SwitchRow` (~line 186). This is a smaller tap target than the
  row pattern already proven next to two of these, and it gives TalkBack two separate stops (an
  unfocusable label, then the small switch) instead of one node announcing label and state
  together — inconsistent with the `RadioButton` rows' own documented reasoning: "the whole row is
  the target and the `RadioButton` takes `onClick = null`, so the button is drawn by the row's
  `selectable` rather than being a second, smaller hit area over the same state."

  Fix, identical at all three call sites: add `Modifier.toggleable(value = checked, role =
  Role.Switch, onValueChange = onCheckedChange)` to the `Row`, and change the inner `Switch` to
  `onCheckedChange = null` so it stops being its own separately-focusable target — the `toggleable`
  analogue of the `RadioButton` rows' `selectable`.

  *Verify:* no existing test targets `CrashReportingRow`/`SwitchRow` directly (confirmed by grep —
  nothing under `*Test.kt` references either name), so nothing to update there.
  `./gradlew detekt ktlintCheck` plus each touched module's `testAndroidHostTest`. On-device
  confirmation folds into 27.5.

  Note: applied exactly as planned at all three call sites — `Modifier.toggleable(value = checked,
  role = Role.Switch, onValueChange = onCheckedChange)` on the `Row`, `Switch`'s own
  `onCheckedChange` set to `null`. `Role` was already imported in `InterfaceScreen.kt`;
  `SubscriptionEditorScreen.kt` and `PaymentMethodEditorScreen.kt` needed both a new `Role` and a
  new `toggleable` import. `./gradlew detekt ktlintCheck
  :feature:settings:ui:testAndroidHostTest :feature:subscriptions:ui:testAndroidHostTest
  :feature:paymentmethods:ui:testAndroidHostTest` all green.

- [x] **27.3 — WCAG AA contrast check on `LightColorScheme`/`DarkColorScheme`**
  Computable without a device, so do it by computation rather than eyeballing (per this project's
  own "determinism over process" rule) instead of leaving it to the device pass. `uikit/.../
  Theme.kt` defines ten on-color/color pairs per scheme: `primary`/`onPrimary`,
  `primaryContainer`/`onPrimaryContainer`, `secondary`/`onSecondary`,
  `secondaryContainer`/`onSecondaryContainer`, `tertiary`/`onTertiary`,
  `tertiaryContainer`/`onTertiaryContainer`, `error`/`onError`, `errorContainer`/`onErrorContainer`,
  `surface`/`onSurface`, `surfaceVariant`/`onSurfaceVariant` — 20 pairs across both schemes. Add a
  small `uikit` `commonTest` that computes WCAG relative-luminance contrast ratio for each pair
  from the `Color.kt` constants directly and asserts `>= 4.5` (normal-text AA; note in the test if
  a pair is only ever used for large text/icons, where `3.0` is the real bar, rather than holding
  every pair to the stricter number by default).

  *Verify:* the new test passes against the real palette. If any pair fails, that's a real finding
  — fix the failing `Color.kt` constant if it's a small, isolated tone adjustment; if fixing it
  would mean re-deriving more of the tonal palette than that, file it in `docs/revisit.md` instead
  of forcing a fix inline, per M17's own precedent for exactly this kind of call.

  Note: all 20 pairs already pass 4.5:1 — no `Color.kt` change needed, nothing filed in
  `docs/revisit.md`. `ContrastTest.kt` computes WCAG relative luminance straight from
  `androidx.compose.ui.graphics.Color`'s own `.red`/`.green`/`.blue` (already sRGB gamma-encoded
  0..1 floats for a `Color(0xFF...)` literal) rather than decoding the hex constants by hand.
  Every pair here is normal-text UI, so all twenty are held to the 4.5:1 bar — none of them is
  large-text/icon-only, so the `3.0` carve-out this step's own text allows didn't apply.

- [x] **27.4 — Semantics assertions in `feature:subscriptions:ui`'s existing `androidDeviceTest`
  suite (M19), covering what 27.1/27.2 changed inside that module**
  `androidDeviceTest` is opt-in per module and currently wired only for
  `feature:subscriptions:ui` and `core:storage` (confirmed by grep for `withDeviceTestBuilder`) —
  so this step stays inside that existing wiring rather than adding it to a new module, and
  therefore only covers the two 27.1/27.2 changes reachable from `feature:subscriptions:ui`: the
  `WallosTopAppBar` `Menu` icon (used by `SubscriptionsScreen`'s shell) and
  `SubscriptionEditorScreen`'s own `SwitchRow`. The `CrashReportingRow` (settings) and
  `PaymentMethodEditorScreen` `SwitchRow` fixes have no automated regression coverage after this
  step — that gap is intentional (those modules have no device-test wiring today, and adding it
  is out of this step's scope) and is exactly what 27.5's manual pass exists to cover instead.

  Add two tests: one asserting `onNodeWithContentDescription` finds the (now-localized) Menu
  button; one asserting `SubscriptionEditorScreen`'s toggle row is a single merged semantics node
  exposing `Role.Switch` and the correct on/off state (`assertIsOn`/`assertIsOff`) rather than two
  separate nodes — this is the actual regression check for 27.2's `mergeDescendants` change.

  *Verify:* `./gradlew :feature:subscriptions:ui:connectedAndroidDeviceTest` passes on the AVD
  (needs the emulator up — `emulator-testing` skill).

  Note: `SubscriptionsContent` never renders `WallosTopAppBar` itself — the shell in `composeApp`
  does, driven by `LocalTopBarConfig`, and `feature:subscriptions:ui` has no way to reach
  `composeApp` (the dependency runs the other way). So the Menu test renders `WallosTopAppBar`
  directly from `uikit` (already a dependency of this module) with `NavigationIconConfig.Menu`
  rather than going through `SubscriptionsScreen`'s full wiring. `SubscriptionEditorContent` needed
  to go from `private` to `internal` for the second test to reach it, mirroring `SubscriptionsContent`'s
  own precedent. `performClick()` dispatches a real on-screen touch rather than invoking a semantics
  action directly, so the first run of the switch-row test failed (`expected:<false> but
  was:<null>` — the callback never fired) because the notify row sits below the fold in the
  scrollable form; `performScrollTo()` before `performClick()` fixed it. `assertIsOn()` needed no
  such fix, since it reads semantics state regardless of what's on screen.

- [x] **27.5 — Device pass: TalkBack walkthrough + largest-font-scale screenshots**
  The one thing source-reading can't substitute for. Boot the AVD (`emulator-testing` skill),
  enable TalkBack via `adb shell settings put secure enabled_accessibility_services` /
  `accessibility_enabled 1` (confirm the exact service component name for this AVD's TalkBack
  build before assuming the setting string), and walk Dashboard → Subscriptions list →
  Subscription editor → Settings → the two 27.2 rows not covered by 27.4's automated test
  (`CrashReportingRow`, `PaymentMethodEditorScreen`'s `SwitchRow`) — confirm focus order reads
  sensibly and both switches announce as one stop with label and state together. Separately, set
  the largest system font scale (`adb shell settings put system font_scale 1.3` or via the
  on-device Settings app) and screenshot the same three-to-four key screens, checking for text
  truncation or overlap.

  Split what this finds two ways, per `CLAUDE.md`'s own rule on shared skills: any project-specific
  fact this AVD/app combination turns up (the exact TalkBack service component name, a
  font-scale-specific gotcha on a particular screen) goes in `docs/EMULATOR_TESTING.md`, same as
  every other device fact that skill already holds. A *generic*, non-project-specific
  TalkBack/font-scale driving technique belongs in the shared `emulator-testing` skill itself,
  which lives in the separate `agentic-grappim` repo — this step cannot commit that edit directly;
  flag it for `/finalize` to actually push, the same as any other shared-skill lesson a step turns
  up. Any real layout break found and not a one-line fix goes in `docs/revisit.md` rather than
  being forced inline, mirroring M17's own instruction for exactly this situation.

  *Verify:* the walkthrough and screenshots happen and get eyeballed; this step's "done" condition
  is that both passes ran and their findings — fixed inline, filed in `docs/revisit.md`, or noted
  as a shared-skill gap for `/finalize` — are accounted for, not that every screen turned out
  perfect.

  Note: a headless adb session can't hear TalkBack speak, so the walkthrough verified via
  `uiautomator dump`'s accessibility-node tree instead of audio — that tree is exactly what
  TalkBack itself reads (`content-desc`, `checkable`/`checked`, node merging), so it's a reliable
  proxy. TalkBack's touch-exploration mode also meant a single `input tap` only focuses, not
  clicks — navigation used two taps ~150ms apart (a real double-tap gesture) throughout. All four
  27.1/27.2 fixes confirmed live: `WallosTopAppBar` exposes `content-desc="Menu"`/`"Back"`, and all
  three `toggleable` rows (`SubscriptionEditorScreen`'s three switches, `CrashReportingRow`,
  `PaymentMethodEditorScreen`'s `Enabled` row) are single `checkable`/`clickable` nodes with
  `checked` matching on-screen state. Focus order was sensible everywhere walked. The font-scale
  pass (`font_scale 1.3`) found one real bug fixed inline — `CrashReportingRow`'s label `Column`
  had no `Modifier.weight(1f)`, so its two-line description wasn't constrained to leave room for
  the `Switch` and the wrapped text collided with it — and one unrelated finding filed in
  `docs/revisit.md` (the Subscriptions list's FAB overlapping its last row, present at any font
  scale, not a one-line fix). Project-specific facts (TalkBack's component name on this AVD, the
  first-enable permission-dialog gotcha) went in `docs/EMULATOR_TESTING.md`; the generic
  enable/disable/touch-exploration/dump-as-audio-substitute technique went into the shared
  `emulator-testing` skill, left uncommitted in `agentic-grappim` for review.

---

## M28 — Custom request headers for reverse-proxy auth (not in plan §8's phase order)

Decomposed 2026-10-27 from PR #105's follow-up (an outside user behind Pangolin couldn't log in).
Design and rationale: plan §4.5b. **One PR for the whole milestone** (user's call, 2026-10-27):
this planning commit opens it, the steps below land on the same branch, and it merges once 28.8
passes. 28.1/28.2 are checks only — no production code — and gate everything after them.

- [x] **28.1 — Reproduce the "before" state on device**
  Bring up the `wallos-headerauth` front (`docs/local-info.txt`, "Reverse-proxy header auth"),
  confirm the two `curl`s (401 / JSON). On the emulator, point the current app at
  `http://10.0.2.2:8285`, try both login paths, and record exactly what the user sees (error copy,
  whether the probe misreads it as "not a Wallos server" or "can't reach"), plus the Ktor log line.
  That copy is what 28.7 replaces and 28.8 compares against.
  *Verify:* a screenshot + the observed message written into this step's `Note:`.

  Note: done 2026-10-27, current `dev` app, `http://10.0.2.2:8285`, front answering `401` to
  every request without the header. **Both paths blame the wrong thing, differently:**
  - **Password path** → *"Wallos didn't accept that username and password."* The probe's
    `GET login.php` gets `401` (→ `Unknown`, so the path stays offered), then `POST login.php`
    gets `401` (`KtorWeb : RESPONSE: 401 Unauthorized`) and `LoginOutcomeInterpreter` reads a
    non-`302` as rejected credentials. Worst of the two: it sends the user to retype a correct
    password.
  - **API-key path** → *"Nothing that looks like Wallos answered at that address. Check the server
    URL."* (`error_not_wallos`): `api/status/version.php` gets `401` + nginx HTML
    (`Ktor : RESPONSE: 401 Unauthorized`), which `WallosEnvelopeParser` turns into `Malformed`.
  So 28.7 has two call sites, not one: the envelope parser **and** the web-login outcome
  interpreter must both recognise an HTTP `401`/`407` as the proxy.

- [x] **28.2 — Settle the open design questions (checks, no code)**
  Each answered in a `Note:` here, and folded into plan §4.5b if it changes the shape:
  - **Header model**: a list of name/value pairs vs. a single header. Check what Immich/Nextcloud/
    Jellyfin-style clients offer (list is the common shape) and whether a "Basic auth" convenience
    (user + password → computed header) is worth it over asking for the base64 value.
  - **Ktor hook**: `defaultRequest { headers }` vs. a small custom plugin — which one can apply
    the host-scoping rule (plan §4.5b), and whether `defaultRequest` headers reach absolute-URL
    requests (Coil's logo loads).
  - **Log redaction**: confirm Ktor `Logging`'s `sanitizeHeader` API on the pinned Ktor version
    (sources jar in `~/.gradle/caches`), and that it covers dynamically configured names.
  - **Header validation**: which names to refuse (`Host`, `Content-Length`, `Content-Type`,
    `Cookie` — would break Wallos or the web login) and how Ktor treats an invalid name/value.
  - **What a proxy rejection looks like** across proxies: nginx `401` HTML (28.1); Pangolin
    without "Extended Compatibility" may redirect to its login page instead (`302` → HTML `200`) —
    decide whether that case is detectable or just stays generic.
  - **Settings edit**: where it lives (Settings → server section, next to the connected server
    from M11) and whether changing headers needs a re-probe or just applies on the next request.
  *Verify:* every bullet has an answer in this step's `Note:`.

  Note: done 2026-10-27, read off Ktor 3.5.2's sources jars and Pangolin's docs; folded into plan
  §4.5b.
  - **Header model** → a **list** of name/value pairs (Immich's "custom proxy headers" shape). No
    Basic-auth convenience this milestone: the value field's hint shows `Basic <base64>`.
  - **Ktor hook** → a **custom `createClientPlugin`**, not `defaultRequest`. The `defaultRequest`
    block only sees its own fresh `DefaultRequestBuilder` (headers + an empty url), never the
    request's URL, so it can't host-scope — and on Coil's client, whose requests are absolute
    URLs, it would add the headers to every host. `onRequest` runs in `HttpRequestPipeline.State`,
    *after* `DefaultRequest`'s `Before`-phase URL merge, so `request.url.host`/`port` is final.
  - **Log redaction** → `LoggingConfig.sanitizeHeader(placeholder, predicate: (String) -> Boolean)`
    exists on 3.5.2; the predicate runs per header at log time (`SendHook`, after `onRequest`), so
    reading the storage cache inside it covers dynamically configured names. It receives the name
    as appended — compare `ignoreCase`. Output is `name: ██`.
  - **Header validation** → Ktor's `HeadersBuilder` rejects names with chars `<= ' '` or
    delimiters and values with control chars, but the **OkHttp engine is stricter** (printable
    ASCII only, throws at request time on non-ASCII), so the validator enforces OkHttp's rule:
    name non-empty, `0x21..0x7E`, no `"(),/:;<=>?@[\]{}`; value `0x20..0x7E` or tab. Refused names
    (case-insensitive): `Host`, `Content-Length`, `Content-Type`, `Transfer-Encoding`/`Upgrade`
    (Ktor's `UnsafeHeadersList` — the engine throws `UnsafeHeaderException`), `Connection`,
    `Cookie` (the web login's session). Duplicate names refused.
  - **Proxy rejection** → `401`/`407` is the confirmed shape (nginx, 28.1; Pangolin's docs say
    "Extended Compatibility" exists to force a `401`). The redirect-to-login case **is detectable**:
    Wallos only ever redirects *relatively* (`.`, `totp.php`, `login.php`), so a web-login `302`
    whose `Location` is an absolute URL on another host, or an API response whose final
    `request.url` host differs from the server's (that client follows redirects), is the proxy.
    Today `interpretLoginOutcome` reads such a `302` as `LoggedIn`. Added to 28.7 as a second
    trigger; unconfirmed against a real Pangolin, so `MockEngine` tests only.
  - **Settings edit** → a "Custom headers" row under the Server field opens its own sub-screen
    route (registered in `NavKeySerializers`). **No re-probe**: the plugin reads the cache per
    request, so a change applies on the next request, and a wrong value surfaces as 28.7's message
    on the next refresh — exactly what 28.8 checks.

- [x] **28.3 — `CustomHeadersStorage` in `core:storage`**
  Interface + DataStore impl per plan §4.5b: encrypted values, non-suspend cached read for
  `defaultRequest`, a `Flow` for the UI, survives `ApiKeyStorage.clear()`. Fake in `:testing`.
  *Verify:* `core:storage` host tests (round-trip, encryption at rest, cache served after first
  read, survives `clear()`), then `detekt ktlintCheck`.

  Note: done 2026-10-27. `customheaders/` package: `CustomHeader(name, value)` (`@Serializable`),
  `headers: Flow` + non-suspend `currentHeaders`, `setHeaders(list)`. The whole list is **one
  encrypted JSON blob** under `custom_headers` (names say which proxy guards the server too); an
  empty list removes the key; a blob that won't decrypt or decode reads as empty and logs a fixed
  `WARN` with no throwable (the decoder's message would carry the decrypted JSON). `:testing` gained
  `api(projects.core.storage)` back for `FakeCustomHeadersStorage`; `ApiKeyStorageImplTest`'s
  private `FakeSecretCipher` moved to its own `internal` file in `core:storage`'s `commonTest` so
  both storage tests share it. Survives-`clear()` lives in `ApiKeyStorageImplTest`, next to the
  theme-mode one.

- [x] **28.4 — Send the headers from all three HTTP clients, host-scoped and redacted**
  `provideHttpClient`, `provideWebSessionHttpClient`, Coil's client in `AppModule`, via one
  `createClientPlugin` (`onRequest`, 28.2). Only to the stored server's host; header values
  sanitized in `Logging` via `sanitizeHeader`.
  *Verify:* `MockEngine` host tests — headers present on a server-host request, absent on another
  host, absent from logged output; `KoinGraphTest`; `detekt ktlintCheck`.

  Note: done 2026-10-27. `CustomHeaders` (`core:api`) hooks **`SendingRequest`, not `onRequest`**
  — 28.2 missed that `onRequest` runs for the first hop only while `HttpRedirect` copies headers
  onto every hop and strips only `Authorization` cross-authority, so the API client (which follows
  redirects) and Coil's would have sent an `X-…` token to wherever a redirect pointed. Each hop now
  removes the configured names and re-adds them only on the server's origin — scheme + host + port
  (`isServerOrigin`), slightly stricter than "host/port". Coil's client reads `ServerUrlStorage`,
  not `BaseUrlProvider` (not on `:androidApp`'s classpath for `AppModule`'s re-check). Tests
  mutation-checked: dropping the per-hop removal fails the redirect test, dropping
  `sanitizeCustomHeaders` fails the log test. Plan §4.5b updated.

- [x] **28.5 — Login screen: "Advanced → custom headers" section**
  Collapsed by default; add/remove rows; saved before the probe runs so the first request carries
  them. Previews for collapsed/expanded. Strings via `RString`.
  *Verify:* `LoginViewModelTest` (headers saved before probe; validation from 28.2), previews
  render, `detekt ktlintCheck`.

  Note: done 2026-10-27. 28.2's rule became `CustomHeaderValidator` (+ `CustomHeaderError`) in
  `core:storage`'s `customheaders/`, beside the model, so 28.6 reuses it; blank rows are skipped,
  not errors, and rows are trimmed before validating/saving. `LoginViewModel` injects
  `CustomHeadersStorage` directly (one storage call, no repository — `feature:setup:ui` gained
  `core:storage`). The probe now runs off `combine(url, headers)`, saves the headers itself before
  asking, and **re-probes when they change**; Connect saves them again (skipped at the TOTP step,
  where the section is hidden). Stored headers are offered back **expanded** — Connect saves what
  the rows hold, so a screen that didn't offer them back would delete them. Previews compile but
  weren't rendered (no IDE in this session); the screen is exercised on device in 28.8.

- [x] **28.6 — Settings: edit custom headers after login**
  Per 28.2's answer. Offline → disabled, like other writes.
  *Verify:* ViewModel tests, `detekt ktlintCheck`.

  Note: done 2026-10-27. `customheaders/` in `feature:settings:ui` (`CustomHeadersRoute`, registered
  in `NavKeySerializers`; a "Custom headers" row under the Server field). Unlike login, edits are
  **not** saved as typed: an explicit Save, offered only while the rows are valid and differ from
  what's stored (`isSaveEnabled`, derived), disabled offline. Storage emissions replace the rows
  only while they still match `saved`, so an edit in progress survives one. The row fields and
  error→string mapping are a copy of login's `CustomHeadersSection` — a feature `ui` can't depend
  on another, and `uikit` has neither `:strings` nor `core:storage`. Previews not rendered (no IDE).

- [x] **28.7 — A proxy `401`/`407` gets its own error message**
  New `WallosError` case (or reuse per 28.2), mapped from the HTTP status (Wallos itself never
  sends one, plan §4.3), copy pointing at custom headers. **Two call sites** (28.1's `Note:`):
  `WallosEnvelopeParser` (API path, today `error_not_wallos`) and `LoginOutcomeInterpreter` (web
  login, today "Wallos didn't accept that username and password"). Second trigger (28.2): a
  cross-host redirect — a web-login `302` with an absolute `Location` on another host, or an API
  response whose final `request.url` host isn't the server's.
  *Verify:* parser + interpreter tests for 401/407 and the cross-host redirect, `getErrorMessage` test, `detekt ktlintCheck`.

  Note: done 2026-10-27. New `WallosError.ProxyAuthRequired` → `error_proxy_auth`. One pure
  predicate, `isProxyRejection(status, location, requestHost)` (`core:api`), shared by
  `WallosApiClient` and both web-login interpreters (`totp.php` too — same `401`/`302` misreading);
  the interpreters **throw** it rather than growing a `WebLoginOutcome` case, so it reaches
  `getErrorMessage` like any other failure. The parser itself handles `401`/`407` only: 28.2's
  "final `request.url` host" check was wrong — Ktor's `HttpRedirect` follows only `GET`/`HEAD`
  (`checkHttpMethod`), and every API call is a POST, so a proxy's redirect reaches
  `WallosApiClient` as the `3xx` itself; the client checks its `Location` against the host the
  request went to before parsing. A same-host absolute redirect (`http`→`https`) still reads as
  `Malformed` (wrong URL), not as the proxy.

- [x] **28.8 — "After" on device, then close out**
  Same front as 28.1. Without headers → 28.7's message. With
  `Authorization: Basic cGFuZ29saW46c2VjcmV0` → both login paths succeed, list + dashboard load,
  **logos load** (`docker logs wallos-headerauth` shows `200` on `images/uploads/logos`, after
  clearing Coil's disk cache), edit headers in Settings to a wrong value → 28.7's message on
  refresh. Plain `http://10.0.2.2:8282` with no headers still works (no regression). Reply on PR
  #105 pointing at this PR.
  *Verify:* all of the above observed; `allTests detekt ktlintCheck` and both lint tasks green.

  Note: done 2026-10-27, `Medium_Phone_API_36.1`, `wallos-headerauth` on `:8285`. Without headers
  both paths now show `error_proxy_auth` (*"Something in front of Wallos asked for credentials…"*;
  `login.php` / `version.php` → `401`) in place of 28.1's two misreadings. With
  `Authorization: Basic cGFuZ29saW46c2VjcmV0` both paths log in, dashboard + list load, every
  logged request shows `-> Authorization: ***` and the base64 value appears nowhere in logcat;
  after a `pm clear` (fresh Coil cache) `docker logs` shows `200 … pangolin` on
  `images/uploads/logos/*`. A wrong value saved from Settings → Custom headers surfaces on the
  list's **pull-to-refresh** as the stale banner with the same copy (merely re-opening the list
  sends no request — the cache is fresh). `http://10.0.2.2:8282`, no headers: password login +
  dashboard fine, no `Authorization` header logged.

- [x] **28.9 — Move login's custom headers onto their own screen**
  Added 2026-10-28 from the user's review of PR #107: an "Advanced" section on the login screen is
  too much up front. Login gets a button; the editing lives on a separate screen.
  *Verify:* `LoginViewModelTest`, `KoinGraphTest`, `detekt ktlintCheck`; on device, login → button →
  add + Save → back shows the count; the open screen survives `am kill`.

  Note: done 2026-10-28. The separate screen is 28.6's `CustomHeadersScreen`, reused rather than
  copied: `composeApp`'s new `LoginBranch` swaps it in for `LoginScreen` behind a
  `rememberSaveable` flag (login isn't a route) and provides the `LocalTopBarConfig`/`LocalIsOffline`
  it reads from the shell, with its own `TopBar` and a `NavigationBackHandler`. `LoginViewModel`
  lost the rows, the validator and every `setHeaders` call — it probes off the stored headers and
  exposes only `customHeaderCount` for the button ("Custom headers (1)"). `CustomHeadersSection.kt`
  and `login_custom_headers_toggle` deleted. Behaviour change: headers are saved by the screen's
  Save, no longer implicitly by Connect. Verified on `Medium_Phone_API_36.1`.

- [x] **28.10 — Ask for local network access on Android 17**
  Added 2026-10-30 from testing PR #107 on a Pixel 11 Pro (Android 17): login from the LAN failed
  with `error_unreachable`, and nothing reached the proxy. Design: plan §4.5c.
  *Verify:* on a real Android 17 device, Connect to a LAN URL shows the dialog, Allow reaches the
  server; `detekt ktlintCheck`, `lintFdroidDebug`, host tests.

  Note: done 2026-10-30. Diagnosis: on the phone, as the app's UID `nc` timed out to the host and
  the router while `1.1.1.1:443` connected; as the adb shell UID the host connected. Allow on the
  dialog was followed by `POST /login.php` → `401` from `192.168.0.197` in the proxy log, and
  `error_proxy_auth` on screen. Don't allow at login showed `login_error_local_network_denied`. The
  already-connected case was run by turning the permission off in system settings, since an old
  build can't log in on Android 17 and an API 36 AVD never asks: the dialog came up over the
  dashboard. The user's review of that (a loader with no reason) added `LocalNetworkBanner`; checked
  on the same phone across screens, gone on return after allowing. A `pm grant` + `run-as nc`
  shortcut was inconclusive with the screen off, because the public control failed too.

- [x] **28.11 — Provide `Json` through DI**
  Added 2026-10-30 at the user's request while reviewing `CustomHeadersStorageImpl`.
  *Verify:* `allTests detekt ktlintCheck`, `lintFdroidDebug`, both flavors compile.

  Note: done 2026-10-30. Plain `Json` from `StorageModule`, `@LenientJson` and
  `@IgnoreUnknownKeysJson` from `NetworkModule`. The two custom ones stay separate, since merging
  them would make `WallosCrudApi` lenient. `core:api` exposes the JSON library as `api`, because the
  type is now in its public signatures. The two saved-state ViewModels keep plain `Json` (CLAUDE.md).
  `KoinGraphTest` turned out not to check qualifiers, so the wiring was read from the generated
  bytecode, then the user ran the app (start, Categories, Subscriptions refresh) without a problem.

## M29 — Google Play adaptive quality, Tier 3 (not in plan §8's phase order)

Decomposed 2026-12-11 from `docs/revisit.md` #6 and its audit,
`docs/issues/2026-12-04-play-adaptive-tier-3.md` (findings by number, gregory approved Option A
the same day). Play blocks `gplay` updates that fail Tier 3 from April 2027. One PR per step.

TaigaMobileNova finished the same initiative on 2026-12-07
(`TaigaMobileNova/docs/play-adaptive-quality/IMPLEMENTATION_PLAN.md`). Its two structural bugs
don't apply here. One was the nav host moving between drawer and rail branches, but this shell is
drawer-only (`DrawerWidget`). The other was grappim-kit-navigation's unsaved `resetGeneration`,
fixed in kit 0.1.11 (we're on 0.1.9), but it fires only after `Navigator.resetTo()`, which nothing
here calls (grepped). What does carry over:
- **Test the first recreation after a fresh launch** (`force-stop`, start), not only after an
  earlier one. A once-per-process bug looks screen-specific otherwise.
- Its device recipes, reused by 29.4/29.5 rather than re-derived.

- [x] **29.1 — Picker open-state survives a configuration change (audit finding 6, S)**
  `rememberSaveable` for `PickerField`'s `isExpanded` and `DateField`'s `isOpen`
  (`SubscriptionEditorScreen.kt`). Check that `rememberDatePickerState` isn't recreated when
  `isOpen` flips, so a date picked inside the open dialog survives too.
  *Verify:* a `feature:subscriptions:ui` `androidDeviceTest` with `StateRestorationTester` (open
  the picker → `emulateSavedInstanceStateRestore()` → still shown), failing before the change.
  Then on the tablet AVD from a fresh launch: open each picker, resize, still open.

  Note: done 2026-12-11. `rememberDatePickerState` is `rememberSaveable` inside Material 3, so no
  saver of our own; the device test also covers a picked-but-unconfirmed day. On `Pixel_Tablet`,
  rotation as the resize: all seven pickers stayed open, and both date drafts were kept.

- [x] **29.2 — Editor scroll position kept through rotation and fold (audit finding 7, S–M)**
  Depends on 29.1 (same file). Cause first: repeat the tablet rotation with no field focused. If
  the drift goes away it's focus `bringIntoView`; if not, log `scrollState.value`/`maxValue`
  across the change to catch clamping. Then fix that cause.
  *Verify:* on the tablet and the foldable, from a fresh launch, scroll the editor to the middle,
  rotate and fold/unfold: the top row's bounds in a `uiautomator` dump match before and after.
  Then the other `verticalScroll` editors in phone landscape, where they do scroll.

  Note: done 2026-12-11. Neither candidate was in the editor: the shell hid its top bar until a
  screen's `LaunchedEffect` set a config, so `maxValue` dipped 64 dp on the first frame and clamped
  the value. Fix is one line in `AuthenticatedMainScreen` (`isVisible = true`), so every
  `verticalScroll` screen gets it; the bar no longer slides in on launch. Fold only moves a value
  near the bottom (above the transient max), so that check used value 1118, not the middle.
  Custom headers wasn't driven: it sits in `LoginBranch`'s own scaffold, already `isVisible = true`.

- [x] **29.3 — Restore keyboard focus after recreation (M — approved by gregory 2026-12-11)**
  Not in the audit; Taiga's gap 4. Compose doesn't restore focus, so the keyboard closes on every
  rotation (typed text stays). Tier 3 names "keyboard state" as state to keep, but Google's
  `T-Config_State` steps only check text. If done, port Taiga's `rememberRestoreFocusModifier`
  (`TaigaMobileNova/uikit/.../utils/`) to `uikit`, including its gotcha: it must ignore focus loss
  while the lifecycle is below `STARTED`, or teardown's `onFocusChanged(false)` is what gets
  restored. Do it after 29.2, which may change how focus behaves in the editor.
  *Verify:* focused field → rotate → keyboard back up; a host test failing without the lifecycle
  check.

  Note: done 2026-12-11, gregory's go-ahead. Applied to all 25 free-typing fields across the 8
  screens with one (pickers and date fields excluded). The test is a `feature:subscriptions:ui`
  device test, not a host test: no `jvm()` target and no Robolectric here. It fails without the
  lifecycle check. On `Pixel_Tablet`: keyboard closed on rotation with `dev`'s build, stayed up with
  this one, for Name and for Notes (scrolled) through two rotations.

- [x] **29.4 — Tier 3 sign-off pass (audit findings 8–11, M)**
  Depends on 29.1, 29.2 (and 29.3 if done). Taiga's step 5 recipe: a 4:3-ish foldable AVD ("7.6in
  Foldable" profile; headless `emu fold` doesn't shrink it, so fold = `wm size` to the folded
  half), the Pixel 9 Pro Fold AVD (~1:1), tablet desktop windowing (`dumpsys activity service
  SystemUIService WMShell desktopmode moveTaskToDesk <taskId>`), freeform resize (`am start
  --windowingMode 5`, `am task resize`). `T-Config_State` and `T-Config_Combinations` on
  Dashboard, Subscriptions, the editor and Settings. Input: a real external keyboard via `uinput`
  attach/detach while typing, `input mouse tap/scroll`, `input stylus tap/swipe`, handwriting into a
  field with `stylus_handwriting_enabled` on. Answers the open `configChanges` question: only if
  keyboard attach fails, propose Option B as its own step.
  *Verify:* pass/fail per screen and per test ID recorded in the audit doc.

  Note: done 2026-12-11; tables in the audit's "Sign-off pass". Findings 8–11 pass, and Option B
  isn't needed. An AVD always reports `keyboard=qwerty`, so attaching a keyboard recreated
  nothing, and a real phone's recreation is the same path rotation already covers. Two new fails:
  four screens with no `verticalScroll` are cut off in landscape at phone height (gap 12, 29.6),
  and 29.3's focus restore scrolls back to a focused field that was scrolled off screen (gap 13,
  29.7, checked against the commit before 29.3). The 4:3 device is the "7.6in Foldable" AVD. A mouse test
  needed a `uinput` mouse, because `input mouse` sends no button and a drag selects nothing.

- [x] **29.5 — Foldable screenshots for the Play listing (S, needs gregory to upload)**
  Depends on 29.4. Play wants a 1:1 unfolded, a 4:3 landscape unfolded and a 10:16 portrait folded
  shot, each side 960–3840 px. Taiga's recipe: exact ratios via `wm size` (`2208x2208`,
  `2360x1770`, `1105x1768`), SystemUI demo mode, `screencap` converted with
  `ffmpeg -pix_fmt rgb24` (Play wants 24-bit PNG). Close revisit #6 when done.
  *Verify:* gregory has uploaded the 3 screenshots in Play Console.
  Note: shots taken 2026-12-11 on the "7.6in Foldable" AVD, dark mode, real dataset: Dashboard at
  `2208x2208`, Subscriptions scrolled to active rows at `2208x1656` (4:3 at the device's own width),
  Netflix's detail at `1105x1768`. Files: `art/play-foldable/`. Rows avoided on purpose: the `jjjjnj` test row (its logo looks
  like a photographed document) and any detail paid by the second household member (a real first
  name); the Netflix detail shows the instance's own username as "Paid by". Subscription 32 was
  renamed "Mullvad VPN qwe" → "Mullvad VPN" (typo already in the original dataset). Demo mode draws
  two Wi-Fi icons on this AVD (two network interfaces); left as is. Uploaded by gregory 2026-12-11; revisit #6 deleted (the April 2027 deadline and open gaps live in the audit doc and 29.6/29.7).

- [x] **29.6 — Scroll the four fixed-item screens (audit gap 12, S)**
  `verticalScroll(rememberScrollState())` on the `Column` of `SettingsScreen`, `AboutScreen`,
  `InterfaceScreen` and `StartDestinationScreen`. Fails `T-Config_Orientation` and
  `T-Multi-Window_Functionality` without it: in folded landscape Settings' Log Out is unreachable.
  *Verify:* on the "7.6in Foldable" AVD folded landscape (`wm size 884x2208`, rotation 1), each screen
  scrolls to its last item. Then one rotation with the screen scrolled to the bottom keeps it.
  Note: a 90° rotation from folded landscape goes to portrait, where Settings fits, so the offset
  clamps to 0 (not drift); a 180° flip doesn't recreate at all, and `cmd uimode night yes` was
  a no-op (night mode was most likely already on). The keep-the-scroll check used a `font_scale` change instead (one relaunch, Log Out still
  on screen). Last items reached: Log Out, Report an issue, Crash reporting, Currencies.

- [x] **29.7 — Focus restore vs scroll position (audit gap 13, S–M)**
  29.3's `rememberRestoreFocusModifier` (`uikit/.../utils/RestoreFocus.kt`) refocuses a field after
  restore, and a focused text field brings itself into view, so a field scrolled off screen pulls
  the editor back to it. Either restore focus only when the field was visible when state was
  saved, or remove the restore (the keyboard then closes on rotation again, which Google's
  `T-Config_State` steps don't check). Decide which first.
  *Verify:* on the tablet from a fresh launch: type in Name, scroll it off screen, rotate; the top
  row's bounds don't move. Then 29.3's own check (a visible focused field keeps the keyboard).
  Note: gregory chose "restore only if on screen". New device test
  `focusedFieldScrolledOffScreenIsNotRefocusedAndScrollIsKept` fails on the old helper. Its short
  window needs `requiredHeight`: the preview theme's `Surface` propagates min constraints, so
  `height(300.dp)` was silently the full screen. On the tablet a 90° rotation with the keyboard up
  clamps the offset (portrait is taller once the keyboard is gone), so the same-size check used
  `font_scale`: Category stayed the top row, keyboard stayed down. A visible focused field still
  gets the keyboard back after a rotation.

---

## To review

Written when M2 closed, as the place a verification step files a defect it finds rather than
fixing in place (**3.12** kept to that shape) — renamed from "Still open after v1" once it grew
past that: a park for anything that isn't today's work, whether an agent found it mid-step or the
user found it using the app, to come back to once there's room. Six entries left this list to
become M5, and one — the dashboard-vs-web comparison filed 2026-08-08 — left it to become **M10**;
see `archive/DEVIATIONS.md` for how the first six closed. Two more, filed the same day the user
compared 10.6/10.7's numbers against the real logged-in web dashboard, became M10's own **10.8**
and **10.9** instead of a fresh milestone — M10's own preamble (now `archive/CHECKLIST-DONE.md`,
M10 having closed) has the root cause for both; see it there, not here, since it stays with the
steps rather than duplicated in this list. One more — "Show the connected server in Settings" —
left it to become **M11** (now closed; `archive/CHECKLIST-DONE.md`), 2026-08-09. One more — "A
user-configurable start destination" — left it to become **M12**, 2026-08-09, picked by the user
over the other three real backlog candidates at the time. One more — "Why does a real account have
no API key yet, when the web frontend logs in fine?" — was answered and closed with no app change,
2026-08-09: Wallos backfills `api_key` for every existing user in `migrations/000029.php`, but that
migration (like all of them) only runs from `startup.sh` at **container boot**, not on login or
page load — confirmed against the local `wallos` container's own `startup.sh` and its `migrations`
table. A long-uptime container that hasn't restarted since before that migration shipped
(2024-10-04) can go on authenticating fine via session cookie indefinitely while never generating a
key; a restart, or clicking regenerate on Profile, fixes it immediately. Two more — the
FAB-slow-open and list-scroll-laggy entries below — were investigated together 2026-08-09
(`docs/issues/2026-08-09-fab-open-and-list-scroll-jank.md`): a scoped Coil concurrency-cap fix
landed the same day (`a0cf54d`, outside the checklist step process since it was framed as a bug fix
rather than a milestone step) and closed the Coil half of both; the JIT-compilation floor the doc
found underneath both left it to become **M13**, 2026-08-10, closed the same day — the JIT
mechanism itself is confirmed gone (zero `Lock contention on Jit code cache for mutator` slices,
was 119), but the aggregate frame-jank numbers the doc used as the user-visible proxy did **not**
improve on this AVD (`archive/CHECKLIST-DONE.md`'s 13.2 has the honest measurement). A same-day
addendum measuring the FAB item's own complaint directly (tap-to-screen-visible latency, not the
scroll-jank proxy) found no measurable difference from list→detail any more — see the FAB entry
below. The scroll item stays unresolved by M13 alone; the FAB item's JIT half now reads as fixed,
though its separate network-wait half still doesn't. Both entries below are updated in place rather
than removed, since the FAB item still carries an unresolved network-wait half that isn't part of
M13 either. Resolved entries aren't repeated here.
Three of what's left are
standing decisions the user owns, kept here as the permanent answer rather than something to
re-open; the rest is real backlog. **Don't re-open the first three per step** — the pre-v1 and
Kover-floor ones have each been settled twice, the certificate-trust one once (2026-08-09).

- **The pre-v1 no-backcompat bullet in `CLAUDE.md` expires at the first outside install** — see
  2.7's first deferred item. Nothing has changed yet: nobody but us has installed the app.
  **The user reaffirmed this on 2026-08-04 and owns the trigger**: ignore backward compatibility
  entirely until they say otherwise, and don't re-open the question per step. Destructive Room
  fallbacks and renamed DataStore keys are free until that word comes.
  **M3 raised the stakes and 3.11 raised them again, and 7.7 a third time**: there is now a Room
  schema in the picture, and it is already at version 3, so a released app needs real migrations
  rather than the destructive fallback the pre-v1 rule permits.
- **A Kover floor and a Compose UI test setup**, on the terms in 2.7's second deferred item —
  instrumented, not Robolectric, and grown one screen at a time. **3.12 revisited both and measured
  them**, which changed the question from *when* to *what*: the aggregate is 48.8% line, but 388 of
  the 2012 measured lines are Room's generated `*_Impl` classes at 0% (Kover cannot see the
  instrumented DAO suite) and the rest of the 0% is Composables, while the logic layers already sit
  at 82–100%. So a **whole-project floor is the wrong instrument** — it would gate on generated code;
  a floor scoped to the logic modules is the real one, and setting it edits `kover { }`. The Compose half is now dated rather than open-ended: M3's whole rendering surface
  is at 0%, so the first instrumented Compose test should cover the list screen's four derived states
  plus the two banners, and 3.3 has already paid the `androidDeviceTest` setup cost.
  **Decided on 2026-08-04: leave the coverage floor alone and stop revisiting it.** The user's reason
  is that the number will keep moving while features are still landing, and the tests that matter are
  written per step anyway — which is what the 82–100% on the logic layers already shows. This is not
  a "later" item any more; it needs a reason to come *back*, such as coverage on a logic module
  visibly falling.
  **The Compose-UI-test half left this list to become M19, 2026-08-12, now closed** — see
  `archive/CHECKLIST-DONE.md`'s M19 preamble for why Taiga's `jvm()`-based technique doesn't
  transfer and what shape the first tests took. The Kover-floor half above stays parked on its own
  terms.
- **A certificate-trust prompt anywhere a refresh can fail, not only on the login screen** (3.8) —
  **decided against, 2026-08-09.** 5.1 already closed the copy half (a rotated certificate names
  itself in the stale banner/error message and points at Disconnect); this would have added the
  actual dialog-and-retry to the other ~13 call sites across the app (every list, detail, editor
  and dashboard card that calls `getErrorMessage`), which is a lot of surface for an event that's
  rare in practice (a homelab cert rotating after onboarding) and already has a working, if
  clunkier, recovery path. Checked TaigaMobileNova's own `docs/features/private-cert-trust/plan.md`
  first, since this feature was ported from there: it hit the identical question and made the same
  call under "Out of Scope" — the dialog stays login-only there too, everywhere else falls back to
  the generic message. The user confirmed the same tradeoff applies here. **Don't re-open this per
  step; it needs a reason to come back**, such as a user actually hitting a mid-session cert
  rotation and finding the fallback message insufficient.
- **The FAB → add-subscription screen is still slower to open than list → detail, after 4.4's fix.**
  4.4 shipped a real, tested, on-device-confirmed improvement — each no-cache picker
  (`EditorPickerUiState.isLoading`, category/payer/paymentMethod) now shows a spinner instead of
  sitting silently empty while `loadCategories`/`loadPayers`/`loadPaymentMethods` are in flight — but
  the user still sees the screen itself take a while to open, which that fix never addressed. Two
  separate, real costs, only one still unscoped:
  1. **The network wait — declined 2026-08-12, not worth it.** 2 of the 3 picker calls land
     together ~500–700ms after the request (the third, `get_household`, is fast — under 15ms)
     against the local instance, with no retries or exceptions logged. Confirmed server-side, not
     client: `LoginThrottle` only gates `login.php`/`totp.php`, `NetworkModule.kt` sets no
     connection-pool limit, and a bare `curl` to the same three endpoints from the host resolved in
     ~7ms each — so whatever serializes two of the three only shows up through the app's own
     request pattern (PHP-FPM worker count or session-file locking are the live guesses, still
     unconfirmed and now staying that way). Filed 2026-08-07. Scoped 2026-08-12: a real fix means
     giving `CategoriesRepository`/`HouseholdRepository`/`PaymentMethodsRepository` a cache the way
     `SubscriptionsRepository` has one — new Room entities/DAOs in `core:storage`, a `Cache` class
     per feature `data` module, a breaking `get*` → `observe*`/`refresh*` interface change reaching
     three management-screen list ViewModels plus `SubscriptionEditorViewModel`, and ~9 test fakes
     updated to match — reversing the explicit "reference data, no cache" call written into all
     three repos' own KDoc. That's out of proportion to the payoff: it only pays off from the
     *second* editor open onward (first open, or any open after an edit elsewhere invalidates the
     cache, still round-trips), and doesn't touch the actual unconfirmed root cause either way.
     User declined to pursue; **don't re-open this per step; it needs a reason to come back**, such
     as the stagger getting materially worse or a real Phase 5 management-screen cache landing for
     other reasons and picking these three up for free.
  2. **The JIT warm-up tax on cold navigation — addressed by M13, but the "fixed" verdict below
     rested on an unapplied profile. Now corrected: real improvement, not the original
     "indistinguishable" claim.** Re-investigated 2026-08-09 alongside the scroll-laggy item
     below (`docs/issues/2026-08-09-fab-open-and-list-scroll-jank.md`), which confirmed the same
     mechanism (ART JIT-compiling this process's cold code paths under a lock the main thread's
     rendering work contends on) recurs on both screens, and decomposed into **M13** (an Android
     Baseline Profile), 2026-08-10, closed the same day. 13.2's own scroll-based measurement
     (`archive/CHECKLIST-DONE.md`) left this "not confirmed" since it never directly timed FAB-open
     against a baseline — a same-day addendum did, with `dumpsys gfxinfo`/`framestats`
     (tap-to-settled-frame, cold process, `am force-stop` between runs): FAB→editor 245ms/250ms
     across two runs, row-tap→detail 242ms/250ms — indistinguishable, read as fixed at the time.
     **A second same-day investigation found that verdict was measuring an unapplied profile**
     (`docs/issues/2026-08-10-editor-open-stall-and-unapplied-profile.md`): `dumpsys package`
     showed `[status=verify] [reason=install]` on the exact build variant the addendum measured —
     `adb install` never triggered `speed-profile` dexopt, and the project had no
     `androidx.profileinstaller` dependency to do it automatically outside Play. **Fixed**: added
     `androidx.profileinstaller` (`gradle/libs.versions.toml`, `androidApp/build.gradle.kts`),
     verified end-to-end on-device (fresh install → one launch → `ProfileInstaller` auto-fires →
     `[status=speed-profile] [reason=bg-dexopt]`, no manual force needed). Re-measured:
     editor-open worst frame **150ms → 117ms reproducibly**, a real ~22% improvement, not the
     "indistinguishable from list→detail" the addendum originally claimed — a further ~600-class
     first-touch load of Compose's text-field internals accounts for most of what remains (that
     doc's Findings 3–4), unscoped, not concentrated in any one composable (pickers: only 14% of
     the effect, tested by bisection). **The scroll-jank verdict, re-checked against the same
     correctly-compiled build, did not change** (94.8% jank, 107.53ms worst frame — statistically
     the same as 13.2's own 93%/101.9ms and 88%/107.3ms) — that "did not improve" result stands
     on its own, unaffected by the profile-application gap. See the doc's "What landed" section
     for full numbers.
- **The subscriptions list scrolls laggy — resolved, 2026-08-12.** Filed 2026-08-08 by the user;
  investigated 2026-08-09 (`docs/issues/2026-08-09-fab-open-and-list-scroll-jank.md`), together
  with the FAB item above on the hunch they shared a cause — confirmed true. A static code trace
  ruled out all three original guesses (missing `key`, unstable item type, ViewModel flow
  re-emission during scroll — none survive a read of
  `SubscriptionsScreen.kt`/`SubscriptionCard.kt`/`SubscriptionsViewModel.kt`). Two real causes
  turned up by trace instead:
  - **Coil loading ~20+ previously-unfetched logos at once on a fast fling, contending on a lock
    inside Coil's own disk-cache writer — fixed and verified, `a0cf54d`.**
    `AppModule.provideImageLoader`'s fetcher concurrency is now capped at 4
    (`fetcherCoroutineContext(Dispatchers.IO.limitedParallelism(4))`); on-device contention dropped
    from 18 events/50.6ms to 0 across two follow-up cold-scroll runs.
  - **The same JIT-compilation floor as the FAB item above — addressed by M13, now confirmed fixed
    on real hardware.** M13's Baseline Profile eliminates JIT-code-cache lock contention on the
    list-scroll path (confirmed on the AVD, 13.2), but 13.2's own AVD frame-jank measurement read
    flat-to-worse, leaving the user's real complaint unconfirmed either way. The 2026-08-12
    real-device addendum first confirmed the jank itself was real hardware, not an AVD artifact
    (`SM-A920F`, 89% janky cold, `gplayDebug` — a build variant that structurally cannot carry the
    profile). A same-day follow-up caught that gap and closed it: a signed `gplayRelease` build
    (which does carry the profile, and is what Play/F-Droid actually distribute) on that exact same
    device dropped janky frames from 83–90% to 3–11% and worst-case frame time from 150ms to
    44–57ms, reproduced across two cold runs. **The original complaint is confirmed fixed** — every
    real user already has this fix, since `androidx.profileinstaller` applies the bundled profile
    automatically outside Play too. Full numbers: the doc's three 2026-08-12 addenda.
- **The Subscriptions list flashed its empty-state text on every login — fixed and verified,
  2026-08-10, outside the checklist step process, same shape as `a0cf54d`.**
  Two compounding causes in `SubscriptionsViewModel`: (1) `_uiState`'s initial value defaulted
  `isLoading = false`, so the screen's very first frame — before `init`'s `load()` had a chance to
  run — read as "checked, found nothing" rather than "about to load"; (2) `onRefreshed()` cleared
  `isLoading` the moment the network call returned, which only proves the write reached Room, not
  that `observeCache()`'s own long-lived collector had re-run against it — a separate, genuinely
  slower, cross-thread hop. Fixed by seeding `isLoading = true` and by having `onRefreshed()` await
  a fresh `observeSubscriptions().first()` (which, unlike the long-lived collector, always re-runs
  its query against current state) before declaring the refresh done. Regression test needed a fake
  repository upgrade (`queryDelay`, modelling that a cold `Flow` collection genuinely re-queries,
  unlike a plain `StateFlow`) to actually reproduce the race rather than the atomic write the old
  fake collapsed it into.
- **The Login screen doesn't scroll — filed 2026-08-10 by the user, fixed and verified the same
  day, outside the checklist step process.** Investigated per
  `docs/issues/2026-08-10-login-screen-doesnt-scroll.md`: the checklist's own prior lead
  (`Arrangement.spacedBy(..., Alignment.CenterVertically)` on a `verticalScroll` `Column`,
  `LoginScreen.kt:107-114`) did not reproduce — on `Medium_Phone_API_36.1` (API 36), forcing real
  overflow via landscape still scrolled correctly by hand, keyboard open or not. The real repro
  needed the user's own physical device (`SM-A920F`, Android 10/API 29): there, opening the
  keyboard left the *entire* content area blank, not just the tail end unreachable. Root cause,
  found by the user directly: `androidApp/src/main/AndroidManifest.xml`'s `MainActivity` declared
  no `android:windowSoftInputMode`, so `imePadding()` (used here and in
  `AuthenticatedMainScreen.kt`) had no correct IME insets to push content against on that API
  level — API 36's own insets dispatch masks the gap, which is why the emulator never reproduced
  it. Fixed with a single `android:windowSoftInputMode="adjustResize"` on the activity.
- **TaigaMobileNova recently did a security review and a testing overhaul — investigated
  2026-08-11, left this list to become M17 on the security half.** Filed 2026-08-10 by the user.
  Read `TaigaMobileNova/docs/security/` (`masvs.md`, `masvs-review-plan.md`) and `docs/testing/`
  (`improvement-plan.md`, `survey.md`, `compose-ui-test-spike.md`) in full, then checked both
  against WallosMobile's actual source rather than assuming the parallel holds. **Security: real
  gap, decomposed into M17** (see its preamble above for the full comparison — short version:
  WallosMobile already has a Keystore-backed cipher over the API key and a ported
  `CompositeTrustManager`, both further along than Taiga's own starting point, but Network/Auth/
  Platform/Code/Privacy/Resilience have never been reviewed at all). **Testing: next milestone
  after M17, not folded into it — became M19, now closed too.** Taiga's Compose UI test sweep runs via a `jvmTest` source set
  (Compose Desktop test artifacts), and WallosMobile declares no `jvm()` target, so that exact
  mechanism doesn't transfer as-is — but that's a setup gap for the next milestone to close, not a
  reason to drop the idea: once M17 closes, scope whether to add a `jvm()` target (so
  `runComposeUiTest` can run in `jvmTest` the same way Taiga's does) or build out the
  `androidDeviceTest` route instead (3.3 already paid part of that setup cost). The settled
  no-Kover-floor decision is unaffected either way — Taiga's survey/heuristics work didn't surface
  anything that reopens it.

