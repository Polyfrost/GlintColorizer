# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed

- Updated to OneConfig 1.12.1
- Needs Fabric Loader 0.19.5 or newer
- The description of the "1.7 Glint Color" button now says which colors it changes
- Reduced the memory churn of Shiny Pots when many potions are on screen
- Options that do nothing with your other settings are grayed out, such as the stroke colors while Modify Strokes Individually is off

### Fixed

- Dedicated servers now ignore the mod instead of failing to start because OneConfig is missing
- Fixed the "1.7 Glint Color" button leaving chroma on, which kept changing the color

## [3.0.5] - 2026-12-02

### Changed

- Needs PolyCompose 3.1.2 or newer if PolyCompose is installed

### Removed

- Removed the PolyCompose item icon mixin. PolyCompose 3.1.2 draws icons through vanilla, so glint colors apply without it

## [3.0.4] - 2026-11-24

### Fixed

- Applied glint color to items rendered by PolyCompose GUIs

## [3.0.3] - 2026-11-17

### Changed

- Updated to OneConfig 1.8.0

## [3.0.2] - 2026-10-30

### Changed

- Updated to OneConfig 1.5.0

### Fixed

- Flat dropped items now use the dropped-item glint settings
- The shiny potion effect is now drawn with only Shiny Potions enabled

## [3.0.1] - 2026-10-11

### Added

- Added "Opaque Shiny Effect"

### Fixed

- Fixed the game glitching or crashing when another mod cancels the glint while "Render Over Full Slot" is on
- Glint colors now apply to OverflowAnimations' 1.7 and 1.15 glint styles
- GUI Item glint settings now apply to Argentum's batched GUI item glint
- Shiny Pots now works with any OverflowAnimations potion glint version and with Argentum's GUI item atlas
- Fixed option titles (#11)

## [3.0.0] - 2026-10-02

### Changed

- Ported to 1.8.9 Ornithe
- Ported to OneConfig v1

### Fixed

- Fixed a possible crash when rendering an item stack without an item

## [2.0.1] - 2024-07-24

### Added

- Added an option to disable armor glint

### Fixed

- Fixed settings re-opening after reset

## [2.0.0] - 2024-06-24

### Added

- Separate glint colors for held, GUI, dropped and framed items, and for armor
- Glint can now be split into two colors, one per stroke
- Glint speed, rotation and scale options
- Shiny Pots option to render the overlay over the full slot instead of just the normal item space
- Shiny Pots option to render only the overlay and not the potion's enchantment glint

### Changed

- Rewrote the whole mod

## [1.0.2] - 2023-11-25

### Fixed

- Fixed the W-OVERFLOW folder being created unnecessarily

## [1.0.1] - 2023-11-24

### Added

- Added OneConfig
- Ported to 1.12.2
- Added a mod icon

### Changed

- Potion glint can now apply everywhere
- The potion glint type option is now only active when Shiny Pots is enabled

### Removed

- Removed OneCore and Essential

### Fixed

- Fixed Shiny Pots not working

## [1.0.0] - 2022-05-15

### Added

- Initial release
