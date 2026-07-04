# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [1.1.0] - 2026-07-04

### Added
* Expanded support down to Android 10 (API 29).
* Added native adaptive, round, and monochrome launcher icon layers.

### Changed
* Added version-aware system bar layout handling for legacy Android and Android 15+.
* Updated app version references to Flow v1.1.0.

### Fixed
* Fixed status bar and navigation bar overlap issues across Android versions.
* Fixed safe-area spacing issues on Android 15/16.
* Fixed keyboard alignment issues in expense, filter, and setup flows.

## [1.0.0] - 2026-06-30

### Added

* Initial public release of Flow for Android.
* Local-first expense tracking with categories, payment methods, dates, descriptions, and online/offline transaction context.
* Budget planning with category-based spending limits and monthly progress tracking.
* Finance notes and graph views for reviewing spending context and patterns.
* Account, settings, onboarding, backup, and restore flows for Android use.
* Import/export support using user-controlled local JSON backup files.
* Android packaging through Capacitor with native support for reminders, backup handling, and system bar behavior.
* GitHub repository foundation with verification workflow, issue templates, pull request template, public documentation, privacy policy, and security policy.

[Unreleased]: https://github.com/APEX-Studio-OSS/Flow/compare/v1.1.0...HEAD
[1.1.0]: https://github.com/APEX-Studio-OSS/Flow/compare/v1.0.0...v1.1.0
[1.0.0]: https://github.com/APEX-Studio-OSS/Flow/releases/tag/v1.0.0
