# Contributing to Flow

Anyone can report bugs or suggest features. Only repository collaborators can open pull requests. We do not accept external patches.

You can inspect, fork, modify and redistribute your own copy under the [Apache License 2.0](LICENSE). The maintainer policy applies to the official repository.

## Where to send feedback

Search [existing issues](https://github.com/APEX-Studio-OSS/Flow/issues) before opening a new one. Issues are public, so keep personal and financial information out of reports.

| Topic | Contact |
| --- | --- |
| Installation, updates and backups | Check [Flow Help and Support](https://apexstudiooss.com/store/flow/support/) first. |
| A bug or feature request | Open a [bug report](https://github.com/APEX-Studio-OSS/Flow/issues/new?template=bug_report.yml) or [feature request](https://github.com/APEX-Studio-OSS/Flow/issues/new?template=feature_request.yml). |
| Suspected vulnerability or exposed data | Follow the [private reporting instructions](SECURITY.md). |
| How Flow handles your information | See the [privacy policy](PRIVACY.md). |
| Harassment or another conduct concern | Follow the [code of conduct](CODE_OF_CONDUCT.md). |

## Report a bug

Include your Flow version, installation source, Android version, device model and the screen where the problem occurred. Give the shortest steps, what you expected and what happened. Mention whether data appears missing or a backup is involved. If repeating a step could erase data, stop and describe what you remember.

For a calculation problem, use fictional values. For example, with a monthly category limit of 100 and one purchase of 25 in that category, you would expect 75 remaining. Tell us which month and filters you selected and where you saw a different result.

**Protect your privacy.** Leave out real transactions, names, account details, personal photos, backup files, credentials and unedited logs. Check screenshots for notifications and other identifying details before sharing.

## Suggest a feature

Describe one task, what makes it difficult, what you would like Flow to do and any workaround you use today. Explain how the change would help with everyday expense tracking.

## For APEX Studio maintainers

APEX Studio maintainers push changes directly to `main`, review collaborator pull requests and publish official releases. Check existing issues and pull requests before starting work. See the [Windows setup and build instructions](README.md#windows-development-setup).

- Keep changes focused. Follow the existing Next.js, React and TypeScript patterns. Preserve mobile layouts, touch targets, Android back navigation and the Capacitor bridge.
- Protect offline use, local storage, onboarding, reset confirmations and backup compatibility. Avoid unnecessary permissions, hosted account requirements, analytics and remote tracking. Test with fictional records.
- Review dependencies manually, including changes to [package-lock.json](package-lock.json) and [notices](NOTICE). The project does not use Dependabot for updates.
- Use `npm run verify` for application changes. For Android changes, sync after the web build and check the debug build on a device. For documentation, check links, forms and commands against the repository.
- Describe the reason for the change, checks performed, limitations and any remaining device tests. Include redacted screenshots for visual changes. Update the [changelog](CHANGELOG.md) for user-visible changes and review the privacy and security policies when data handling changes.
- Keep signing keys, passwords, local configuration, backups and build outputs out of Git. Publish official binaries only through the established release channels.

The [Flow Quality Gate](.github/workflows/verify.yml) runs **Validate Project** on pushes to `main` and pull requests targeting `main`. Maintainers review the results as part of routine maintenance. The check is advisory.

Follow the [code of conduct](CODE_OF_CONDUCT.md) throughout review.
