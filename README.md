# Flow by APEX Studio

Flow is a local-first expense tracker for Android 10 and later (API 29+). Record purchases, set monthly budgets and see how much you have left to spend. You can use Flow offline without an online account or a bank connection.

[Flow product page](https://apexstudiooss.com/store/flow/) · [Google Play](https://play.google.com/store/apps/details?id=com.flow.apex) · [GitHub Releases](https://github.com/APEX-Studio-OSS/Flow/releases) · [Help and support](https://apexstudiooss.com/store/flow/support/)

## Track your spending

- Record an amount, category, payment method and date. Add a description when you need more context. The **Add Expense** tile in Android Quick Settings opens the expense form directly.
- Set a monthly spending limit and allocate amounts to categories. Check the dashboard for spending and the remaining balance.
- Compare spending by category or date in **Insights**. Turn on local expense reminders if you want a prompt to record purchases.

Flow also preserves notes and date events in backups. The experimental Notes view is off by default.

Flow does not sync between devices, track investments, file taxes or provide financial advice.

## Install and update

**Google Play is recommended.** Install and update Flow from its [Play listing](https://play.google.com/store/apps/details?id=com.flow.apex).

For a direct install, open [GitHub Releases](https://github.com/APEX-Studio-OSS/Flow/releases), expand **Assets** on the latest release and download the signed APK and its matching `.sha256` file. For [Flow 1.1.0](https://github.com/APEX-Studio-OSS/Flow/releases/tag/v1.1.0), run these commands in PowerShell from the download folder.

```powershell
Get-FileHash -Algorithm SHA256 .\Flow-v1.1.0.apk
Get-Content .\Flow-v1.1.0.sha256
```

Compare the full hash with the first value in the checksum file. If they differ, stop. If they match, open the APK on Android and follow the installation prompts.

**Update from the same source.** The Google Play and GitHub builds of Flow 1.1.0 use different signing certificates. Android cannot install one over the other. To switch sources or move to another phone, save a backup first.

1. Open **Account → Export Backup**. Find the JSON file in **Downloads → Flow Backup** and confirm you can access it outside Flow. For a new phone, copy the file to that device.
2. If switching sources on the same phone, uninstall the old build only after checking the backup. Install Flow from your chosen source.
3. Restore the file during setup or use **Account → Import Backup**. In Account, review the summary before confirming. Import replaces the current local records.

## Privacy and backups

Flow stores your records on your device. It has no hosted account service, built-in tracking or cloud sync. APEX Studio has no server copy to restore. **Exported backups are readable JSON.** Keep them private and remove unwanted copies separately.

Read the [repository privacy policy](PRIVACY.md), [website privacy policy](https://apexstudiooss.com/store/flow/privacy/) and [terms](https://apexstudiooss.com/store/flow/terms/).

## Windows development setup

Open the directory containing [package.json](package.json). Flow uses the Next.js App Router, React, TypeScript, Tailwind CSS and Framer Motion. Capacitor packages the static web export for Android.

| Component | Project configuration |
| --- | --- |
| Node.js and npm | Use Node.js 22 with npm to match the Flow Quality Gate. Capacitor CLI 8.4.0 requires Node.js 22 or newer. |
| Android Studio | Install the Android SDK and build tools. The debug script expects the bundled Java 21 runtime at `C:\Program Files\Android\Android Studio\jbr`. |
| Android SDK | Minimum API 29, compile and target API 36 |
| Build tools | Gradle wrapper 8.14.3 and Android Gradle Plugin 8.13.0 |
| Android identity | Application ID and namespace `com.flow.apex`, version `1.1.0`, version code `2` |

### Install and verify

From the project root, install the locked dependencies and run the verification script.

```powershell
npm ci
npm run verify
```

Verification checks versions, runs tests, checks types and lint, then builds the static site in `out/`. Use `npm test` for tests alone or `npm run build` to refresh the web export. Dependency setup and the web build may need internet access, including for fonts.

### Sync and build Android

After a successful web build, run the Windows scripts in order.

```powershell
npm run android:sync
npm run android:debug
```

Sync copies `out/` into the Android project and updates native plugins. The debug script uses the checked-in Gradle wrapper to assemble the debug APK. Maintainers create signed releases in Android Studio and keep signing credentials, local configuration and generated binaries out of Git.

### Repository layout

| Directory | Contents |
| --- | --- |
| [src](src/) | App Router pages, features, components, storage and tests |
| [android](android/) | Capacitor project, native bridge, reminders and Quick Settings tile |
| [assets](assets/) and [public](public/) | Source branding and static app files |
| [scripts](scripts/) | Version checks and test runner |
| [.github](.github/) | Verification workflow, issue forms and pull request template |

## Support and maintenance

Report bugs or suggest features through [GitHub Issues](https://github.com/APEX-Studio-OSS/Flow/issues/new/choose). For questions, use [Flow Help and Support](https://apexstudiooss.com/store/flow/support/) or email [support@apexstudiooss.com](mailto:support@apexstudiooss.com?subject=Flow%20support). Report suspected vulnerabilities [privately](SECURITY.md). Please leave financial records and backup files out of reports.

[Subhodeep Rajak](https://apexstudiooss.com/founder/subhodeep-rajak/) developed Flow at [APEX Studio](https://apexstudiooss.com/). Only APEX Studio maintainers change the official repository and publish releases. We do not accept external patches or pull requests. You can inspect, use, modify and redistribute your own copy under the [Apache License 2.0](LICENSE).

[Maintainer guide](CONTRIBUTING.md) · [Code of conduct](CODE_OF_CONDUCT.md) · [Changelog](CHANGELOG.md) · [Notices](NOTICE)
