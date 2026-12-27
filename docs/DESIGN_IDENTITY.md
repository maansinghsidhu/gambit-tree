# GambitTree — Design Identity & Craft Specification

## 1. Archetype: Tournament Walnut & Slate
GambitTree combines the warmth of classic tournament Staunton wood boards and archival chess notebooks with the precision of modern analytical slate tooling. Every screen anchors on a tactile, high-contrast chessboard and a navigable PGN variation ledger without visual clutter, ads, or forced sign-in walls.

## 2. Color System (Verified >= 4.5:1 WCAG AA Contrast)
- **Light Mode (Tournament Parchment)**
  - `background` / `surface`: `#F4F1EA` (Warm Tournament Parchment)
  - `surfaceContainerLow`: `#ECE7DC`
  - `surfaceContainer`: `#E4DDD0`
  - `surfaceContainerHigh`: `#DAD2C3`
  - `onSurface`: `#17191C` (>14:1 contrast)
  - `onSurfaceVariant`: `#4A4F57` (>7.2:1 contrast)
  - `primary`: `#6E4B2F` (`onPrimary = #FFFFFF`, >7.1:1 contrast)
  - `primaryContainer`: `#EAD9C6` (`onPrimaryContainer = #2D1B0D`)
  - `secondary`: `#2F6347` (`onSecondary = #FFFFFF`, >6.8:1 contrast)
  - `secondaryContainer`: `#CBE5D6` (`onSecondaryContainer = #103220`)
  - `tertiary`: `#3A5373` (`onTertiary = #FFFFFF`, >7.4:1 contrast)
  - Brand signature board/accent tones: Dark square walnut `#B58863`, light square parchment `#F0E6D2`, active felt emerald `#3D7A5A`.
- **Dark Mode (Obsidian Slate)**
  - `background` / `surface`: `#141619` (Obsidian Slate)
  - `surfaceContainerLow`: `#1B1E23`
  - `surfaceContainer`: `#22262C`
  - `surfaceContainerHigh`: `#2A2F37`
  - `onSurface`: `#EFECE6` (>14:1 contrast)
  - `onSurfaceVariant`: `#B8B4AC` (>8.2:1 contrast)
  - `primary`: `#D4A982` (`onPrimary = #281709`, >7.6:1 contrast)
  - `primaryContainer`: `#573A22` (`onPrimaryContainer = #F7E2CE`)
  - `secondary`: `#67B08A` (`onSecondary = #0C2618`, >7.2:1 contrast)
  - `secondaryContainer`: `#244F39` (`onSecondaryContainer = #D2F0DF`)
  - `tertiary`: `#8BB0DE` (`onTertiary = #10243D`)
- **Material You Dynamic Color**: Supported as an optional toggle in Settings (defaulting `false` so Tournament Walnut & Slate remains the unmistakable launch identity).

## 3. Typography Pairing
- **Display & Editorial Headers**: `Newsreader` (`res/font/newsreader_regular.ttf`) for repertoire titles, opening names, and study booklet headings.
- **Notation, FEN & Tabular Metrics**: `JetBrains Mono` (`res/font/jetbrains_mono_regular.ttf`, `semibold`, `bold`) with `fontFeatureSettings = "tnum"` on all move numbers, SM-2 intervals, ease factors, accuracy percentages, and pricing figures.
- **Font Scaling Resilience**: Tested up to `150%` `fontScale` with `maxLines` + `TextOverflow.Ellipsis`, `verticalScroll` containers, and flexible `FlowRow` / responsive pane sizing.

## 4. Navigation Paradigm & Signature Compose Canvas
- **Navigation**: **Split-Pane Board & Collapsible Variation Tree** — a single unified workspace switching seamlessly between `Tree`, `Drill`, and `Matrix` modes (top segmented bar) with adaptive vertical split on phones (`<600dp`) and horizontal side-by-side split on tablets/landscape (`>=600dp`).
- **Signature Compose `Canvas`**:
  1. `ChessBoardCanvas`: Drag-and-tap 8x8 vector board with crisp geometric vector chess pieces, last-move highlight, legal destination dots, color-coded variation arrows (mainline walnut `#B58863`, sideline emerald `#3D7A5A`, warning crimson `#B3261E`, user tactical arrow slate `#3A5373`), and haptic feedback (`HapticFeedbackType.TextHandleMove` / `LongPress`) on legal move commit.
  2. `VariationTreeCanvas`: Pinch-zoomable & pannable collapsible PGN move-tree graph showing branch depth, NAG badges, transposition links, and SM-2 mastery status.

## 5. Native Android Superpowers
1. **Android Share Target (`ACTION_SEND` & `ACTION_VIEW`)**: Directly receives `.pgn` files and raw PGN text from external chess apps, browsers, or file managers into an in-app Import Repertoire Branch modal.
2. **Jetpack Glance Home Screen Widget**: Displays due SM-2 line count, active repertoire title, current streak, and 1-tap launch into Drill Mode.
3. **App Shortcuts (`shortcuts.xml`)**: Quick-launch entries for *Daily Line Drill* and *Import PGN Branch*.
