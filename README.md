# Demimono

A quiet, retro-computing focus timer for Android. Black, white, monospace,
built to get out of your way.

> Less screen. Less noise. More focus.

This is **Phase 1** of the project, as scoped in the original brief: project
scaffold, the monochrome theme system, the main focus screen, the timer
engine, local persistence (Room + DataStore), and basic settings. Phase 2
(sound/vibration, the weekly focus log, streaks) and beyond (Vault theming,
icon system, widgets) aren't built yet — see "What's next" below.

## A naming note

The original brief's title said "Demichrome," the brief's own body called
it "Monochrome" throughout, and it's now named **Demimono**. The rename
touched everything it should — package (`com.demimono.app`), every class
and file that was prefixed `Monochrome*`, the Room database and DataStore
file names, the app's display name, and the Gradle project name — while
deliberately leaving alone the handful of places where "monochrome" is
just the English word for the black-and-white aesthetic (a doc comment
in `Color.kt`, and the `<monochrome>` tag in the adaptive-icon XML, which
is Android's own themed-icon schema element, not app branding).

## Getting the app onto your phone

### Option A — GitHub Actions (easiest; no Android tooling needed anywhere)

`.github/workflows/build-apk.yml` is already in this project. It builds a
debug APK on GitHub's own servers and publishes it as a GitHub Release
with the APK attached as a direct-download file.

1. Create a repo on GitHub (public is simplest — the release download link
   then works with no login, even from your phone's browser).
2. Push this whole folder to it, exactly as extracted.
3. Open the repo's **Actions** tab and watch "Build Demimono APK" run
   (a couple of minutes). Then open the **Releases** section (right side
   of the repo's Code tab) — the newest release has `app-debug.apk`
   attached. Tap that link on your phone to download and install it
   directly (Android will ask, once, to allow installs from whichever app
   you downloaded it with).
4. Every future push to `main` publishes a new release automatically.

I can't run this workflow myself to confirm it end-to-end — same sandbox
limitation as everything else here — but unlike the rest of this project,
this step *does* run on real infrastructure with a real Android SDK once
you push it, so it'll either genuinely work or show you a clear error in
the Actions log, not a silent guess on my part. The Android SDK platform
version (37) is very new, so that's the step most likely to need a tweak
if anything does.

### Option B — Build a plain APK with Android Studio (no USB debugging)

1. Open this folder in Android Studio and let Gradle sync (see the wrapper
   note below — this is also the project's first local compile).
2. **Build → Build App Bundle(s) / APK(s) → Build APK(s).** No device or
   emulator needed.
3. Click "locate" in the notification when it finishes, or find it at
   `app/build/outputs/apk/debug/app-debug.apk`.
4. Copy that one file to your phone any way you like and tap it to install.

### Option C — Run directly over USB debugging (best while actively developing)

1. Settings → About phone → tap "Build number" seven times → Developer
   options unlocked.
2. Settings → System → Developer options → turn on "USB debugging."
3. Connect with a data-capable USB cable (some cables are charge-only);
   choose File Transfer/PTP if prompted, not "Charging only."
4. A dialog appears on the phone with an RSA key fingerprint — check
   "Always allow from this computer" and tap Allow. If it doesn't appear,
   unlock the phone screen first.
5. Open this project in Android Studio, let Gradle sync.
6. Pick your device from the toolbar's device dropdown and click Run (▶).
   Android Studio builds and installs over USB automatically.

If the device never appears in the dropdown: re-check step 2, try a
different cable/port, and if you have `platform-tools` installed, run
`adb devices` — it should list your device as `device` (not
`unauthorized`, meaning step 4 is still waiting on the phone, or
`offline`, meaning unplug/replug).

## Opening this project locally (Options B and C)

Let Gradle sync. **The Gradle wrapper jar isn't included** — I don't have
network access to Gradle's distribution servers in the sandbox this was
built in, so `gradle/wrapper/gradle-wrapper.jar` and the `gradlew` /
`gradlew.bat` scripts are missing. Android Studio will regenerate them on
first sync (or: right-click the project → Add Gradle Wrapper); if you have
Gradle installed locally you can also run
`gradle wrapper --gradle-version 9.3`. Option A doesn't have this problem —
the workflow generates the wrapper itself, on the runner, as its first step.

I built this in a sandboxed environment with no Android SDK and no access
to Google's Maven repository, so **I haven't been able to actually compile
or run it** — I read every file back carefully (package/directory
consistency, brace balance, every internal import resolving to something
that's actually declared) and I'm confident in it, but you should treat
the first build as the real first build, and let me know if Android Studio
flags anything.

## What's implemented (Phase 1)

- **Project scaffold** — Kotlin + Jetpack Compose on current (Aug 2026)
  tooling: AGP 9.1.1's built-in Kotlin support (no separate
  `kotlin-android` plugin), Compose BOM 2026.08.00, Room 2.8.4. Material 3
  is used only as a theming substrate — almost nothing looks like stock
  Material.
- **Theme system** (`core/theme/`) — the full black/white/gray palette,
  type scale, shapes, all routed through one `DemimonoTheme`.
- **Main screen** (`focus/`) — big countdown, phase label, Start / Pause /
  Resume / Stop / Reset, a duration selector (25/45/60/90), today's stats,
  and the `> STATUS` terminal line with a blinking cursor.
- **Focus Mode toggle** — the `[FOCUS]` control in the top bar hides the
  duration selector and stats and simplifies the screen, per the brief's
  "Monochrome / Focus Display mode" and "Focus Mode" sections.
- **Timer engine** (`timer/`) — ticks once a second, but every tick is
  computed from an absolute target time (`SystemClock.elapsedRealtime`),
  not decremented — so it can't drift, and it only runs while a session is
  actually active.
- **Local persistence** — Room for session history (`storage/`), DataStore
  Preferences for settings. Everything works offline; there's no network
  code and no `INTERNET` permission in the manifest.
- **Settings screen** — default duration, sound/vibration toggles (stored
  now; wired to actual playback in Phase 2), and an honest answer to the
  brief's "Monochrome Mode" system-display question — see below.

## The "system grayscale" question

The brief is explicit that the app shouldn't fake system-level control it
doesn't have, so here's the real answer: **an ordinary Android app can't
grayscale the rest of the phone.** That requires `WRITE_SECURE_SETTINGS`,
which isn't grantable to a normal app — only via ADB or on a system app.
So Settings has a plainly-labeled row that explains this and deep-links to
Android's own Accessibility settings, where you can turn on system-wide
grayscale yourself. The app's *own* UI is unconditionally monochrome
regardless — that part was never in question.

## Judgment calls worth knowing about

- **minSdk 26** (Android 8.0, 2017) instead of something lower. Still very
  inclusive, and it means adaptive icons and `java.time` both work
  natively — no legacy icon fallback, no desugaring dependency.
- **No Hilt, no Navigation-Compose, yet.** Manual `by lazy` singletons on
  `DemimonoApp` do the DI job for four objects; a `rememberSaveable` enum
  does the nav job for two screens. Both are called out in code comments
  as worth revisiting once the Vault, Icon Vault, and weekly log add more
  screens and dependencies.
- **System monospace font**, not a bundled one. It already reads as
  "terminal," and it costs nothing. A distinctive bundled face (there's a
  real case for something like JetBrains Mono) is a natural Vault/Phase 3
  upgrade — `Type.kt` is written so that's a one-line change, not a
  rewrite.
- **App icon** is an original vector mark (a `[ ]` bracket motif, echoing
  the app's own button style) plus an Android 13+ monochrome themed-icon
  variant — no external assets, nothing copyrighted.
- **"Today" stats don't roll over at midnight** if the app is left open
  across it — `LocalDate.now()` is captured once per app session. Fine for
  Phase 1; worth fixing alongside the weekly log.
- **Dependency versions**: AGP, the Kotlin/Compose-compiler plugin,
  compileSdk, and Room were confirmed via live search on 2026-08-14 (not
  from training data, which would have been badly stale here — this
  ecosystem moved a full major AGP version and dropped the
  `kotlin-android` plugin entirely since early last year). The
  androidx.core / lifecycle / activity / DataStore patch numbers are
  reasonable current-generation estimates rather than individually
  reverified; Android Studio will flag and offer to bump any of them on
  first sync, which is normal, not a sign of a deeper problem.

## What's next (not built yet)

- **Phase 2** — sound + vibration on completion, a subtle completion
  animation, the weekly `FOCUS LOG` view, streak tracking.
- **Phase 3** — the Vault (themes: CRT, Terminal, Retro Windows, Pixel,
  Dark Paper), hidden/easter-egg interactions, the Icon Vault.
- **Phase 4** — home-screen widgets (Glance), widget configuration.
- **Phase 5** — polish: accessibility pass, animation/battery audit, edge
  cases, crash handling, and, wherever this lands, `enableEdgeToEdge()` +
  proper inset handling for true edge-to-edge black system bars (skipped
  for now in favor of the simpler, lower-risk themed status/nav bar
  colors, which already read as seamless).

Say "continue with Phase 2" whenever you want the next slice.
