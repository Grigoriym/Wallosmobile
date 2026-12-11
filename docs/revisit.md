# Revisit list

Findings worth fixing that are bigger than "small and isolated" — deferred here instead of fixed
inline, per `docs/CHECKLIST.md`'s M17 instructions. Numbered, not dated; each entry stays until
it's actually done, then gets deleted (git has the history).

## 1. No mobile-side renewal notifications

Raised 2026-08-24 while explaining what the subscription editor's "Notify before renewal" switch
(`SubscriptionEditorScreen.kt`) actually does: it only writes the server's own `notify` /
`notify_days_before` fields (`docs/WALLOS_API.md` §3.12). Delivery is entirely Wallos'
`endpoints/cronjobs/sendnotifications.php` cron job, through whatever channel (email, Discord,
ntfy, …) is configured on the server — confirmed there is **no** notification code anywhere in
this app (`NotificationManager`, `NotificationCompat`, `WorkManager`, `POST_NOTIFICATIONS`: zero
hits). A self-hosted instance with no channel configured server-side gives the toggle no effect
at all, silently.

Worth investigating, not fixing inline: whether this app should grow its **own** local
notification, independent of the server's channels — e.g. a `WorkManager` job that reads the
already-cached `core:storage` rows and posts a reminder for renewals due soon, using
`notify`/`notify_days_before` as the per-subscription opt-in it already is. Needs its own design
pass: `POST_NOTIFICATIONS` runtime permission (Android 13+), a notification channel, a schedule
that doesn't fight the existing refresh cadence, and a decision on whether it duplicates or
replaces the subtitle now on that switch (added the same session, `SubscriptionEditorScreen.kt`'s
`SwitchRow` `subtitle` param) once it exists.

## 2. Only Subscriptions survives offline — Dashboard (and everything else) has no cache

Raised 2026-08-24: offline, the Dashboard's Monthly/Period budget cards show the raw "Couldn't
reach that server…" error instead of a stale banner over old numbers, and the "Showing saved data"
banner (`StaleBanner`, `feature/subscriptions/ui/.../widgets/`) exists only on the subscriptions
list. Both are the same root cause, not two bugs: `feature:subscriptions` is the **only** module
with a Room cache (`grep`-confirmed — `core.storage.db`/`@Dao`/`RoomDatabase` usage is nowhere
under `feature/dashboard`, `feature/paymentmethods`, `feature/household` or `feature/profile`).
`DashboardRepository`'s own docstring says so on purpose ("no cache behind either call... every
call is a round trip", M8) and `DashboardUiState`'s docstring: "No cache behind any of the
sources" — there is no cached row for a failed call to leave standing, so `isLoading` is the only
state that screen has. `StaleBanner`/`isStale`/`isFailed` (plan §7.1) are a real pattern, but they
depend on a DAO `Flow` existing to be stale *over* — Dashboard has none.

Not a small fix: making the banner "app-wide" means giving Dashboard, Payment Methods, Household
and Profile the same `observe*`/`refresh*` + Room cache architecture Subscriptions got in M3 —
schema, DAOs, mappers, `isStale`/`isFailed` derivation, tests, per feature. Worth a real design
pass per feature (is `get_monthly_cost`/`get_period_budget` even meaningful to cache as a stale
snapshot, or would a cached number just be actively misleading once it's a day old — unlike a
subscription row, which doesn't change shape when stale) before deciding which of these four
modules actually gets one, rather than mechanically repeating M3 four times.

## 3. `MoneyFormatter` (and anything built on it) is fixed-format, not locale-aware

Raised 2026-08-24 while looking at `DashboardViewModel.kt:106`'s
`usedPercent = monthlyBudget?.let { "${moneyFormatter.format(it.used, "")}%" }.orEmpty()` — the
literal `%` appended in Kotlin rather than through a string resource. Checked and left alone for
now: `MoneyFormatter`'s own docstring already commits to this on purpose ("The grouping and the
decimal point are fixed... not taken from the device locale... A locale-aware formatter is
possible later... and is not what v1 wants") and the web mirrors it exactly (`index.php:286`,
`:344`: `number_format($…, 2)."%"`, no translation string for the sign either) — so this one
call site isn't a new inconsistency, just the same already-declared decision surfacing again.

Worth a real pass once the app actually ships more than one locale (`strings/…/composeResources/`
has only a `values/` directory right now — no `values-xx` exists yet, so there is nothing to be
inconsistent *with* today): `MoneyFormatter.format` mixes two concerns that a locale-aware version
would need to split — matching the *server's* number shape (thousands/decimal separators, which
must stay fixed regardless of device locale, since the app has to agree with whatever the same
instance renders) versus symbol/percent *placement*, which varies by locale (`"42 %"` vs `"%42"`)
and currently doesn't. The docstring already names the mechanism (`expect`/`actual` over the
platform `NumberFormat`) and the tradeoff (out of reach of a host test) — this entry is only to
make sure it doesn't get re-litigated from scratch, and to catch every fixed-format call site
(not just this one `usedPercent` line) in the same pass rather than one at a time.

## 4. No deep-link readiness plan yet

Found 2026-09-01 while triaging the HedvigInsurance findings from `agentic-grappim`'s old
reference-app-scouting investigation doc (since retired/folded into
`agentic-grappim/skills/mobile-patterns/`). Three of that scan's patterns share one trigger — none is worth adopting
today, all three become the right move the moment deep links (or any synthetic/reconstructed back
stack) land:

- **Nav-key marker interfaces** (Hedvig: `TopLevelTabRoot`, `DeepLinkAncestry`, etc.) for letting
  the shell ask "does this screen do X" without importing the feature — WallosMobile's drawer shell
  currently has exactly one cross-cutting need (which items show in the drawer), handled fine by
  plain state; not worth the interface machinery for one property.
- **`navigateUp` reserved for the top-bar back arrow, everything else uses a plain pop** —
  `grappim-kit-navigation`'s `Navigator.goBack()` is WallosMobile's only pop primitive, so there is
  no deep-link-aware/plain-pop split for this discipline to protect yet. Confirmed no deep-link
  code exists anywhere in the repo (grepped while checking this).
- **Deep-link matcher aggregation + pending-deep-link-while-logged-out queue** — the actual
  mechanism a deep-link feature would need; nothing to build until one is planned.

Not fixing inline because there's nothing to fix — no code exists to hold the discipline yet, and
adding the marker interfaces/split/queue speculatively would be exactly the kind of unrequested
"flexibility" `CLAUDE.md`'s Simplicity-first rule warns against. Revisit when a deep-link feature
(or a second tab-parking-style shell need) is actually planned — that session should read
`docs/architecture/navigation-and-di.md` in `/home/gregory/proj/HedvigInsurance` for the worked
mechanism rather than re-deriving it.

## 5. Android 17 local network access: what 28.10 left open

**Plan §4.5c has the design.** Found 2026-10-30 testing PR #107 on a Pixel 11 Pro.

- **Not tried on a device:** `https` on a local address, a hostname resolving to a private address,
  and a real update from 1.0.4, which can't be staged (the old build can't log in on Android 17, and
  an API 36 AVD never asks). Turning the permission off in system settings stood in for the update.

Delete each bullet as it's closed.

## 6. Google Play adaptive quality standards (April 2027)

Google Play post, 2026-11-18:
[Google Play adaptive quality standards](https://developer.android.com/blog/posts/google-play-adaptive-quality-standards).
Added by gregory, 2026-12-04. Applies only to the `gplay` flavor's Play listing; the `fdroid`
flavor and its F-Droid listing are unaffected.

**What Play will require from April 2027** (from the post; the tier checklists are summarised in the audit doc below):
- **Tier 3, "Adaptive ready" — mandatory.** Fill the available display area with no letterboxing
  or compatibility mode, and preserve state (scroll position, text input, media playback) across
  rotation, fold/unfold and resizing, including multi-window. An app below this "will no longer be
  able to publish or update on Google Play".
- **3 foldable screenshots** on the Play listing, on top of the 2 phone ones, required for any
  listing update. Already uploadable in Play Console (Grow > Store presence > Store listings).
- **Target API 37** for new apps and updates, from August 2027. Already met: `targetSdk = "37"` in
  `gradle/libs.versions.toml`.

**Optional, for Play badging:** Tier 2 "Adaptive optimized" (responsive multi-pane layouts,
external keyboard/mouse/trackpad/stylus support) and Tier 1 "Adaptive differentiated" (postures,
multi-instance, etc.).

**Audit, 2026-12-04:** `docs/issues/2026-12-04-play-adaptive-tier-3.md`. Tested on a tablet and
a foldable AVD. Already passes: no letterboxing, typed text and list scroll survive
rotation, fold/unfold and freeform resizing, and multi-window works. Two gaps, both in
`SubscriptionEditorScreen.kt`: an open dropdown or date picker closes on any configuration change,
and the editor's scroll position moves about 150 px. Split-screen on a foldable, Google's two named
foldable emulators, and keyboard/mouse/stylus weren't driven. The doc has a 5-part fix plan, all S
or S–M, awaiting gregory's review. Tier 2 gaps (single-pane everywhere, modal drawer at every
width, no window size class) are listed there too, as a separate decision.

**What to do:**
1. Read the real checklists:
   [Tier 3](https://developer.android.com/docs/quality-guidelines/adaptive-app-quality/tier-3) and
   [Tier 2](https://developer.android.com/docs/quality-guidelines/adaptive-app-quality/tier-2).
   Done 2026-12-04.
2. Audit the app against Tier 3 on a tablet and a foldable AVD. Done 2026-12-04 (link above).
   Next: the fix plan, decomposed as M29 in `docs/CHECKLIST.md` (2026-12-11).
3. Capture the foldable screenshots (folded and unfolded) for the Play listing.

**Trigger:** before April 2027. Any Play release of the `gplay` flavor after that date is blocked
until Tier 3 passes.
