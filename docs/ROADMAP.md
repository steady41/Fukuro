# Fukuro backlog

Living list for the beta. Priorities: P0 = must for beta, P1 = beta polish, P2 = after beta.
Status: todo / in progress / done / dropped.

## P0 - beta blockers

- [ ] Finish rebrand batch (endpoints, icon, CI artifacts, release workflow) - in progress
- [ ] Verify CI green after each batch; never tag a red build
- [ ] Push parsers fixes to steady41/Fukuro-parsers, wait for JitPack, bump `parsers` sha in libs.versions.toml
- [ ] Configure signing secrets (KEYSTORE_BASE64, STORE_PASSWORD, KEY_ALIAS, KEY_PASSWORD)
- [ ] Smoke test on a real device: install debug APK from Actions artifact
- [ ] Fix crashes found in smoke test
- [ ] First beta tag `v0.1.0-beta1` producing a signed APK in Releases

## P1 - UI buff (research + implement)

Ideas to validate against other manga readers (Mihon, Tachiyomi forks, Shikimori app, MangaZone, Paperback):

- [ ] Enable Compose toolchain incrementally (BOM + theme) without rewriting existing screens
- [ ] Material You dynamic color + proper AMOLED/pure black theme
- [ ] Bottom navigation customization (order, visibility) + navigation rail on tablets
- [ ] Library: grid/list toggle, cover corner styles, density slider, blur/glass cards
- [ ] Details screen: edge-to-edge hero cover, parallax scroll, cleaner action row
- [ ] Reader: double-tap zoom, smoother page transitions, gesture customization screen with live preview
- [ ] Search: instant results, filter bottom sheet redesign, recent queries
- [ ] Settings redesign: searchable settings, grouped cards
- [ ] Home: "continue reading" shelf, updates preview
- [ ] Shared element transitions + predictive back
- [ ] Onboarding: source picker + theme choice on first launch
- [ ] Downloads: queue with progress, storage usage screen

## P1 - features

- [ ] Source mirror/failover and per-source health indicator
- [ ] Auto-migration of favorites to working source when a source dies
- [ ] Reading statistics dashboard (extends existing stats package)
- [ ] Custom reader themes / background textures for reading
- [ ] Widgets: recent + shelf (exists) - polish sizes and theming

## P2 - architecture

- [ ] Full namespace rename org.koitharu.kotatsu -> io.github.steady41.fukuro (manifest authorities, account type, widget providers, tests)
- [ ] Own DB migration policy + backup format versioning
- [ ] Self-hosted sync server or drop sync feature
- [ ] Dependency modernization (Kotlin/AGP/Compose when stable)
- [ ] Localization workflow for translations

## Process

1. Batch of parallel agents on disjoint files (no commits by agents).
2. Orchestrator reviews diff, runs CI via push.
3. Green -> merge to beta branch / tag; red -> fix batch.
4. Repeat with next backlog items.
