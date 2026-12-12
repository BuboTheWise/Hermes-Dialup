# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/).

## [Unreleased]

### Changed (spec v3.1, 2026-12-12)
- Core goal restated: get as close to Hermes Desktop as possible on Android. File browser, terminal, Git review and other workspace features are back in scope, phased.
- Android only; openness (MIT, no Google services, F-Droid compatible install) stated as the second core principle.
- Removed all push features, including polling and UnifiedPush notifications.
- Transport: Desktop/Webapp backend is primary again; the OpenAI-compatible API server is a portable chat fallback. Coupling tradeoff stated.
- Reframed the relationship to the official Hermes Mobile app and Webapp; resume and drop triggers updated.

### Changed (spec v3.0, 2026-12-12)
- Status set to paused at B6, with resume and drop triggers.
- Added relationship to the official Hermes Mobile app and Webapp.
- Transport moved from the internal Desktop WebSocket protocol to the documented API server (OpenAI-compatible routes, sessions API, Runs API); community WebSocket adapter listed as an option.
- v1 narrowed to chat, sessions, approvals and push-to-talk; file browser and terminal moved to later / maybe.
- Notifications via polling or optional UnifiedPush; no FCM.
- Added Hermes-only dependencies and replacements, and a rework list for the B1-B6 code.

### Planned
- M0: Repo scaffolding, Gradle build, protocol extraction scripts
- M1: Remote gateway connection, chat streaming, session management
- M2: Settings screens, file browser, theme support
- M3: F-Droid metadata, check-compat CI gate, first public debug APK
