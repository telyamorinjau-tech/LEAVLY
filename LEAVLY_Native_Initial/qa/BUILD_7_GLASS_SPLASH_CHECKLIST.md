# Android v0.4.0 Build 7 — glass launch, cumulative development candidate

## Source delta from Build 6
- Replaces `LaunchAnimation` with `GlassLaunch.kt` (native Compose canvas, translucent gradient ribbons, reflective edges and animated specular sweep).
- Soft emerald/violet lighting, Android 12+ decorative GPU blur and radial-gradient fallback on Android 8–11; translucent logo tile, animated logo/wordmark, and launch-progress accent. This is a layered glass aesthetic, not system Liquid Glass or true background-sampling refraction.
- Uses existing LEAVLY mark and native text; no network or extra assets needed. Existing OS starting window remains a static logo; the cinematic scene begins when Compose is ready.
- Keeps `launch_splash` locator, original completion callback, demo enrollment and biometric gates. No new interactive controls.
- Both phone and watch build codes increment to 7; version name remains 0.4.0. No Wear UI change.
- All Build 6 source features and release gates remain. See `BUILD_6_RELEASE_GATES.md` for the feature verification and real push/auth configuration gaps.

## Acceptance checks (pending device runtime)
1. Clean install and cold launch: OS splash -> glass launch -> onboarding. No white flash, stretched art, overlapping text, clipped ribbons or invisible wordmark.
2. Returning active session: glass launch -> dashboard or biometric lock (if enabled); signed out -> welcome. No routing or session regressions.
3. Verify mint/violet reflections, glass edges, frosted lighting and logo entrance on API 26–30 (gradient fallback) and API 31+ (decorative blur), small and large phones, landscape, light/dark modes.
4. Disable animator duration scale: confirm app still launches promptly, without hanging or flicker. No infinite animation or interaction required.
5. Cold start, force stop/relaunch, rotate and foreground: confirm no duplicate screen or data changes. Verify text legibility and launch duration on a low-spec device.
6. Verify full Build 6 feature matrix and prior transaction regressions; test phone and watch APKs. Firebase configuration, authenticated identity/backend, iOS and Figma parity are still open.

Build 7 remains a development candidate. No Asana QA handoff or release declaration until agreed scope and gates pass. Upload `LEAVLY_Native_Initial` AND `.github` at repository root on android/v0.4.0, then inspect phone/watch CI results.
