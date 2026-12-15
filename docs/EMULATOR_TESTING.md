# WallosMobile — Emulator testing

Project-specific facts for the `emulator-testing` skill (`agentic-grappim`, symlinked at
`~/.claude/skills/emulator-testing`). Generic adb/`uiautomator` technique — coordinate
scaling, dump gotchas, `am kill` vs `force-stop`, DataStore-planting mechanics, form
filling, network toggling — lives in that skill, not here. This file is only what's
true about *this* app: its ids, its AVD, and the gotchas found by verifying its own
screens.

Backend/server-side test fixtures (the scratch currency-conversion instance, the TLS
front, the 2FA instance, the live `gregorz` account) are **not** emulator-testing
technique and stay documented in `CLAUDE.md`'s "The Wallos API will surprise you"
section and `docs/local-info.txt` — this file only covers the device side.

## Device facts

- AVD: machine-specific — `docs/machine.local.md`. The notes below were found on
  `Medium_Phone_API_36.1` (Medium Phone, API 36.1).
- Package ids: `com.grappim.wallosmobile.debug` (gplay, no suffix — use this day to day),
  `com.grappim.wallosmobile.fdroid.debug` (fdroid — substitute `installFdroidDebug`)
- Activity: `com.grappim.wallosmobile.MainActivity` (fully-qualified form required once
  the id carries the fdroid suffix)
- Backend for on-device `Verify:` lines: `http://10.0.2.2:8282` (the emulator's view of
  the host's `localhost:8282`) — creds in `docs/local-info.txt`. The Bash tool's sandbox
  blocks loopback, so `curl`, `adb` and the emulator process all need
  `dangerouslyDisableSandbox`.

## App-specific gotchas

- **`Medium_Phone_API_36.1` cannot reproduce Android 17's local network block** (plan §4.5c), and
  `10.0.2.2` isn't a real LAN path either. Anything about `ACCESS_LOCAL_NETWORK` needs the Pixel 11
  Pro. `run-as <pkg> nc` probes reach only with the screen on; include a public control
  (`1.1.1.1 443`), since with the phone dozing it fails too and the result means nothing. Read
  `dumpsys activity activities | grep topResumedActivity` before any `pm clear`/`pm revoke`: the
  user tests on `fdroid.debug` there, and a command aimed at `.debug` silently hits the wrong app.
- **An API 37 AVD does show the local-network prompt** ("Allow … to find, connect to, and determine
  the relative position of nearby devices?") on the first Connect to `http://10.0.2.2:8282`, and
  login waits behind it. Tap "Allow" by its dump bounds (2026-11-21, #140 verify).
  The deny button's label is `Don’t allow` with a typographic apostrophe (U+2019); pass it to `ui.py tap` exactly as `ui.py list` prints it, not as
  `"Don't allow"`. A fresh install (`adb uninstall` first) asks again (2026-11-23).
  Once the prompt has been denied, `pm revoke` (even with `pm clear-permission-flags … user-set
  user-fixed`) leaves it suppressed; `adb shell pm reset-permissions -p <pkg>` brings it back
  without losing the login. The AVD really blocks `10.0.2.2` while it's off: requests time out
  after ~10 s (2026-11-23).
  For a hostname that resolves to a private address, use `http://10.0.2.2.sslip.io:8282` (public
  DNS, answers `10.0.2.2`); with the TLS front, put that name in the leaf's SAN too. Both prompt and
  connect like `10.0.2.2` itself (2026-12-15, revisit #5).
  **A release build can't be put under the block, and doesn't need to be:** on the API 37.2 image
  `am compat enable` refuses a non-debuggable app ("user build"), yet the published 1.0.4
  (`fdroid`, which doesn't declare `ACCESS_LOCAL_NETWORK`) timed out to `10.0.2.2` anyway. So an
  old build can't log in there to stage an update test. The rootable API 37.0 `google_apis` image
  that could lift it doesn't boot headless on this kind of setup: `surfaceflinger` crash-loops
  under `swiftshader_indirect` and `swangle_indirect`, and `-gpu host` can't start a renderer with
  `-no-window` (2026-12-15).

- **This machine can have a real phone (`SM-A920F`, a Samsung Galaxy A9 on Android 10) connected
  over USB**, and `adb`/an `installXxxDebug` task silently prefers it over the AVD whenever no
  emulator is booted yet (16.5: `installGplayDebug -PgplayBuild` landed there on its first run of
  a session, install succeeding with no error). Always `adb devices -l` before trusting an install
  reached `Medium_Phone_API_36.1`, and boot the AVD explicitly rather than assuming it's the only
  device attached — the skill's own generic warning about this, not a one-off.
  A second real device turns up too: a Pixel 11 Pro over **wireless** adb (serial
  `adb-68131FDKX001L0-…._adb-tls-connect._tcp`, 28.9) — no cable to notice, so pass
  `-s emulator-5554` / `ANDROID_SERIAL=emulator-5554` to every `adb` and install call.

- **`screencap` is 1080×2400 while the returned image is scaled** — multiply screenshot
  coordinates by the display factor before `input tap`, or better, read a
  `uiautomator dump`'s real-pixel `bounds` instead. Mixing scaled and unscaled
  coordinates mid-session is silent: no error, the tap just lands on whatever was
  underneath.
- **An unfiltered Subscriptions list can look filtered.** The default sort is Next payment,
  and on the real dataset every Inactive row has a past date, so the first screen is all
  Inactive rows. Scroll *down* before concluding a status filter is on, or read the stored
  criteria instead: `run-as com.grappim.wallosmobile.debug cat
  files/datastore/wallos_storage.preferences_pb | strings`, key `subscriptions_criteria`
  (absent = nothing saved). An agent-qa executor misread exactly this (2026-11-24).
- **A `DateField`'s own placeholder** (e.g. "Next payment", "Start date" on the
  subscription editor) **is invisible to a dump text search while empty** — unlike a
  plain `OutlinedTextField`'s placeholder, which shows up fine. The transparent
  click-overlay `Box` used for `next_payment`/`start_date` (`DatePicker`/
  `DatePickerDialog`) seems to swallow that semantics node. Compute the field's centre
  from the screenshot or from neighboring fields' spacing instead of trusting an empty
  grep.
- **`DatePickerDialog`'s calendar day is labelled by its full date** ("Friday, August 14, 2026"),
  not the visible digit — grep the digit and you'll hit the wrong node. Since JetBrains material3
  1.10 (seen 2026-12-11, 29.1) that string is the node's `text`, not `content-desc`; grep for
  both. The dump's `selected` attribute stays `false` on a picked day, so confirm a pick by
  pressing OK and reading the field in a screenshot.
- **An `ExposedDropdownMenuBox` anchor's clickable region is the whole field box**, label
  to bottom border, not a narrow strip around the value.
- **Setup/login screen fields grow mid-flow**: a cleartext-HTTP warning and an SSO
  notice can appear *between* the URL field and the credentials fields once the URL is
  typed, so coordinates read off the initial screenshot are stale by the time
  credentials are entered. Re-screenshot (or use `uiautomator dump`) after typing the
  URL, before tapping further down the form.
- **Disconnect returns to a login screen that still has the last attempt in its
  fields** — login is state, not a route, so nothing is destroyed and typing again
  *appends* to what's already there (`gregorzgregorz`, a URL glued to the previous URL).
  The resulting error (`error_unreachable`) reads like a dead server, not like a stale
  field. Clear every field (`input keycombination 113 29` then `KEYCODE_DEL`) before
  retyping, or screenshot first to check.
- **A fresh boot of `Medium_Phone_API_36.1` can pop a "Try out your stylus" tutorial**
  over the first field tapped, eating every subsequent tap with no error. It has its own
  Cancel control, not a system back gesture — screenshot right after a cold boot before
  trusting typed input landed in the app.
- **A screenshot of the subscriptions list proves nothing about the network** — those
  rows are Room's and render identically whether the last refresh succeeded, failed, or
  never ran, and they survive a change of server (the app opens on the *previous*
  server's cached rows). `adb shell pm clear com.grappim.wallosmobile.debug` and log in
  again is the fastest way onto a known-clean state when verifying against a different
  Wallos instance. The **stale banner** ("Showing saved data") over a full list is the
  tell that on-screen rows belong to a server that's no longer the configured one.
- **Re-opening a drawer screen sends no request when its cache is fresh** — to make the
  Subscriptions list hit the server (e.g. to see a changed header or a dead server surface as the
  stale banner), pull to refresh (`adb shell input swipe 540 600 540 1600 500`); navigating back to
  it alone logs nothing (28.8).
- **Proving a request happened**: `adb logcat -c`, act, then
  `grep -E "REQUEST:|RESPONSE: |failed with exception"` — never `grep Ktor` alone, since
  one `get_subscriptions.php` response body is ~35 rows of JSON that buries everything
  else. An offline attempt logs `failed with exception:
  java.net.ConnectException` **twice per endpoint** (`core:api`'s retry re-sends once
  before giving up).
- **Airplane-mode toggling** (`adb shell cmd connectivity airplane-mode enable`/
  `disable`) fires the app's `NetworkMonitor` callback **twice** on this emulator — it
  carries two networks with `NET_CAPABILITY_INTERNET`, and only the second `onLost` is
  the real offline transition.
- **`am kill` vs `force-stop`**: use `am kill` (keeps task + saved-instance-state) to
  test the nav3 back stack and `rememberSaveable` — this is the check that caught the
  nav3 first-composition bug, where "Don't keep activities" did not. Use `force-stop`
  (discards both) to test anything Room owns, since it forces a real cold read from
  disk. Filter/sort selections live in ViewModel memory, so a `force-stop` resets them
  and the list can come back in a different order — a coordinate noted before the kill
  may open a different subscription after.
- **Relaunch after `am kill` with `am start -n
  com.grappim.wallosmobile.debug/com.grappim.wallosmobile.MainActivity`, not
  `monkey … LAUNCHER`.** `MainActivity` has no `launchMode` in the manifest (`standard`),
  and `am start -n` gets Android's task-reuse treatment for that case — it prints
  `Warning: Activity not started, its current task has been brought to the front` and
  resumes the same activity record (`sz=` stays 1), which is what actually exercises
  restore. `monkey` does not get this treatment and starts a **new** activity instance on
  top on every call, including the very first one after a kill (confirmed 11.1: `pidof`
  empty after kill, then one `monkey` call took `sz=` 1→2) — the app then reopens on
  `DashboardRoute`, the start destination, which reads exactly like a back-stack-restore
  bug but is really the relaunch technique creating a fresh activity rather than
  restoring the killed one. Re-run with `am start -n` before concluding restore is
  broken.
- **Run a kill cycle once, from a clean task**, regardless of relaunch command:
  `adb shell dumpsys activity activities | grep com.grappim.wallosmobile` (`sz=`) or the
  `ActivityTaskManager` logcat line's `numActivities` says whether the task is already
  dirty. `adb shell am force-stop com.grappim.wallosmobile.debug` resets it. Tapping
  About's GitHub link leaves the same kind of dirty two-activity task behind —
  `force-stop` both the app and the browser before starting a kill cycle that follows a
  link tap. The link itself is a logcat check, not a screenshot (the browser's own
  first-run page looks the same for every URL): `adb logcat -c`, tap, then
  `grep "ActivityTaskManager.*START"` for the `dat=`/`capturedLink=` fields. **This stops
  working once the URL is longer than a short path** — confirmed 2026-08-13 (22.1) on
  `https://github.com/Grigoriym/Wallosmobile/issues`: the `START` line's own `dat=` is
  elided to `dat=https://github.com/...` by `ActivityTaskManager`'s log formatting, not
  the real value. For a URL this long, screenshot Chrome's address bar instead (tapping
  it expands the truncated display) — slower, but it's the value that's actually true.
- **Theme check is a pixel, not an impression**:
  `python3 -c "from PIL import Image; print(Image.open('shot.png').convert('RGB')
  .getpixel((540, 220)))"` — `(26, 27, 31)` is `SurfaceDark`, `(253, 251, 255)` is
  `SurfaceLight`. Since dark/light can come from either the stored preference or the
  system default, verify with the two **diverged** (`cmd uimode night no` + pick Dark in
  app, then the reverse) — an agreeing pair proves nothing about which one the app reads.
- **The local instance's `get_categories`/`get_household`/`get_payment_methods` response
  time is highly variable run to run** (measured 10ms to ~700ms across otherwise-identical
  attempts against `docker exec wallos`) — don't trust a single timed screenshot attempt
  against these three to represent typical latency, and don't try to time a screenshot to
  land inside their loading window by `sleep`ing a fixed delay after the tap; cut
  connectivity first instead (skill Step 4b) so the window is deterministic.
- **Planting a DataStore key before its UI exists** (`wallos_storage.preferences_pb` is
  an unchecksummed protobuf `map<string, Value>` that merges on repeated writes):

  ```bash
  python3 -c "
  import base64
  def ld(b): return bytes([len(b)])+b
  v=b'\x2a'+ld(b'dark'); e=b'\x0a'+ld(b'theme_mode')+b'\x12'+ld(v)   # key, then Value.string
  print(base64.b64encode(b'\x0a'+ld(e)).decode())"
  adb shell "run-as com.grappim.wallosmobile.debug sh -c 'echo <b64> | base64 -d >> \
    /data/data/com.grappim.wallosmobile.debug/files/datastore/wallos_storage.preferences_pb'"
  ```

  Force-stop first, or the running app overwrites the file on its own next write.
- **`api_key` cannot be planted this way** — `ApiKeyStorageImpl` encrypts it with
  `KeystoreSecretCipher` (AES/GCM, a key that never leaves the Android Keystore), so a raw planted
  value fails to decrypt and is silently treated as "no key stored" rather than crashing (the
  cipher's catch arms are deliberately lenient). A logged-in state needs a real pass through
  `LoginScreen` against `docs/local-info.txt`'s instance — there is no shortcut for this one key.
- **Launcher icon lives in the app drawer**: `adb shell input swipe 540 1800 540 600`
  pulls it up on this AVD's resolution; the swipe silently no-ops about as often as it
  works, so screenshot after every attempt and retry rather than trusting one call.
- **Picking a gallery image for the logo-upload flow** needs the file media-scanned
  first (`adb shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d
  file:///sdcard/Pictures/x.jpg` after `adb push`) and, on this AVD's picker, an explicit
  **Done** tap after selecting the thumbnail — tapping the thumbnail alone only checks
  it.
- **TalkBack's service component on this AVD/image is
  `com.google.android.marvin.talkback/com.google.android.marvin.talkback.TalkBackService`** —
  found via `adb shell dumpsys package com.google.android.marvin.talkback | grep -A20 "Service
  Resolver Table"`, since `settings get secure enabled_accessibility_services` returns `null` before
  it's ever been set and there's no simpler lookup. `adb shell settings put secure
  enabled_accessibility_services <that value>` plus `accessibility_enabled 1` turns it on; **`settings
  put secure enabled_accessibility_services ""` fails with `Bad arguments`** to turn it back off —
  `settings delete secure enabled_accessibility_services` is what actually clears it (confirmed
  27.5). **The first time TalkBack is enabled on a fresh AVD boot, a system permission dialog** ("Allow
  Android Accessibility Suite to send you notifications?") **pops up over whatever screen is on top**
  and eats the next tap the same way the stylus-tutorial popup does — screenshot after enabling,
  before trusting the next tap reached the app.
- **`Medium_Phone_API_36.1` cannot reproduce an IME-insets/`windowSoftInputMode` bug on
  its own.** The 2026-08-10 "Login screen doesn't scroll" report (`docs/issues/2026-08-10-login-screen-doesnt-scroll.md`)
  never reproduced on this AVD — forcing real content overflow (landscape rotation) with
  the keyboard open still scrolled correctly. The actual bug (a missing
  `android:windowSoftInputMode="adjustResize"` on `MainActivity`, breaking every
  `imePadding()` screen) only showed up on a real Android 10/API 29 device, where the
  keyboard opening left the whole content area blank. This AVD's API 36 insets dispatch
  papers over that class of bug — any change to `imePadding()`/`WindowInsets.ime` usage
  needs a real device or a lower-API AVD to actually verify, not just this one.
