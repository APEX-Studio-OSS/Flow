# Flow Security Policy

**Report vulnerabilities privately.** Use [GitHub private vulnerability reporting](https://github.com/APEX-Studio-OSS/Flow/security/advisories/new) or email [support@apexstudiooss.com](mailto:support@apexstudiooss.com?subject=Flow%20security%20report) with the subject **Flow security report**. Keep sensitive details out of public issues, pull requests and reviews.

## What to include

- Your Flow version and installation source (Google Play, GitHub APK or a source build). Include the commit for a source build if known.
- Your Android version, device model and any permissions or settings needed to reproduce the problem.
- What you expected Flow to protect, what happened and who could be affected.
- The shortest steps that show the problem with fictional records on a device you control.

Stop if testing could expose someone else's information or destroy data. Never send real transactions, private notes, exported backups, signing keys, passwords or tokens. If a screenshot or log is essential, remove identifying details first.

## Supported versions and scope

APEX Studio supports the **1.1.x** release line and reviews the current source on `main`. Versions before 1.1.0 are unsupported. If you find a problem on an older version that may still affect current users, please tell us which version you tested.

We review unintended access to local data, backup import and export problems, bypasses of setup or reset confirmations, Android permissions, the native bridge and suspected tampering with releases. Flow has no hosted account system, cloud database or remote sync service.

## Downloads and signing

Install from [Google Play](https://play.google.com/store/apps/details?id=com.flow.apex) or [official GitHub Releases](https://github.com/APEX-Studio-OSS/Flow/releases). The two builds use different signing certificates. Follow the [installation and backup instructions](README.md#install-and-update) before changing sources.

For an unexpected checksum or signature, stop the installation. Report the release URL, filename, installation source and the values you compared. Keep keystores, signing properties, local configuration and generated APKs and AABs out of the repository.

## Response

APEX Studio reviews reports on a best-effort basis. We may ask for a smaller example, check affected versions and prepare a fix or workaround. Please coordinate disclosure with us so users have time to protect their data. Let us know if you would like credit.

For ordinary bugs, see the [maintainer guide](CONTRIBUTING.md). For questions about local data, see the [privacy policy](PRIVACY.md).
