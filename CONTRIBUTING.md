# Contributing to Flow

APEX Studio welcomes bug reports and product suggestions. Only APEX Studio maintainers review and merge changes to the official repository and publish releases. We do not accept external pull requests or patches.

You can inspect, fork, modify and redistribute your own copy under the [Apache License 2.0](LICENSE). The maintainer policy applies to the official repository.

## Where to send feedback

GitHub Issues is disabled for Flow. The forms under [.github/ISSUE_TEMPLATE](.github/ISSUE_TEMPLATE/) help maintainers record reports internally.

| Topic | Contact |
| --- | --- |
| Installation, updates and backups | Check [Flow Help and Support](https://apexstudiooss.com/store/flow/support/) first. |
| A bug or feature request | Email [support@apexstudiooss.com](mailto:support@apexstudiooss.com?subject=Flow%20feedback). |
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

Start with the [Windows setup and build instructions](README.md#windows-development-setup). Check existing reports and pull requests before opening a new one.

- Keep changes focused. Follow the existing Next.js, React and TypeScript patterns. Preserve mobile layouts, touch targets, Android back navigation and the Capacitor bridge.
- Protect offline use, local storage, onboarding, reset confirmations and backup compatibility. Avoid unnecessary permissions, hosted account requirements, analytics and remote tracking. Test with fictional records.
- Review dependencies manually, including changes to [package-lock.json](package-lock.json) and [notices](NOTICE). The project does not use Dependabot for updates.
- Use `npm run verify` for application changes. For Android changes, sync after the web build and check the debug build on a device. For documentation, check links, forms and commands against the repository.
- Describe the reason for the change, checks performed, limitations and any remaining device tests. Include redacted screenshots for visual changes. Update the [changelog](CHANGELOG.md) for user-visible changes and review the privacy and security policies when data handling changes.
- Keep signing keys, passwords, local configuration, backups and build outputs out of Git. Publish official binaries only through the established release channels.

Maintainer pull requests into `main` require the **Validate Project** check and a squash merge. Follow the [code of conduct](CODE_OF_CONDUCT.md) throughout review.
