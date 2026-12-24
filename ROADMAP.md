# Roadmap

This file is for future ideas. Move finished work to `CHANGELOG.md` during release preparation.

## Payments

- Completed: split free payment and transfer into separate fragments, with a switch button on both screens.
- Completed: add transfer to the drawer menu and quick access panel settings.
- Completed: keep source/destination account and currency selectors working from the separate transfer fragment.
- Completed: fix drawer and quick access navigation for the separate transfer screen.
- Completed: add a dedicated transfer edit fragment that updates both linked transfer rows as one operation.
- Completed: keep payment editing in its own fragment while aligning its payment-only layout and behavior with payment creation, including quick account/currency selection, calculator input, scroll-wheel amount entry, and parent-aware category labels.
- Completed: maintain category usage counts when regular payments are created, changed, or deleted; transfers and transfer fees stay out of the count.
- Completed: place event selection and transfer-specific rate and fee settings in an animated, expandable “More” section beneath the payment description, and remove the separate event settings page.
- Completed: show only the quick payment settings action on payment and transfer entry screens, preventing a duplicate settings icon.
- Completed: store unfinished payment drafts in one nullable Room table with migration 16 to 17, instead of SharedPreferences.
- Completed: save a payment draft only when the user has entered an amount, description, or manually selected date; a preselected category alone does not create an empty draft.
- Completed: show a red dot for categories that have a payment draft in both tile and row views, and remove that draft by its ID only after the payment is added successfully.
- Completed: keep draft saving synchronous before leaving the payment screen so the category indicator sees the committed database row.
- Completed: move configured quick access pages to ViewPager2 so the neighboring fragment follows the finger and AndroidX handles the release fling and page snap; avoid interrupting settling with redundant bottom-navigation selection, and defer page-list updates until scrolling is idle.
- Completed: keep configured quick-access destinations inside the swipe pager when navigating from a restored standalone screen, and restore the pager after Android recreates a top-level destination; this prevents bottom-navigation navigation from leaving the app without swipe navigation.
- Later: if device testing shows ViewPager2 settling still differs from the home-screen feel, replace its release snap with a Launcher3-style velocity-and-distance calculation for the destination page and animation duration.
- Add several ways to create a payment from quick payments.
- Allow creating a quick payment with changed parameters.
- Add a shopping-list style helper for entering several purchases inside one payment.
- Consider using the reserved lower area of the payment entry form for an ad placement without hiding the Add button above the keyboard.
- Support payments in different currencies with an exchange rate saved at payment time.
- Add receipt recognition with AI.
- Add a home-screen widget for quickly adding a receipt.

## Events

- Completed: add event management with an icon, optional start/end date and time, automatic payment assignment, comment, and a text coordinate field reserved for future map support.
- Completed: link payments to multiple events through a many-to-many relation and migrate the database for event storage.
- Completed: assign matching automatic events using the payment date; allow manually removing an event from a payment without deleting the payment.
- Completed: allow selecting multiple events on payment creation and editing, including an explicit No event choice.
- Completed: filter the Journal and Reports by event while keeping their other filters available.
- Completed: style the event editor with the existing dialog fields, icons, colors, switches, and button treatments.
- Completed: prevent duplicate event names after trimming and collapsing whitespace, comparing case-insensitively while allowing an event to keep its own name when edited.
- Completed: make event dates optional and place the date fields and automatic payment assignment switch inside a collapsed “Add dates” section.

## Journal

- Completed: include incoming and outgoing transfers in the per-currency `+` and `-` journal totals while keeping the balance calculation unchanged.
- Completed: add centered date separators between journal payments, with Today, Yesterday, Day before yesterday, and localized long dates.
- Completed: add a setting for showing parent categories in the Journal as icon, icon with label, or label.
- Completed: show category bulk-selection buttons only when Categories is opened from the Journal category filter.
- Completed: add a reusable time-period picker for the Journal with local-day boundaries, dynamic presets, and a separately stored period mode.
- Completed: hide currency labels by default in Quick tracking, keep them visible in Full tracking, and provide a Journal checkbox to override the default.
- Decide whether the journal currency display setting should also apply to fast payment cards and payment detail dialogs.

## Reports

- Completed: redesign the Reports overview with a summary card, filter controls, donut chart, category breakdown list, empty state, and localized income/spending titles.
- Completed: add parent and no-parent category selection for reports, with income/spending presets, clear selection, and partial parent checkboxes.
- Completed: keep report SQL category/period based, ignore transfers, and keep an intentionally empty category selection empty instead of treating it as all categories.
- Completed: remove legacy Reports `report_type` / `PieIncome` / `PieSpending` logic and use one shared report category selection.
- Completed: add stable category colors, category icons in the breakdown list, and lightweight filter controls with icons.
- Completed: add a two-level donut center with localized total-spending/total-income labels.
- Completed: refine donut slice labels so amount and percent never visually merge on device.
- Completed: continue typography and spacing polish from the current reports baseline.
- Completed: aggregate report sectors by parent category and flow type, draw income and expense as green and red paths that diverge from a shared top origin, and group tiny sectors separately for each flow.
- Completed: animate the report donut from the shared top origin in both directions at once, with income revealing clockwise and expenses counter-clockwise.
- Completed: show separate localized income and expense totals in the donut center, while hiding the absent flow when a report contains only one type.
- Completed: scroll tapped donut sectors to their breakdown rows, highlight the selected rows, and provide a fading return-to-chart button.
- Completed: remove the unused report menu fragment so Reports navigation goes directly to the active report screen.
- Completed: add the reusable time-period picker to Reports with local-day boundaries, dynamic presets, and an independently stored period mode.
- Completed: add an extensible report-view selector at the top of Reports, using a radio-button dialog for the existing category view and future visualizations.
- Completed: add a cumulative income-and-spending chart based only on real journal operations, with local calendar dates and automatic day, week, or month grouping for the selected period.
- Completed: keep the cumulative chart and category report on the same period and category filters, without generated demo operations or report-only sample data.
- Next: verify cumulative totals and bucket boundaries with representative real data across short, medium, and multi-year periods.
- Later: add one shared currency selector and conversion policy for every report instead of solving currency handling separately per visualization.
- Later: add more selectable report views, starting with a Sankey-style flow report after its category and transfer semantics are defined.

## First Launch And Defaults

- Completed: make first-launch language selection data-driven and keep System default out of the setup flow.
- Completed: keep default cash accounts canonical as Card/Cash on new installs while filling Russian and Polish display names.
- Completed: assign icons to default parent categories and subcategories during first launch.
- Completed: keep first-launch language selection generated from the shared supported-language catalog.
- Completed: restore the current first-launch setup step after language-change recreation.
- Completed: verify the full first-launch flow on device after changing the app language; setup controls use the selected locale on every step.
- Completed: keep legacy `FIRST_START` / `CONFIGURING` / `COMPLETED` migration compatible while tracking post-install full setup separately from application installation.
- Completed: make language selection the only mandatory installation screen, then mark the app installed and open the empty Journal.
- Completed: show the setup-mode chooser as a modal dialog over the visible Journal instead of continuing the full-screen first-launch wizard.
- Completed: connect Full tracking to the existing currency, default account, and complete default-category setup without showing the language step again.
- Completed: return an interrupted Full tracking setup to the empty Journal and setup-mode dialog without affecting existing installations.
- Completed: add a persistent accounting mode independent from first-launch state, keep Full tracking as the default for existing installs, and include the mode in backup/restore settings.
- Completed: implement Quick tracking as a one-screen setup that offers Card and Cash checkboxes, requires at least one account, and uses Cash as the default when both are selected.
- Completed: make Quick tracking create one localized default currency (Money / Деньги / Pieniądze / Geld / Грошы / Hrošy) without showing currency-selection screens.
- Completed: make Quick tracking turn every built-in parent category into a flat category with no parent, skip category selection, and reuse category tiles without parent headers.
- Completed: keep Quick tracking categories flat in category editing and report filters, and hide hierarchy-only category settings while leaving the Full tracking flow unchanged.
- Completed: preselect Quick tracking in the setup-mode dialog without saving the choice until confirmation.
- Completed: show a short localized description below the three setup modes and update it when the choice changes.
- Completed: resolve built-in Card and Cash icons synchronously during setup so accounts cannot be saved before their icons load.
- Completed: use separate Quick/Full defaults for Journal currency visibility and show category usage counts by default while respecting saved user choices.
- Completed: rename the built-in income group to Earnings / Заработок for new installs only, with the Quick tracking earnings tile pinned first and an unlabeled add-income tile second.
- Completed: initialize Quick tracking spending tiles in the agreed 17-category order, then sort them by payment usage count with the initial order as the tie-breaker; keep the add-spending tile last.
- Completed: keep Subscriptions & Online Services in the starter catalog for both setup modes, creating its normal group and children in Full tracking and only a flat category in Quick tracking; retire the old category-adding update.
- Later: add a Settings switch between Quick and Full tracking after defining how existing categories should be migrated in both directions.
- Completed: make Leave app empty finish setup with only technical icon dictionaries, keep currencies, accounts, and categories empty, and offer manual entry or backup restore afterward.
- Keep built-in currency names as canonical international names; they are intentionally not localized with the surrounding interface.
- Completed: make Categories, Journal, Reports, and Settings the default quick access panel, replacing Fast Payments with Reports for new installs.
- Completed: allow the Categories quick access button to use either the localized “Categories” label or “+”.
- Completed: add a localized “Add” label to the Categories “+” quick access button, using “Neu” in German.
- Later: revisit the bottom-navigation “+” icon positioning.
- Keep first-launch currency search simple and visible; refine spacing only if the setup screen gets crowded.
- Allow choosing or entering a custom currency name during first launch.
- Support opening balance when creating a new account.
- Later: move default cash accounts, parent categories, and categories to key-based localization through Android string resources so new languages do not require new database name columns.

## Android Compatibility

- Completed: add Polish app language, including first-launch/settings selection and localized default category data.
- Completed: declare bundled app locales with Android locale config for English, Polish, Russian, German, Belarusian, and Belarusian Latin.
- Completed: recreate the Activity after first-launch language selection so the next setup step uses the selected resources.
- Completed: align all bundled translations with the current interface, including localized accessibility descriptions and a complete set of 406 translatable resources per locale.
- Completed: mirror localization resources across thematic `strings_*.xml` files and add an automated completeness, structure, type, plural, and format-argument check.
- Completed: order first-launch languages alphabetically with Belarusian Latin before Belarusian Cyrillic and display Russian as `Русский` in the English language list.
- Completed: show the Russian and Belarusian flags beside their languages in first-launch and Settings selectors, while keeping Belarusian Latin flagless.
- Completed: update the app launcher icon assets from the wallet artwork, using a 70% foreground scale for better launcher spacing.
- Completed: rename the Russian app title to Учёт финансов and add a 0.14.1 version-history note for the trademark-conflict wording.
- Completed: rename the app title on the device to localized translations of “Pocket Bookkeeping” across all six supported languages.
- Completed: make the system Back button follow the actual navigation back stack instead of returning through the old quick-payment-oriented flow.
- Completed: show the drawer burger on top-level screens from the main menu while keeping the toolbar Back arrow on inner screens.
- Recheck Android 15 edge-to-edge insets after any future toolbar, bottom navigation, dialog, or bottom sheet layout changes.
- Keep string resources split by feature and mirrored between `values` and localized `values-*` folders.

## Repository Hygiene

- Completed: prepare and verify 0.15.0 builds 79 and 80 with version-history strings for all six supported locales, changelog, Play Market notes, and signed bundles; fix the startup crash caused by quick-access preference migration; pass all 44 release unit tests.
- Completed: prepare the 0.14.6 release version, localized version-history strings, changelog entry, and Play Market notes; raise the minimum supported version to Android 7.0 (API 24) for Google Play automatic protection; build, sign, and verify the final Play Market bundle.
- Completed: prepare the 0.14.5 release version, localized version-history strings, changelog entry, Play Market notes, signed Play Market bundle, and verification.
- Completed: prepare the 0.14.4 release version, localized version-history strings, changelog entry, signed Play Market bundle, and verification.
- Completed: prepare the 0.14.3 release version, localized version-history strings, changelog entry, and Play Market notes.
- Completed: prepare the 0.14.2 release version, localized version-history strings, changelog entry, and Play Market notes.
- Completed: prepare the 0.14.1 release version, localized version-history strings, changelog entry, and Play Market notes.
- Keep release bundles, APKs, temporary screenshots, UI dumps, and device database copies out of git.
- Keep the current Play Market AAB as a local publication artifact only.

## Directories

- Completed: let users change account icons from the edit dialog using stable Material Symbols keys, including bank, card, wallet, payment, cash, savings, currency, and personal-account icons.
- Add currency icons.
- Completed: add favorite category toggles on the Categories screen, with a toolbar filter that shows only favorite categories and collapses groups when the filter is turned off.
- Completed: add the recent used categories panel on the Categories screen, with a remembered collapse state, localized tiny title, optional tiny category labels, and a 5-20 item setting.
- Completed: migrate category icons to an app-owned catalog of stable Material Symbols Rounded keys, use the keys throughout category and report UI, and backfill built-in categories once through `Update72To73` without overwriting selected icons.
- Completed: fix the category-icon picker scroll range so it ends after the last icon without an empty tail.
- Completed: let parent categories choose an icon when created and edit their name and icon from the Categories screen with a long press.
- Completed: run the critical Material Symbols icon backfill before the first screen is built, retry it from the actual database state after interrupted updates or restores, and publish the 0.14.3 patch as build 75.
- Completed: add sick leave payments to the default income subcategories and backfill existing installs through the app update flow.
- Completed: add the Subscriptions & Online Services category group to the first-launch catalog; the historical app-update backfill has been retired.
- Completed: refine expanded category groups so the parent header and subcategories read as one container with a clean divider transition.
- Completed: close expanded favorite-only category groups with rounded bottom corners when the add-subcategory row is hidden.
- Completed: keep Categories populated after returning from new payment with the Back button.
- Completed: show an entry-oriented Categories title except when opened from Journal category filtering.
- Completed: move category order editing into Settings, add a Categories settings shortcut, show usage-frequency counts by default with an optional toggle, and remove parent-row subcategory counts.
- Completed: add a frequently used categories panel on the Categories screen, sorted left-to-right by usage count, with matching settings and switchable panel order.
- Completed: align Recent and Frequently Used category settings panels with the Categories group UI, using flat expandable headers and a divider between the panels.
- Completed: add a Rows/Tiles setting for the main Categories list, default new installs to a three-column tile grid, keep the existing row layout intact, and use compact icon-first tiles with favorite controls, neutral outlines, operation indicators, and an add-subcategory tile.
- Completed: lower category tile icons and keep labels centered in the remaining space for more balanced card spacing.
- Later: add category reordering support to the tile layout; ordering remains available only in row mode for now.
- Keep first-launch currency selection and the currency catalog add dialog aligned in search, grouping, and selection states.
- Add inactive/obsolete markers for cash accounts and categories, with inactive items moved to the end.
- Continue refining starter income and spending category groups.
- Consider usage-frequency sorting for currencies, accounts, and categories.

## Security

- Improve saved row handling after entering a password.
- Add proper login after entering a password.

## Database Ideas

- Completed: validate backup database tables against their schema version through Room version 17, while allowing older backups to migrate on restore.
- Completed: add category flags for favorite/hidden state, hidden timestamp, and stored usage count.
- Completed: backfill category usage counts from existing regular payments through the app update flow.
- Add nullable stable keys for default cash accounts, parent categories, and categories, then migrate known built-in rows by English/Russian/Polish names while leaving user-created rows keyless.
- Add default currency/account fields where still needed.
- Add parent category support where still needed.
- Decide whether Full tracking categories should use usage counts for sorting; Quick tracking already does.

## Notes For Future Category Panels

- Recent used categories are stored in `SharedPreferences` through `RecentCategoriesPanel`; the list is a left-to-right queue where a repeated category moves to the first position.
- The recent panel is updated only when a regular income/spending payment successfully increments `usage_count`; transfers and transfer fees stay out.
- Categories panel order is stored in `SharedPreferences` through `CategoriesPanelsOrder`; when a panel is enabled in Settings, it moves below the other enabled panels.
- Frequently used categories reuse the recent panel style and derive their order from `usage_count`; parent categories stay hidden and only real categories are displayed.
