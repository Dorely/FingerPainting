# Baby Proof Painting Vision Document

## Product Vision

Baby Proof Painting is an Android doodling app built specifically for babies and toddlers to draw freely without distractions, pop-ups, or menus to get lost in. A parent should be able to open the app, hand over a phone or tablet, and let a very young child paint without constantly rescuing them from accidental taps or exits.

The core philosophy is:

> The canvas stays in front of the child, always ready to draw. Nothing an exploring baby taps or swipes should derail play or trap them outside the canvas.

---

# Core Product Principles

## 1. Uninterrupted Canvas First

The app launches directly onto the drawing canvas with immediate color controls and nothing else. There are no home screens, menus, tool drawers, save/share prompts, or dialogs competing for attention.

## 2. No Derailing Interactions

There should be no easy way for a child to accidentally tap something that removes, covers, or breaks the drawing canvas. To this end, the app does not include options or configuration screens. Every visible control participates directly in painting.

## 3. Sticky and Hard to Leave Accidentally

Babies and toddlers swipe mindlessly across screen edges. The app should use every reasonable Android platform mechanism — sticky fullscreen immersive mode, system bar suppression, back-gesture interception, edge gesture exclusion, and orientation resilience — so accidental swipes have a hard time bouncing the child out to the home screen or system UI.

## 4. Non-Blocking Parent Access (If Ever Added)

By default, parent-level configuration belongs out of the app. If any parent-only control is ever introduced in the future, it must satisfy two strict rules:

- It must be genuinely difficult for a baby or toddler to activate by accident.
- Attempting to trigger it must **never** interrupt or cover the canvas if a child stumbles onto it. For example, a visible button that pops up a "solve this math problem" parental gate over the screen violates this vision, because the gate itself derails play.

## 5. Safe, Offline, and Private

The app is completely offline, free of advertisements, free of third-party trackers, and collects zero personal data. It requires no network access and no sensitive Android permissions.

---

# Current Scope

- Fullscreen single-screen finger painting built in native Kotlin for Android.
- Responsive multi-touch drawing with smooth, density-appropriate strokes and tap-to-dot support.
- Bright, fixed color palette on the side plus a canvas clear control.
- Sticky immersive display, back-button/back-gesture suppression, edge-gesture exclusion, and state preservation across rotation.
- Zero unnecessary Android permissions and zero third-party native binaries.
- Automated Google Play build, store listing, and track publishing via Gradle Play Publisher to minimize manual Play Console work.

---

# Non-Goals

- No options, settings, or configuration screens.
- No advertisements, in-app purchases, external links, or commercial prompts.
- No save, export, gallery, or share menus that pull focus away from the canvas.
- No accounts, cloud sync, analytics, or network requests.
- No modal parental-gate pop-ups that cover the drawing surface.

---

# Product North Star

> Baby Proof Painting should be the simplest, most trustworthy doodling app a parent can hand to a baby or toddler — keeping them happily drawing instead of accidentally exiting, opening menus, or getting stuck.
