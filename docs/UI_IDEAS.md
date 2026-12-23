# Fukuro UI ideas (prioritized)

Research inputs: Mihon changelogs, TachiyomiJ2K feature set, Kotatsu-Redo release notes, Material 3 Expressive guidance.
Fukuro today is Views/XML + Material Components (no Compose) with an M3 Expressive overlay, dynamic color, AMOLED,
nav rail, configurable bottom nav, settings search, reader tap-grid and page animations. This list targets gaps.

Legend: **P1/P2/P3** priority · **S/M/L** effort · **[V]** safe Views/XML tweak · **[C]** needs Compose (or ComposeView interop).

## Library / Home
- **P1 · M · [V] · `Library`** "Continue reading" shelf above the grid: in-progress covers, chapter name, thin progress bar; tap resumes, long-press opens details. Resuming is the most frequent action and currently means hunting the grid. ConcatAdapter over existing history data.
- **P1 · S · [V] · `Library`** Cover card polish: unread badge, progress bar under cover, 12dp cover corners, title scrim. The grid is the home screen; Mihon and J2K get a lot from badges alone.
- **P2 · S · [V] · `Library`** Quick-filter chips under the tabs (Reading, Unread, Downloaded, Completed). Cuts scrolling in large libraries without opening the full filter.
- **P2 · S · [V] · `Library` / `Updates`** Pull-to-refresh summary snackbar ("12/40 sources, 3 new chapters") with a View action. Silent refresh leaves users unsure anything happened.
- **P2 · S · [V] · `Library`** Rich empty state: illustration, "Add a source" and "Restore backup" buttons, hint about long-press. First run currently dead-ends.

## Details
- **P1 · M · [V] · `Details`** Edge-to-edge hero: CollapsingToolbarLayout with cover as blurred backdrop (RenderEffect on API 31+, dim fallback), gradient scrim, title/author over it, parallax on scroll. Kotatsu-Redo ships a customizable cover background and J2K themes details by cover color.
- **P1 · S · [V] · `Details`** Compact sticky action row (Read split button, bookmark, download, overflow) that stays visible while scrolling; the chapters sheet peek keeps only the Read button plus a progress ring. Today actions live in the sheet toolbar and vanish with it.
- **P2 · M · [V] · `Details`** Chapter list upgrade: group by volume + scanlator, filter chips (read, downloaded, bookmarked), sort sheet, "x of y read" on the Read button. This is where readers spend the most time after the reader.
- **P2 · S · [V] · `Details`** Animated inline "more" for the description, long-press to copy, and linkified URLs. Removes an extra tap and a separate button.
- **P3 · M · [V] · `Details`** Cover-color accent: extract the dominant cover color and tint toolbar, chips and Read button, neutral fallback for gray covers.

## Reader
- **P1 · M · [V] · `Reader`** HUD redesign: floating bottom pill with page slider + chapter title, slim top bar (back, title, menu), auto-hide with edge-tap reveal. Controls are dense now; a pill reads better one-handed and leaves art visible.
- **P1 · S · [V] · `Reader`** End-of-chapter card: Next chapter button, tracker update state, back-to-details link. Replaces the toast and keeps reading momentum.
- **P2 · S · [V] · `Reader`** Theme presets (Paper, Sepia, Gray, Black) with live swatch preview plus custom background image. Eye comfort for long reads; roadmap already wants textures.
- **P2 · M · [V] · `Reader`** Gesture editor: static tap-grid diagram that highlights each zone while editing, per-zone action labels, reset. Config exists but discoverability is low; a live drag preview would be **[C]**.
- **P2 · M · [C] · `Reader`** Optional page-curl / physics-based transition as a fourth animation mode. Signature feel, best done in Compose inside the pager.
- **P3 · S · [V] · `Reader`** Transient progress pill on page change ("12 / 180 · 34%") that honors the info-bar transparency setting.

## Search
- **P1 · S · [V] · `Search`** Landing state: recent queries as chips, favourites matches, and "Search all sources" as the primary action. SearchView currently opens nearly empty.
- **P2 · M · [V] · `Search`** Results polish: source favicon + name per row, skeleton placeholders, sticky filter bar with active count, empty state offering "Search disabled sources".
- **P2 · S · [V] · `Search`** Filter sheet redesign: collapsible sections, genre chips, sticky Apply/Reset, hide filters the source does not return.
- **P3 · S · [C] · `Search`** Morph the search bar into the search screen and animate suggestion groups in with shared transitions.

## Settings
- **P1 · S · [V] · `Settings`** Regroup the root into 4-5 card groups (Reading, Appearance, Sources & downloads, Privacy, About), remove duplicates. Kotatsu-Redo did this in 9.8.6 and it reads much better.
- **P1 · S · [V] · `Settings`** Settings search landing: highlight the query, scroll to the preference and flash it, proper no-results state. Search exists; make it land accurately.
- **P2 · M · [V] · `Settings`** Preference rows as cards: MaterialSwitch, per-row icon, value summary as a chip, rounded grouped background. Most utilitarian screen in the app.
- **P2 · S · [V] · `Settings`** Long-press to reset a preference and a "changed" dot. Users experiment with reader settings and cannot find their way back.
- **P3 · M · [C] · `Settings`** Compose dialogs for gesture editor and theme picker with live previews (hybrid interop).

## Navigation
- **P1 · S · [V] · `Main`** Predictive back: enable onBackInvokedCallback and wire the existing dispatcher so details/reader/sheets shrink instead of jumping. Mostly plumbing on Android 14+.
- **P1 · S · [V] · `Main`** Tab transitions: MaterialSharedAxis for primary tabs, MaterialFadeThrough on rail (both classes already available in MainNavigationDelegate).
- **P2 · S · [V] · `Main`** Search as a first-class destination: center action in the bottom bar opens the SearchView from every tab.
- **P2 · S · [V] · `Main`** Reselect behaviour: first reselect scrolls to top, second opens category picker, with haptic feedback.
- **P3 · S · [C] · `Main`** Expressive morph from bottom bar to search (container transform with springy motion).

## Theming
- **P1 · M · [V] · `All`** Finish the Expressive theme: shape scale tokens, Expressive type roles, button groups, loading indicators, applied consistently to cards, sheets and dialogs. The overlay exists but many screens still use default M3 shapes.
- **P2 · S · [V] · `All`** Theme presets (Sakura, Midnight, Sepia), contrast slider, and a pure-black preview swatch. Dynamic color and AMOLED exist; presets make the choice legible.
- **P2 · M · [V] · `All`** Cover-derived accents for details, widgets and the now-reading notification, with saturation guard.
- **P3 · S · [V] · `All`** Themed notification icon and monochrome vs colored app icon option.

## Animations
- **P1 · S · [V] · `All`** Motion polish pass: SharedAxis between fragments, fade-through for tabs, 200-300ms standard easing, item animators on library and search lists.
- **P2 · M · [V] · `All`** MaterialContainerTransform from library cover to details (Views transition, no Compose needed).
- **P2 · S · [V] · `All`** Respect "remove animations" and battery saver: disable cover blur and parallax when either is on.

## Tablet layout
- **P1 · S · [V] · `Main`** Build on the existing rail: expanded labels, max content width (~1200dp), adaptive grid columns from WindowSizeClass.
- **P2 · L · [V] · `Details`** Two-pane layout: library or favourites on the left, details + chapters on the right (SlidingPaneLayout or dual-pane layouts). Tablets currently get a stretched phone screen.
- **P2 · M · [V] · `Reader`** Dual-page mode on wide screens (two pages in landscape, cover alone when appropriate). J2K has this; it is the main tablet reading win.
- **P3 · S · [C] · `Library`** Responsive ComposeView shelf shared by phone and tablet.

## Accessibility
- **P1 · S · [V] · `All`** Audit content descriptions and tooltips on every icon button (details actions, reader HUD, chapter overflow); reuse setContentDescriptionAndTooltip.
- **P1 · S · [V] · `All`** Font scale: test at 200%, remove fixed heights on text rows, let the reader HUD and bottom nav wrap.
- **P2 · S · [V] · `Details` / `Reader`** TalkBack: logical traversal order on details, announce "12 of 180" on page change, label download state on chapter rows.
- **P2 · S · [V] · `Reader` / `Main`** Touch targets: enforce 48dp in reader zones and nav items; check contrast of badges and progress text over covers.
- **P3 · S · [V] · `All`** Haptics per action (page turn, tab, long-press) and a reduced-motion toggle.

## Suggested order (first 6 weeks)
1. Sticky details action row + chapter list upgrade.
2. Reader HUD + end-of-chapter card.
3. Library "continue reading" shelf + cover badges.
4. Predictive back + tab motion polish.
5. Settings regroup + settings-search landing.
6. Compose toolchain spike (theme + one ComposeView card) to unblock P3 items.

## References
- Mihon changelogs: https://mihon.app/changelogs/
- TachiyomiJ2K: https://github.com/Jays2Kings/tachiyomiJ2K
- Kotatsu-Redo releases: https://github.com/Kotatsu-Redo/Kotatsu-Redo/releases
- Material 3 Expressive: https://m3.material.io
