# 177 — F-Droid can't build (v1.2.0 not reproducible)

**Status:** Done
**Link:** https://github.com/Grigoriym/Wallosmobile/issues/177   **Updated:** 2026-12-09

## Report

Filed by an F-Droid maintainer, linking checkupdates-bot job
[18672571097](https://gitlab.com/fdroid/checkupdates-bot-fdroiddata/-/jobs/18672571097). The report
says: "we usually advise to clean all caches, clean gradle cache, clone a fresh tree, check out the
tagged commit, then rebuild a new APK", and asks whether we build with GitHub Actions. We do:
`release.yml` builds the release APK.

From the job log:

- F-Droid built `com.grappim.wallosmobile.fdroid:8` (v1.2.0) from commit `b88417ba`.
- It ran `gradlew-fdroid assembleFdroidRelease` with Gradle 9.9.3 and the usual four prebuild `sed`s.
- The build itself succeeded.
- The reproducible-build check failed against our
  `releases/download/v1.2.0/androidApp-fdroid-release.apk`, with `CHUNKED_SHA256 digest mismatch`.
- Differing entries: `assets/dexopt/baseline.prof`, `classes.dex`, `classes2.dex`.

v1.0.4 through v1.1.1 used the same recipe and passed.

The reporter's suggestion (clean caches, rebuild) amounts to "your release build was polluted". That
was tested below as a hypothesis. It is not the cause.

## Findings

1. **F-Droid's APK is the normal output of our source.** The failed APK came from the job's
   artifacts (`tmp/com.grappim.wallosmobile.fdroid_8.apk`). A local build of `b88417ba` with the same
   `sed`s on OpenJDK 21 produced a `classes.dex` byte-identical to it.
2. **The whole difference is one R8 decision.** `dexdump -d` of both APKs, ignoring the
   `r8-map-id-…` source-file string:
   - The only difference is in obfuscated method `g31.x`, a suspend function. Its last parameter is
     typed `Lx70;` (`ContinuationImpl`) in the GitHub APK and `Lw70;` (`Continuation`) in F-Droid's.
   - That accounts for 10 lines in `classes.dex` and none in `classes2.dex`.
   - `baseline.prof` differs only because it is keyed to the dex.
3. **R8 is nondeterministic on identical inputs.** The R8 is 9.5.29, bundled with AGP 9.5.3 (from
   the `~~R8{…}` marker in the dex).
   - 6 full `--rerun-tasks` builds of the same tree on one machine and JDK gave map-id `2ee59302`
     (the GitHub variant) 4 times and `94339850` (the F-Droid variant) 2 times.
   - 8 runs of `minifyFdroidReleaseWithR8 --rerun` alone, on fixed class inputs, gave `2ee59302`
     7 times and `94339850` once.
   - So R8 by itself flips. The Kotlin compile, the Gradle build cache and the JDK are not needed to
     explain it.
4. The GitHub release run (Actions run 47389335015) did take most Kotlin compiles `FROM-CACHE`, but
   it ran `minifyFdroidReleaseWithR8` fresh. Given finding 3, caches are not the cause. Cleaning them
   would not help.

## Root cause

R8 9.5.29 (AGP 9.5.3) does not always produce the same output from the same input. When it
optimizes `g31.x`, it sometimes narrows the continuation parameter to `ContinuationImpl` and
sometimes leaves it as `Continuation`. Our GitHub release build and F-Droid's build landed on
different outcomes. The exact R8 pass responsible is not identified. It is presumably parameter-type
strengthening, but that is inference.

## Impact

- F-Droid users do not get v1.2.0 until a build matches.
- Every future release has the same random chance of failing. Locally, the more common variant came
  up about 11 times in 14, so a single F-Droid rebuild has roughly a 20–30% chance of failing again.
  That rate comes from one machine.
- No effect on app behaviour. Both variants are correct code.

## Open questions

- Is this R8 behaviour new in AGP 9.5.3 / R8 9.5.29? v1.1.1 used AGP 9.5.1 and passed, but with this
  rate it could have passed by luck.
- Does a newer R8 fix it? Not checked.

## Options

1. **Ask F-Droid to retry the build. Release nothing.**
   - Pros: zero changes. Our APK is a legitimate output, and F-Droid's next run has roughly a 75%
     chance of matching it.
   - Cons: it is luck. It may need more than one retry, and it costs a maintainer's time each time.
     It does nothing for the next release.
2. **Pin an R8 version that is deterministic for this code** (an explicit `com.android.tools:r8`
   on the build-logic/buildscript classpath).
   - Pros: fixes the cause for every release.
   - Cons: we don't yet know such a version exists. Each one would need testing many times, since
     one run proves nothing. A pin would drift from AGP and need maintenance.
3. **Add a release-time guard.** `release.yml` would build the fdroid release twice (R8 rerun) and
   fail if the map-ids differ.
   - Pros: catches a flaky release before it ships.
   - Cons: it only detects the problem, and with ~20% flip odds it misses most cases. It also adds
     minutes to every release.
4. **Report the bug upstream** (Google issuetracker, R8 component), with both APKs and the rerun
   counts.
   - Pros: the real fix lives there.
   - Cons: slow. On its own it does not unblock v1.2.0.

**Recommendation:** do 1 now and 4 alongside it. Reply on #177 with the findings: our build is
legitimate, R8 is nondeterministic, please retry. File the R8 bug. Revisit 2 when the next AGP/R8
bump lands, by re-running the 8× R8 rerun test above. Skip 3: it costs time and catches too little
to be worth it.

## Decision

The user chose option 2, pinning R8, plus a check that runs only on release PRs (2026-12-09). Option
1 still applies to v1.2.0 itself: F-Droid needs to retry its build, because our published APK came
from the flaky R8.

## What landed

- `com.android.tools:r8:9.6.1` is on the root `buildscript` classpath (`r8` in
  `gradle/libs.versions.toml`), ahead of AGP's bundled 9.5.29. The dex marker confirms
  `"version":"9.6.1"`.
  - 30 runs of `minifyFdroidReleaseWithR8 --rerun` on the same tree all gave one map-id,
    `c5ba7f7c`.
  - On 9.5.29, the same test flipped 1 run in 8. That was on the v1.2.0 tree; `dev` differs from it
    only in docs and CI.
- `.github/workflows/r8-determinism.yml` runs only on a `release/*` → `master` PR. It reruns R8 ten
  times and fails on more than one distinct map-id. The loop was dry-run locally with two runs.
- A smoke test of the `fdroidRelease` APK built with 9.6.1 passed on the Pixel_10a AVD:
  - cold start;
  - a list refresh (`get_subscriptions` 200 in the Wallos log);
  - a subscription detail, with every field decoded;
  - no crash.
- Not done: the upstream R8 report (option 4). It is optional now that the pin holds.
