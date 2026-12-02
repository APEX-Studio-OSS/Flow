# Flow

Flow is a local-first Android expense tracker developed by Subhodeep Rajak at APEX Studio. Record expenses, plan budgets, and review your spending without creating an account. Your entries stay on your device.

[Get Flow on Google Play](https://play.google.com/store/apps/details?id=com.flow.apex) · [Flow website](https://apexstudiooss.com/store/flow/) · [Help & Support](https://apexstudiooss.com/store/flow/support/)

## Features

- **Expense tracking:** Organise expenses by category, payment method, and date. Add a description when you need more context.
- **Budgets:** Set budgets by category and track spending against them.
- **Spending insights:** Review spending with charts and breakdowns.
- **Quick capture:** Open the expense form from Android’s **Add Expense** Quick Settings tile.
- **Backup and restore:** Export a local backup and import it when needed.

Flow does not connect to bank accounts, sync between devices, or provide financial advice.

## Privacy

Flow does not require an online account or a hosted database. It does not include built-in analytics or remote tracking. Expenses, budgets, and notes are stored on your device.

Exported backups are plain JSON and can contain readable data. Store them somewhere you trust and avoid sharing them publicly. Read the [official Privacy Policy](https://apexstudiooss.com/store/flow/privacy/) or the [repository privacy policy](PRIVACY.md).

## Install and update

- **Google Play (recommended):** Install or update through [Google Play](https://play.google.com/store/apps/details?id=com.flow.apex).
- **GitHub APK:** Open [GitHub Releases](https://github.com/APEX-Studio-OSS/Flow/releases), expand **Assets** on the latest release, and download the signed APK. Use the matching `.sha256` file to verify the download.

**Update Flow from the same source you originally used.** Google Play and GitHub APK builds use different signing certificates, so Android cannot install one over the other. If you choose to switch, export a backup and confirm you can access it outside Flow **before** uninstalling. Then install from the new source and import that backup. See [Help & Support](https://apexstudiooss.com/store/flow/support/) for details.

## Development

Flow uses Next.js, React, TypeScript, Tailwind CSS, and Framer Motion. It is packaged for Android with Capacitor.

### Prerequisites

- Node.js 20 or newer and npm
- Android Studio, Android SDK, and Android build tools for native builds

### Install and verify

```sh
npm ci
npm run verify
```

Verification checks version consistency, runs tests, checks types and lint, and builds the web app. To run just the tests, use `npm test`.

### Sync and build Android on Windows

The repository’s Android scripts use Windows tooling. The debug script expects Android Studio’s bundled Java runtime under the default installation path.

```powershell
npm run android:sync
npm run android:debug
```

For signed release builds, use Android Studio and keep signing keys and passwords outside the repository. Do not commit generated APKs, AABs, build outputs, or local configuration.

### Repository layout

```text
.github/   Workflows and repository templates
android/   Capacitor Android project and native code
assets/    Brand and design assets
public/    Static app assets
scripts/   Verification and development scripts
src/       Application logic, features, and UI
```

## Support and maintenance

- For app questions, bugs, or product feedback, use [Flow Help & Support](https://apexstudiooss.com/store/flow/support/).
- For security concerns, report privately using [SECURITY.md](SECURITY.md), not through public issues.
- APEX Studio maintainers manage the official repository and releases. The project does not accept external code contributions. See the [Maintainer Guide](CONTRIBUTING.md).

## Project information

[Changelog](CHANGELOG.md) · [Terms](https://apexstudiooss.com/store/flow/terms/) · [Code of Conduct](CODE_OF_CONDUCT.md) · [APEX Studio](https://apexstudiooss.com/)

Flow was built by [Subhodeep Rajak](https://apexstudiooss.com/founder/subhodeep-rajak/), founder of APEX Studio. Its source is publicly available under the [Apache License 2.0](LICENSE), which lets you inspect, use, modify, and redistribute your own copy under its terms.
