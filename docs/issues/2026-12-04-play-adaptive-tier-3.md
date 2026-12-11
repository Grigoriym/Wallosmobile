# 2026-12-04 — Google Play adaptive quality standards: Tier 3 audit

**Status:** Awaiting decision
**Link:** `docs/revisit.md` §6;
[Google Play post](https://developer.android.com/blog/posts/google-play-adaptive-quality-standards),
[Tier 3 checklist](https://developer.android.com/docs/quality-guidelines/adaptive-app-quality/tier-3),
[Tier 2 checklist](https://developer.android.com/docs/quality-guidelines/adaptive-app-quality/tier-2)
**Updated:** 2026-12-04

## Report

From April 2027, Play blocks publishing and updates for any app below Tier 3 ("Adaptive ready").
The Play listing also needs 3 foldable screenshots. Requested by gregory: check the app against
Tier 3, on a tablet and a foldable, and propose a fix plan. Don't implement anything yet.

Scope is the `gplay` flavor's Play listing. F-Droid doesn't apply these rules.

## What Tier 3 asks, and what applies here

| Test ID | What it checks | Applies? |
|---|---|---|
| `T-Config_Orientation` | No letterboxing or compatibility mode in portrait, landscape, multi-window and on an unfolded foldable. Content fits. Resize works. | Yes |
| `T-Config_State` | Scroll position, typed text (and playback) survive rotation, fold/unfold, resize, minimize/restore. Run on every screen with scrolling or text entry. | Yes |
| `T-Config_Combinations` | The same, with changes chained (resize then rotate, rotate then fold). | Yes |
| `T-Multi-Window_Functionality` | Fully usable in multi-window at every size, orientation and fold state. | Yes |
| `T-Multi-Window_Focus` / `_Resources` | Keeps updating when not focused; releases the camera or mic. | Mostly no. There's no media, camera or mic. |
| `T-Camera_Preview`, `T-Media_Projection` | Camera preview and screen capture. | No. The logo picker uses the system file picker. |
| `T-Keyboard_Input` | External keyboard typing, and switching between hardware and virtual keyboards without a relaunch. | Yes |
| `T-Mouse_Trackpad_Basic` | Click, select and scroll with a mouse or trackpad. | Yes |
| `T-Stylus_Basic`, `T-Stylus_Text_Input` | Stylus navigation, and handwriting into text fields on API 34+. | Yes. Compose gives both by default. |

Google's procedure names a large screen (`sw >= 600dp`) and two specific emulators,
**Foldable (1:1 inner display)** and **Foldable (4:3 inner display)**, on API 31+.

## Findings

Devices used: `Pixel_Tablet` (API 36, 2560×1600, `sw800dp`) and `Pixel_9_Pro_Fold` (API 36, created
for this audit: outer screen 1080×2424, inner 2076×2152). Build: `gplay` debug from `dev` at
`f1b5526`. Backend: the live instance on port 8282.

### Already passes

1. **No letterboxing, no compatibility mode.** `MainActivity`
   (`androidApp/src/main/AndroidManifest.xml:17-20`) sets no `screenOrientation`, no
   `resizeableActivity="false"` and no `maxAspectRatio`, and `targetSdk` is 37
   (`gradle/libs.versions.toml:26`). On device the app filled the screen in every configuration
   tried: tablet portrait and landscape, a tablet freeform window, and the foldable folded and
   unfolded.
2. **Typed text survives every configuration change tried.** Login fields (URL, username) survived
   a tablet rotation and an unfold→fold. Subscription editor fields (Name, Notes) survived tablet
   rotation, unfold→fold, and freeform resizes down to an 800×600 px window. Mechanism: every
   form's text lives in its ViewModel's `MutableStateFlow`, and the ViewModel outlives the
   Activity. On top of that, `grappim-kit-navigation`'s `NavigationState` installs
   `rememberSaveableStateHolderNavEntryDecorator` and `rememberViewModelStoreNavEntryDecorator` for
   every entry (`grappim-kit/navigation/.../NavigationState.kt:107-108`).
3. **List scroll position survives.** The Subscriptions list (`SubscriptionsScreen.kt:148`, a
   `LazyColumn` with its default, saveable state) kept the same top row through two tablet
   rotations, four freeform resizes (900×1600, 2300×800, 1300×1600, back to the start), and two
   unfold/fold cycles. Dashboard, Categories, Currencies, Household, Payment methods and Trusted
   certs use the same default `LazyColumn` state. *Inference, not tested one by one.*
4. **Sheets and dialogs driven by ViewModel state survive.** The filter sheet stayed open across a
   freeform resize. Every `AlertDialog` (delete confirmations, the certificate prompt) is shown
   from UI state that lives in the ViewModel. *Code reading, not each one driven.*
5. **Multi-window works.** In a tablet freeform window the app laid out and stayed usable at every
   size tried, including 800×600 px, with nothing clipped.

### Gaps

6. **An open dropdown or date picker closes on any configuration change.**
   `SubscriptionEditorScreen.kt:385` (`PickerField`'s `isExpanded`) and
   `SubscriptionEditorScreen.kt:453` (`DateField`'s `isOpen`) use plain `remember`. Confirmed on
   the tablet: the "Next payment" `DatePickerDialog` and the Currency `ExposedDropdownMenu` were
   both gone after a freeform resize. Any date already chosen inside the open dialog is lost too.
   This is the only `remember`-held UI state in a feature screen.
   **Fixed 2026-12-11 (29.1):** both flags are `rememberSaveable`; on the tablet all seven pickers
   stayed open through rotation and a picked-but-unconfirmed date was kept.
7. **The subscription editor's scroll position moves on a configuration change.**
   `SubscriptionEditorScreen.kt:149` (`verticalScroll(rememberScrollState())`). Reproduced on both
   devices, each time:
   - tablet, portrait → landscape → portrait: the top row went from "Currency" at y=272 to
     "Price" at y=240, about 130 px back up;
   - foldable, folded → unfolded → folded: "Category" went from y=388 to y=544, 156 px back up.

   The Subscriptions list doesn't drift, so the cause is specific to this screen. **Root cause not
   confirmed.** Two candidates: `ScrollState` being clamped to a smaller `maxValue` in the
   intermediate layout, or focus-driven `bringIntoView` on the still-focused text field. In both
   runs a text field kept focus after the keyboard was dismissed. The other editors (category,
   currency, household member, payment method, custom headers, login) use the same
   `verticalScroll(rememberScrollState())` shape but are mostly too short to scroll on these
   devices. Not checked on a phone in landscape, where they would scroll.
   **Fixed 2026-12-11 (29.2):** it was clamping, not focus — the drift reproduced with nothing
   focused. The shell hid its top bar until each screen's `LaunchedEffect` set a config, so the
   first frame after recreation was 64 dp taller and `maxValue` dipped (tablet 304 → 176, foldable
   1194 → 1038), clamping the restored value. The bar is now always laid out. Holds on the tablet
   (four rotations) and the foldable (fold/unfold at value 1118); the currency and payment-method
   editors hold in phone landscape; category and household-member don't scroll there.

### Not tested

8. **Split-screen on the foldable.** `am start --windowingMode 6` put Settings into multi-window
   but left the app fullscreen, and adb has no clean way to pair two tasks. Tablet freeform
   resizing covered the same configuration changes.
9. **Google's two named foldable emulators (1:1 and 4:3 inner display).** Only Pixel 9 Pro Fold
   was used. Its inner display is close to 1:1 (2076×2152).
10. **External keyboard attach/detach, mouse/trackpad, stylus.** The manifest declares no
    `configChanges`, so attaching a keyboard (`keyboard|keyboardHidden`) recreates the Activity.
    Findings 2–3 say state comes through that, but it hasn't been driven. Whether Play counts an
    Activity recreation as the "relaunch" `T-Keyboard_Input` forbids is an open question.
11. **Desktop minimize/restore and maximize/restore.** These are the same Activity-recreation path
    as a resize. Not driven separately.

### Tier 2 (optional, for the badge): known gaps

- Every screen is single-pane and stretches to full width. `SubscriptionsScreen.kt:148`'s rows
  span 2560 px on the tablet, and the login fields (`LoginScreen.kt:151`) and editor fields fill
  the width. Tier 2 wants max widths, and list-detail where it fits (Subscriptions → detail is
  the obvious pair).
- The shell is `grappim-kit-uikit`'s `DrawerWidget` (`AuthenticatedMainScreen.kt:73`), a modal
  drawer at every width. Tier 2 wants a navigation rail or a permanent drawer on expanded widths.
- Nothing in the codebase reads a window size class. `material3-adaptive` isn't a dependency.
- Keyboard navigation, shortcuts, Esc-to-close and hover states haven't been audited.

## Root cause

There's no single root cause, and most of Tier 3 already holds. The app was never locked to an
orientation, and its state already lives in ViewModels behind Nav3's saveable/ViewModel entry
decorators. The two confirmed gaps are local to `SubscriptionEditorScreen.kt`: picker open-state
in plain `remember` (`:385`, `:453`), and a scroll drift (`:149`) later traced to the shell's
top bar appearing a frame after a recreation (finding 7).

## Impact

Without fixes, a reviewer following `T-Config_State` on the subscription editor would see the
scroll position move, and an open date picker or dropdown vanish, on rotation or fold. That's the
risk to the April 2027 deadline. Nothing else found would fail Tier 3. Users only hit it by
rotating or folding with the editor open, and nothing is lost except the open popup and the
scroll offset: typed text survives.

## Open questions

- Does Play treat the drift in finding 7 (~150 px, not a reset to the top) as failing
  "scroll position is unchanged"? Fixing it is cheaper than finding out.
- Does an Activity recreation on keyboard attach count as a "relaunch" under `T-Keyboard_Input`?
  If yes, the fix is declaring `configChanges` on `MainActivity`, which changes far more than the
  keyboard path. Doesn't block the plan below: part 4 answers it before anything changes.
- Is the Tier 2 badge wanted at all? It's a separate, much bigger decision.

## Options

**A. Fix the two confirmed gaps, then run the untested items by hand (recommended).** Small,
local changes, and they close everything found. Con: findings 8–11 are still only covered by a
manual pass, not by anything automated.

**B. Option A, plus declare `android:configChanges` on `MainActivity`** (orientation, screenSize,
smallestScreenSize, screenLayout, keyboard, keyboardHidden, density, uiMode) so Compose handles
every change without recreating the Activity. Common advice for single-Activity Compose apps, and
it would probably also hide finding 7. Cons: resource reloads (locale, night mode) stop happening
automatically. `MainActivity.applyEdgeToEdge` and anything else reading configuration in
`onCreate` would need re-checking. It also masks real state-loss bugs instead of fixing them, and
process death still recreates everything. Too wide for what was found: keep it in reserve in case
part 4 shows Play counts recreation as a relaunch.

**C. Do nothing until closer to April 2027.** The gaps are small and the trigger is months away.
Con: the foldable screenshots and the manual pass still have to happen before the first 2027 Play
release, and the fixes are cheap now.

**Tier 2** is a separate decision, not part of any option above: list-detail for Subscriptions, a
nav rail on expanded widths, and max widths on forms. That's M–L work across `composeApp`,
`uikit` and `feature:subscriptions:ui`, and it needs a `material3-adaptive` dependency. Recommend
deferring it until Tier 3 is closed and the badge is actually wanted.

## Proposed plan (Option A), parts independently testable

Sizes: **S** ≤ half a day, **M** ≤ 2 days, **L** more.

1. **Picker open-state survives configuration changes. S.** `rememberSaveable` for `isExpanded`
   (`SubscriptionEditorScreen.kt:385`) and `isOpen` (`:453`). Also save the date-in-progress
   inside the open `DatePickerDialog`: `rememberDatePickerState` is already saveable, but it has
   to be checked that it isn't recreated when `isOpen` flips. Verify: a
   `feature:subscriptions:ui` `androidDeviceTest` using `StateRestorationTester` (open the
   picker → `emulateSavedInstanceStateRestore()` → assert the dialog is still shown), failing
   before the change. Then by hand on the tablet: open each picker, resize, and it's still open.
2. **Editor scroll position is unchanged after rotation/fold. S–M (cause first).** Confirm which
   candidate in finding 7 is the cause: repeat the tablet rotation with no field focused (tap
   outside first). If the drift goes away, it's focus `bringIntoView`, and the fix is clearing
   focus when the keyboard hides or not restoring focus. If it stays, log `scrollState.value` and
   `maxValue` across the change to catch the clamping. Verify: on the tablet and the foldable,
   scroll the editor to the middle, rotate and fold/unfold, and the top row's bounds are identical
   before and after (the same dump comparison used in this audit). Then check the other
   `verticalScroll` editors in phone landscape, where they do scroll.
3. **Manual pass of the untested items. S.** On Google's two named emulators (Foldable 1:1 and
   4:3 inner display, API 31+): split-screen with another app via the launcher's own UI, resize the
   divider, and run `T-Config_Combinations` (resize then rotate, rotate then fold) on Subscriptions
   and the editor. Record pass or fail per test ID here.
4. **Keyboard, mouse, stylus. S.** On the tablet AVD: attach and detach a hardware keyboard while
   typing in the editor, and check text, focus and scroll survive. Click, select and scroll with
   the emulator's mouse. Handwrite into a text field with the stylus (API 34+). This answers the
   `configChanges` question above: only if it fails, propose Option B as its own part.
5. **Foldable screenshots for the Play listing. S.** Folded and unfolded, on a foldable AVD, after
   parts 1–2 land. A Play Console task, not a code change.

Parts 1 and 2 are code changes, one PR each. Parts 3–5 change nothing in the repo except this doc
and the listing.

## Decision

Option A approved by gregory, 2026-12-11. Decomposed as M29 in `docs/CHECKLIST.md`: parts 1–2
are 29.1–29.2, parts 3–4 are merged into the 29.4 sign-off pass, part 5 is 29.5. 29.3 (restore
keyboard focus after recreation, optional) was added from TaigaMobileNova's own Tier 3 work, which
finished 2026-12-07 (`TaigaMobileNova/docs/play-adaptive-quality/IMPLEMENTATION_PLAN.md`). Its two
structural bugs don't apply here: the shell is drawer-only, and nothing calls `Navigator.resetTo()`.
29.3 was done the same day: the keyboard now comes back after a rotation or fold (plan §7.1).
For 29.4 to judge: after that restore the cursor sits at the start of the text, not where it was.
The fields take a `String`, so the selection isn't kept. The text and the keyboard are, and
`T-Config_State` only checks text.

Side note, not a Tier 3 blocker: `MainActivity.onCreate` calls
`appUpdateChecker.checkAndRequestUpdate(this)` on every recreation, so each rotation or fold runs a
Play in-app update check on `gplay`. Taiga has the same call and left it.
