# Changelog

This file is the full internal release log. Keep all useful development notes here, then copy only the user-facing highlights to the app strings and Play Market notes.

## 0.15.0

### User-facing
- Added events for transactions and event filters.
- Added a cumulative income and expense chart.
- Improved quick category selection and navigation to the default category.
- Localized the app name.

### Development
- Bumped the Play Market release version to 0.15.0 (79).
- Added localized version-history entries for all six supported locales.
- Added event management, optional event dates, duplicate-name prevention, event selection, and event filters for the Journal and Reports.
- Added the cumulative income and expense report chart.
- Added category quick-access label choices and a default category destination for the add-category button.
- Added release signing configuration driven by environment variables so signing credentials are not stored in the project.
- Built and signed the 0.15.0 (79) release bundle, verified its signature and version, and passed all 44 release unit tests.

### Hotfix build 80
- Fixed a startup crash when an existing quick-access preference is normalized from `categories` to `categories_plus`.
- Kept `versionName` at 0.15.0 and raised `versionCode` from 79 to 80.
- Built and signed the 0.15.0 (80) bundle, verified its version and signing certificate, and passed all 44 release unit tests.

## 0.14.6

### User-facing
- Improved income and expense reports.
- Updated the report chart.
- Improved transaction editing.
- Added the ability to change category group names and icons.
- Fixed bugs and improved stability.

### Development
- Bumped the Play Market release version to 0.14.6 (78).
- Raised the minimum supported Android version to Android 7.0 (API 24) to meet Google Play requirements.
- Added localized 0.14.6 version-history strings and Play Market notes for all six supported locales.
- Grouped report sectors by parent category and flow type, with separate income and expense totals.
- Added bidirectional report donut animation and separate grouping for small income and expense sectors.
- Aligned payment editing with payment creation, including quick account and currency selection, calculator input, scroll-wheel amount entry, and parent-aware category labels.
- Added parent-category name and icon editing from the Categories screen.
- Added report aggregation and fragment restoration test coverage.
- Built, signed, and verified the final 0.14.6 Play Market bundle with the provided release certificate.

## 0.14.5

### User-facing
- Added a choice of accounting mode on first launch.
- Added a quick mode for simple personal finance tracking.
- Added an option to start with no preset accounts or categories.
- Improved the initial setup flow and its recovery after interruption.
- Added an option to hide currencies in the Journal.
- Fixed transfer totals between accounts.
- Fixed bugs and improved stability.

### Development
- Bumped the Play Market release version to 0.14.5 (77).
- Added localized 0.14.5 version-history strings for English, German, Belarusian, Belarusian Latin, Polish, and Russian.
- Separated language selection from data setup and added Quick, Full, and Empty first-launch modes.
- Added a simplified flat category layout and mode-specific defaults and settings.
- Included accounting mode, Journal currency visibility, and category usage-count settings in backup and restore.
- Added and expanded tests for first-launch state, default categories, and transfer totals.
- Built, signed, and verified the 0.14.5 Play Market bundle with the provided release certificate.

## 0.14.4

### User-facing
- Added a new tile view for categories.
- Added German and Belarusian language support.
- Improved the initial app setup.
- Fixed bugs and improved stability.

### Development
- Bumped the Play Market release version to 0.14.4 (76).
- Added localized 0.14.4 version-history strings for English, German, Belarusian, Belarusian Latin, Polish, and Russian.
- Added a Rows/Tiles setting for the main Categories list and made a three-column tile grid the default for new installations.
- Refined category tile spacing and fixed the category-icon picker scroll range.
- Added German, Belarusian, and Belarusian Latin localizations, including localized built-in account and category names.
- Aligned all bundled localization resources and added automated completeness, structure, plural, and format-argument validation.
- Made interrupted first-launch setup restart safely while preserving compatibility with the legacy first-launch state.
- Built, signed, and verified the 0.14.4 Play Market bundle with the existing release certificate.

## 0.14.3

### User-facing
- Updated category icons.
- Improved app functionality.
- Redesigned the Settings screen.
- Improved app stability and appearance.

### Development
- Bumped Play Market release version to 0.14.3 (74).
- Added short 0.14.3 version history strings for English, Russian, and Polish.
- Added 0.14.3 Play Market notes in English, Russian, and Polish.
- Migrated category icons to stable Material Symbols Rounded keys and backfilled built-in categories without overwriting selected icons.
- Refined Settings sections, category panel controls, layout, and navigation.
- Improved system Back behavior and top-level drawer navigation.
- Added Reports to the default quick access panel instead of Fast Payments for new installs.

## 0.14.2

### User-facing
- Added recently and frequently used categories.
- Categories are now easier to select and customize.
- Improved transfers between your own accounts.
- Added quick periods for the journal and reports: week, month, last 30 days, and more.
- Date filtering is now more accurate.
- Fixed bugs and improved stability.

### Development
- Bumped Play Market release version to 0.14.2 (72).
- Added short 0.14.2 version history strings for English, Russian, and Polish.
- Added 0.14.2 Play Market notes in English, Russian, and Polish.
- Added category usage tracking and update flow from version code 71 to 72.
- Added recent and frequent category panels.
- Moved category controls into Settings.
- Added a dedicated transfer editing flow.
- Added quick time-period presets and inclusive date filtering for Journal and Reports.

## 0.14.1

### User-facing
- Renamed the Russian version of the app to `Учёт финансов` due to a possible copyright issue.
- Added favorite categories.
- Improved the category interface.
- Improved stability.

### Development
- Bumped Play Market release version to 0.14.1 (71).
- Added short 0.14.1 version history strings for English, Russian, and Polish.
- Added 0.14.1 Play Market notes in English, Russian, and Polish.
- Added category state columns and favorite-category filtering support.
- Improved expanded category group layout and fixed empty categories after returning from payment.

## 0.14.0

### User-facing
- Added a new default category group for Subscriptions & Online Services with Video, Music, Cloud Services, Software & Apps, Games & Gaming Services, and Other subcategories.
- Redesigned the Reports overview with a lighter summary card, compact filters, a donut chart, and a category breakdown list.
- Added category icons and progress bars to the Reports breakdown list.
- Added localized income/spending report titles and donut-center labels.
- Added parent and no-parent category selection for Reports, including income/spending presets, clear selection, and partial parent checkboxes.

### Development
- Added a code-version update from 69 to 70 to backfill the Subscriptions & Online Services category group and its new bundled category icons on existing installs.
- Bumped Play Market release version to 0.14.0 (70).
- Added short 0.14.0 version history strings and Play Market notes for English, Russian, and Polish.
- Reports now query income and spending by report type and ignore transfers.
- Reports category selection now recalculates parent checkbox states when individual income or spending categories are selected.
- The selected category filter now preserves an intentionally empty selection instead of falling back to all categories.
- Added stable report category colors, report-specific typography dimensions/styles, and a dedicated breakdown adapter/model.
- Added a two-line donut center and automatic light/dark label color selection for chart slices.
- Known follow-up: polish donut slice value formatting because amount and percent can visually merge on narrow slices.

## 0.13.3

### User-facing
- Fixed language selection during first app setup.
- Fixed default account creation with localized names.
- Added a sick leave payments subcategory to the default Income directory.
- Improved first-launch stability and existing data updates.

### Development
- Bumped Play Market release version to 0.13.3 (69).
- Kept first-launch default accounts canonical as Card/Cash while filling Russian and Polish display names.
- Reused the shared supported-language catalog for first-launch language selection and excluded System default from the setup flow.
- Existing installs backfill the sick leave payments income category through the app update flow without a Room schema bump.
- Added short 0.13.3 version history strings and Play Market notes for English, Russian, and Polish.
- Built and signed the 0.13.3 release bundle with the provided release keystore.

## 0.13.2

### User-facing
- Fixed issues when restoring screens and dialogs after configuration changes.
- Fixed restoring current encrypted database backups after schema updates.
- Added new default category icons.
- Added a sick leave payments subcategory to the default Income directory.
- Improved app language selection stability during first launch.
- Improved app stability.

### Development
- Bumped Play Market release version to 0.13.2 (68).
- Added short 0.13.2 version history strings for English, Russian, and Polish.
- Added 0.13.2 Play Market notes in English, Russian, and Polish.
- Declared supported application locales with Android `localeConfig`.
- Reused the shared `AppLanguage` catalog for first-launch and Settings language titles.
- First launch now rebuilds the language radio buttons from supported languages and restores the current setup step after recreation.
- Existing installs backfill the sick leave payments income category through the app update flow without a Room schema bump.
- Built and signed the 0.13.2 release bundle with the local release keystore.

## 0.13.1

### User-facing
- Added icons for default parent categories and subcategories on first launch.
- Added more category icons for clearer default category setup.
- Added a Journal setting for parent category display: icon, icon with label, or label.
- Fixed restoring fresh encrypted database backups after database schema updates.

### Development
- Default category icons now use stable `CategoryIconNames` and are resolved to current drawable resources during first launch.
- Icon synchronization now preserves unknown user icon entries and backfills newly bundled category icons for existing installs.
- Journal queries now include parent category icons, and the new parent-category display mode is included in backup/restore settings.
- Shared the current Room database schema version with backup validation so restore support advances with future migrations.
- Verified the backup transfer scenario on device with `BackupTransferInstrumentedTest`.

## 0.12.1

### User-facing
- Added Polish language support in first launch and Settings.
- Added Polish translations for app screens and standard category names.
- Existing standard categories now receive Polish display names after update.
- Added centered date separators in the Journal: today, yesterday, the day before yesterday, and older dates in the system long-date format.
- Added a Journal setting to show or hide date separators. It is enabled by default.

### Development
- Added database version 11 with nullable Polish display-name columns for cash accounts, categories, parent categories, and quick payments.
- Added migration-time Polish backfill for standard data and extended localized SQL/display helpers to use Polish names.
- Journal entries now render through mixed RecyclerView row types for payments and date separators.
- Persisted the date separator setting in SharedPreferences and included it in backup/restore settings.

## 0.12.0

### User-facing
- Updated the app theme.
- Added a Personal Care starter category group.
- Fixed minor interface and stability issues.
- Kept the Add button visible and correctly placed above the keyboard when the description field is focused on the Entering screen.

### Development
- Bumped Play Market release version to 0.12.0 (64).
- Extended the keyboard-aware scroll adjustment on the new payment form to handle the description field as well as the amount field.

## 0.10.2

### User-facing
- App name is now consistent with the package identity: English `My Home Bookkeeping`, Russian `Моя домашняя бухгалтерия`.
- The Currencies screen now adds currencies from the saved first-launch catalog: existing currencies are shown as locked checked items, new ones can be selected with checkboxes and added together.
- Manual currency creation is still available from the new three-dot menu next to the Add currency button.
- First launch now offers three setup modes after language selection: default setup, custom setup, and clean setup for database transfer.
- Default setup now skips category selection, adds all default categories automatically, asks for default currency in a dialog, and opens Journal after setup.
- Clean setup now creates only technical icon dictionaries, leaves user directories empty for database transfer, opens Journal, and shows a restore hint.
- Added a Personal Care starter category group on first launch with hairdresser, cosmetics, body care, manicure, barbershop, fragrance, hygiene, and other subcategories.
- Russian language switching now refreshes the app screen immediately, including the toolbar, drawer, and quick access panel.
- Existing default Card and Cash accounts now show localized Russian names after update.
- Existing standard categories and parent categories now receive missing Russian display names without overwriting user-entered names.
- Improved first launch: category and currency setup is simpler for new users.
- New users can choose starter category groups, and the app no longer creates quick payments automatically during setup.
- First-launch category groups are now selected by default; Income and Products ask for confirmation before being turned off.
- First launch now shows Card and Cash directly on the default account step, then adds both accounts with the selected default.
- Categories navigation is more reliable and can open a new payment with the selected category.
- The "Add next entry" button after saving a payment now opens Categories so the next payment can start from category selection.
- Journal totals are now shown separately for each currency, prefixed with ISO codes like PLN and USD.
- Journal currency total rows are more compact: income and spending use signed amounts while balance stays explicitly labeled.
- Added small stability and setup-flow fixes.

### Development
- Reused the first-launch currency catalog for post-install currency additions and added a split Add currency action with a catalog dialog plus manual-entry overflow menu.
- Split language selection and setup-mode selection into separate first-launch steps so locale changes do not interrupt setup routing.
- Persist first-launch setup mode temporarily in SharedPreferences and clear it when setup finishes.
- Made first-launch technical icon dictionary seeding idempotent and synchronous before default account selection.
- Removed fire-and-forget cash account inserts from first-launch completion.
- Expanded `DefaultCategoryCatalog` with the Personal Care group and unit coverage for its English and Russian starter categories.
- Replaced an API 24+ locale lookup in first-launch categories with the existing AppLanguage helper for minSdk 21 compatibility.
- Added a reusable default category catalog and unit coverage for first-launch defaults.
- Split first-launch account, default account, and category setup into separate steps.
- Consolidated first-launch cash account creation into the default-account step and reduced setup from 6 steps to 5.
- Added database version 9 with nullable English-name columns for cash accounts, categories, parent categories, and quick payments.
- Added idempotent localized-name backfill for existing database rows so version 9 data can display Russian names even when the localized columns were empty.
- Added migration-time localized-name backfill for default Card and Cash accounts.
- Recreated the main Activity after app language changes so already inflated navigation UI is rebuilt with the selected locale.
- Added localized confirmation strings for turning off vital first-launch categories.
- Fixed standalone Categories navigation state handling.
- Routed the post-save next-entry action through standalone Categories mode instead of Fast payments.
- Journal balance rows now group income, spending, and balance by currency ISO code using the already loaded journal list.

## 0.10.1

### User-facing
- Fixed parent category sorting on the Categories screen: parent categories can now be dragged freely through the list.
- Added a Quick access panel section in Settings.
- Users can choose 3 to 5 bottom navigation buttons from Fast payments, Free payment, Categories, Currencies, Accounts, Journal, Reports, and Settings.
- Added a language setting for testing the app in any bundled language: system default, English, or Russian.
- New installs now start with Fast payments, Categories, Journal, and Settings in the bottom panel; existing installs keep the previous panel and receive Settings as an extra shortcut.
- Settings rows now keep labels and values on one line for a cleaner quick payment settings layout.
- Categories can now be used as a fast payment start screen: tapping a category outside selector flows opens Free payment with that category already selected.
- Journal entries and the Free payment category button now show parent category paths, with long names split or truncated safely.
- New installs now show currency and cash account selectors as horizontal scrolling quick selectors in Free payment by default.
- First-launch currency selection now shows only major currencies first, keeps more fiat currencies and crypto behind separate expanders, and includes quick search.
- First launch now defaults the start section to Categories, opens Journal after setup, blocks accidental Back navigation during setup, and shows an empty-journal hint for creating the first entry from Categories.
- The first-launch Belarusian ruble entry now uses the Belarusian display name `Беларускi Рубель`.
- First launch now separates cash account setup, default account selection, and category selection into distinct steps.
- First-launch categories now show selectable parent category groups; selected groups create their subcategories automatically without generating quick payments.

### Development
- Parent category drag-and-drop now mirrors subcategory reordering: the in-memory order is updated during drag with `notifyItemMoved`, and the saved order is committed when the drag ends.
- Added unit coverage for moving parent category order keys up and down.
- Added `QuickAccessPanel` as the shared source of truth for available bottom navigation destinations, default panel layouts, icons, limits, and SharedPreferences persistence.
- Bottom navigation is now built programmatically from saved quick access settings and updates when the Settings screen saves a new panel.
- The Settings screen now renders quick access rows dynamically, supports adding/removing panel buttons within the 3-5 limit, and prevents duplicate selections with a user message.
- Added an `AppLanguage` helper around AppCompat application locales, with SharedPreferences persistence and backup/restore support for the selected app language.
- Category taps now distinguish selector sources from standalone Categories navigation, preserving existing selector SharedPreferences while writing standalone picks to the new-payment category key.
- Query category selection now handles `nav_money_moving_query` in the shared selector persistence path.
- Full money movement queries now include parent category names for UI-only category path rendering.
- Quick payment currency and cash account selection now share explicit default constants across Free payment, Settings, backup, and restore.
- First-launch currency groups now sort by ISO code for stable mixed-language ordering, and the setup flow blocks Back navigation until onboarding is complete.
- Removed the first-launch selected-currency counter from the currency picker layout and added a Journal empty-state card that is shown only when there are no entries.
- Added a reusable default category catalog for future standard-category restore/add flows and unit coverage for its first-launch defaults.
- Disabled automatic first-launch quick payment creation while keeping the old creation block commented for a future setup flow.

## 0.10.0

### User-facing
- Moved scattered settings into one Settings screen.
- Added startup section selection: Fast payments, Categories, or Journal.
- Added default currency and cash account selection and automatic preselection in new payments.
- Added transfers between own cash accounts.
- Added zero-amount confirmation for digit-based quick payment entry.
- Kept the Add button usable while the amount keyboard is open and the description field reachable.
- Improved category dialogs, category add actions, input fields, dialog buttons, and the payment calculator.
- Reworked first-launch currency setup with grouped currency and cryptocurrency selection.
- Updated the app target to Android 16 API level 36 for Google Play release requirements.

### Development
- Updated Android Gradle Plugin to 8.13.0 and compile SDK to Android 16 QPR2 API level 36.1.
- Settings shortcuts now open the shared Settings screen on the relevant section.
- Category list editing from Settings opens Categories in drag-and-drop order mode.
- Old quick payment settings and category sorting dialogs were removed.
- Added payment type storage, database migration, integrity checks, backup checks, and on-device tests.
- Journal, directory screens, and create/edit payment screens were refreshed while preserving existing ids and data flow.
- Google Play update checking was restored from Settings.

## 0.9.9

### User-facing
- Fixed category screen list glitches.
- Added category search from the top app bar.
- Improved category filtering and long parent category names.
- Fixed creating and editing categories without a parent category.

### Development
- Updated the app to target Android SDK 35.
- Improved first-launch currency selection handling.

## Older Releases

- 0.9.8: Fixed icon stability after updates and added encrypted backup/restore.
- 0.9.7: Added multi-currency first launch, quick category search, quick selection, and a payment calculator.
- 0.9.6.1: Fixed quick payment add button and journal popup behavior.
- 0.9.6: Added quick next-payment popup, amount clear button, portrait-only mode, and UI fixes.
- 0.9.5: Improved quick payments and fixed bugs.
- 0.9.3: Added more icons and fixed display errors.
- 0.9.2: Added category icons and the version history message after updates.
- 0.9.1: Added quick payment sorting.
- 0.9.0: Added quick payments.
- 0.8.x and earlier: Reports, journal, first launch, dialogs, styles, localization, and base bookkeeping features.
