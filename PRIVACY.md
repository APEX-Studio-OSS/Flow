# Flow Privacy Policy

**Flow for Android** · APEX Studio · Repository policy updated 24 December 2026

Flow stores your spending records on your device. You can use the app without an online account. Flow does not upload your financial records to APEX Studio, connect to your bank or sync your data between devices. It has no built-in advertising, analytics tracking or remote telemetry.

Read the [privacy policy on the Flow website](https://apexstudiooss.com/store/flow/privacy/) or send questions to [support@apexstudiooss.com](mailto:support@apexstudiooss.com?subject=Flow%20privacy%20request).

## What Flow stores

| Information | How Flow uses it |
| --- | --- |
| Expenses, amounts, dates, descriptions, categories and payment methods | To show transactions, totals and spending charts. |
| Monthly budgets and category limits | To calculate spending against your budget. |
| Notes and date events, when present | To keep context with your records and restore it from a backup. |
| Display name and optional profile image | To personalise your local profile. |
| Currency, appearance, chart settings, reminder preferences and last expense time | To remember your choices and schedule local reminders. |
| Setup and storage settings | To reopen the app and manage local data across updates. |

Flow uses local app storage, including IndexedDB through localForage and Android preferences through Capacitor. APEX Studio has no server copy of these records.

## Android permissions and system features

- **Reminders.** Flow can request notification permission for local expense reminders. Android can notify Flow after a restart or app update so it can reschedule enabled reminders.
- **Quick Settings.** The optional **Add Expense** tile opens the expense form.
- **Profile image.** When you choose a photo, Flow processes it on your device and saves a cropped copy. The original stays with the provider you selected.
- **Files.** Android's document picker lets you select a backup for import. Exports go to the **Flow Backup** folder in Downloads. If you choose a cloud provider or share a file, that service handles its copy under its own policy.
- **Network access.** The Android manifest declares internet access. Recording purchases, calculating budgets and viewing insights work offline.

## Backups and deletion

**Exported backups are plain JSON, without password protection or encryption by Flow.** They can contain financial records, notes, profile details and preferences. Anyone with access to a file can read it. Keep copies in a private location and never attach them to a support request.

| Action | What happens |
| --- | --- |
| **Account → Export Backup** | Flow writes a separate file to **Downloads → Flow Backup**. Check that you can find it before moving phones or uninstalling. |
| **Account → Import Backup** | Flow reads the selected file and shows a summary. Confirming replaces the current records, budgets, categories and profile. Save a separate copy of anything you want to keep first. |
| **Account → Reset Data** | Flow requires a backup export before you can continue. Follow the name and final confirmation steps to reset local data. The exported file remains in Downloads. |
| Clear app storage or uninstall through Android | This can erase Flow's local data without the in-app export step. Previously exported files remain separate. |

You can edit or delete individual records in Flow. To remove exported data, delete the files separately from Downloads and anywhere else you copied them. Resetting Flow does not delete your original profile photo or messages you sent to support.

Flow disables Android app backup and configures exclusions for cloud backup and device transfer. Do not rely on Android to move your records. Export a backup yourself before switching phones or [changing installation sources](README.md#install-and-update).

## Contact and changes

When you email APEX Studio, we receive your address, message and any attachments you include so we can respond. Use fictional examples and omit private financial details. We cannot retrieve or erase your local records remotely. Report suspected vulnerabilities through the [private security process](SECURITY.md).

APEX Studio will update this policy when Flow's data practices change.
