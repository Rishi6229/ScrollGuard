# ScrollGuard — anti-doomscroll friction app

Source brief: `/Users/rishijha/Desktop/anti-doomscroll-app-brief.md` (kept as the canonical doc — update both if scope changes).

## Working agreement (read first, every session)

This project is a **learning exercise**, not a "build it for me" job.

- Explain the relevant concept *before* writing code for it. Assume general programming knowledge but not Android internals, Flutter, or Go specifics unless demonstrated otherwise in-session.
- Prefer a skeleton/scaffold with `// TODO` markers + description over a finished file. Let the user attempt core logic first.
- When the user writes code, review and explain issues/improvements — don't silently rewrite it.
- Break each phase into small steps with a checkpoint after each (state what "working" looks like; test before moving on).
- Push back (gently) if asked to "just do it" for anything central to the learning goal: the `AccessibilityService` logic, escalating friction logic, breathing-exercise state machine. Offer to guide instead.
- Boilerplate/glue code (Gradle config, project scaffolding, standard Flutter widget boilerplate) can be written directly without ceremony.
- Flag platform quirks/gotchas/"why this not that" as they come up.
- **Work one phase at a time.** Don't pre-build later phases.

## Mission

Passive screen-time tracking doesn't change behavior. Friction does. Instead of reporting doomscrolling, make continuing to doomscroll actively unpleasant via real-time, escalating, non-skippable friction.

## MVP core loop

1. User picks guarded apps (Instagram, YouTube, TikTok, X) + daily time budget (combined or per-app).
2. Android `AccessibilityService` detects guarded app foregrounding, tracks cumulative time used today.
3. Budget hit → full-screen non-dismissible overlay: 60s guided breathing exercise, visual pacer, no skip/back.
4. After completion, 5-min grace window before re-trigger. Each subsequent trigger that day adds 10s to the exercise (60→70→80...). Resets at midnight.
5. Every trigger logged. Weekly digest ("hit the wall 14 times, 47 min forced breathing") sent to a user-picked accountability contact, outside the app, no in-app shaming.

## Tech stack & why

- **Android core:** native Kotlin — `AccessibilityService` + `WindowManager` overlay. Unavoidable native code regardless of frontend framework.
- **Frontend:** Flutter/Dart. Chosen over RN: breathing pacer needs frame-precise custom animation (`CustomPainter`), which Flutter handles better than RN's bridge-based rendering.
- **Backend:** Go. Chosen over Spring Boot deliberately — no annotation "magic"; explicit HTTP handling/auth/scheduling for understanding's sake.

## Platform constraints & known risks

- **iOS:** no custom overlays/interstitials allowed. Only `FamilyControls`/`DeviceActivity`/`ManagedSettings` (Screen Time API) — shields an app but only customizes title/message, no custom UI inside the shield. Scaled-down experience, Phase 5, likely redirect-into-app pattern.
- **OEM battery optimization:** Xiaomi/Samsung/OnePlus aggressively kill background services — can silently break `AccessibilityService`. Needs explicit handling/testing in Phase 4.
- **Play Store policy:** `AccessibilityService` apps get scrutinized. Needs clear in-app disclosure of permission use from day one; formalize review-facing version in Phase 4.
- **Two separate permissions**, each requiring manual user action via separate system settings screens: `BIND_ACCESSIBILITY_SERVICE` (OS treats service as legitimate) and `SYSTEM_ALERT_WINDOW` (draw-over-other-apps, needed for overlay).

## Phase roadmap

| Phase | Focus | Key deliverable |
|---|---|---|
| 0 | Concept foundations | Android lifecycle, `AccessibilityService`, overlays, Flutter basics, Go basics |
| 1 | Native PoC (pure Kotlin) | Bare app detects guarded app opening, throws basic overlay |
| 2 | MVP local app (Flutter + native plugin) | Full offline app: app picker, budgets, breathing UI, escalation, local storage |
| 3 | Backend + accountability board (Go) | Accounts, trigger-log upload, weekly digest email |
| 4 | Testing & Play Store prep | Real-device testing across OEMs, disclosure flow, privacy policy |
| 5 | iOS scaled-down port | Swift, Screen Time API |
| 6 | Paywall & launch | Subscription, store listing |

## Current status

**Phase:** 0 wrapping up / 1 starting — environment setup, then `ScrollGuardAccessibilityService.kt`.

**Established so far:**
- `AccessibilityService` purpose (built for screen readers, repurposed to detect foreground app changes), `TYPE_WINDOW_STATE_CHANGED` + `event.getPackageName()`, class shape (`onServiceConnected()`, `onAccessibilityEvent()`, `onInterrupt()`), two-permission model.
- Drafted `AndroidManifest.xml` service declaration and `res/xml/accessibility_service_config.xml` (see brief section 7 for exact contents).
- Key point: the XML config controls *event types* received, not package filtering — the guarded-app watch-list is user-configurable at runtime, so filtering happens in code inside `onAccessibilityEvent()`.

**Environment (2026-07-13):** Android Studio + SDK + ADB installed and verified (emulator boots, `adb devices` sees it). Go deferred to Phase 3 (not needed yet).

**Android project:** created via Android Studio wizard, project root at `/Users/rishijha/Desktop/ScrollGuard/ScrollGuard/` (note the nested folder — `app/` inside it is the Gradle module). Empty Views Activity template, Kotlin, no Compose. `applicationId`/`namespace` = `com.example.scrollguard`, minSdk 27, targetSdk 36.

**Next step:** write `ScrollGuardAccessibilityService.kt` together — user writes the class shape/override/watch-list check, Claude reviews.
