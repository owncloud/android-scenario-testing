## Why

On oCIS (spaces-enabled) accounts the app uses the new NG sharing API to populate the Shares tab with resources shared with the signed-in user. This change adds E2E coverage for that feature: the tab lists every incoming share, each entry carries the sharing context the NG API provides (sharer name, file size, no role badge), and the sharing panel for a received share exposes only the permalink action.

## What Changes

- Three new Gherkin scenarios added to the existing `sharingng.feature` under a new `@sharedwithmeng` Rule.
- New step definitions added to the existing `ShareNGSteps.java`, backed by new methods in `ShareNGTasks.java`, `ShareNGAssertions.java`, and `ShareNGPage.java` (or whichever NG page class owns the sharing panel).

### Scenarios

- **Scenario 1 – shared resource appears with metadata in the Shares tab**: Bob shares a file with Alice as Viewer. Alice taps the Shares tab; the file is listed with the sharer's display name, file size, and no role badge. Entry metadata is asserted with a single DataTable step covering all three fields.
- **Scenario 2 – FAB visibility inside a shared folder depends on permission** (Scenario Outline): Bob shares a folder with Alice as Viewer and as Editor. Alice browses in; the upload FAB is hidden for Viewer and shown for Editor. After navigating back the entry is still listed in both cases.
- **Scenario 3 – Viewer-shared folder can be set offline and shows only the permalink**: From the Shares tab Alice marks the folder available offline and opens its sharing panel; the visible/hidden state of all three sections (permalink, Share with people, Public links) is asserted with a single DataTable step.

## Capabilities

### New Capabilities

- `sharing/shared-with-me-list-ng`: Specifies the behaviour of the Shares tab on oCIS (spaces-enabled) accounts — loading, list-entry metadata display, and the restricted sharing panel for received shares.

### Modified Capabilities

_(none)_

## Impact

- `src/test/resources/io/cucumber/sharingng.feature` — three new scenarios appended.
- `src/test/java/e2e/steps/ShareNGSteps.java` — new step definitions for Shares-tab navigation, FAB visibility (`shown`/`hidden` parameter), list-entry assertion (DataTable), and sharing-panel sections assertion (DataTable).
- `src/test/java/e2e/tasks/ShareNGTasks.java` — new task methods (tap Shares tab, navigate back).
- `src/test/java/e2e/assertions/ShareNGAssertions.java` — new assertion methods (list entry fields map, FAB visibility, sharing-panel sections map).
- **New** `src/test/java/e2e/pages/SharedWithMeNGPage.java` — page object for the Shared with me tab (distinct from the NG sharing panel).
- `src/test/java/e2e/pages/ShareNGPage.java` — extended with sharing-panel section finders (`members_section`, `public_links_section`).
- `src/test/java/e2e/pages/FileListPage.java` — extended with `isFabDisplayed()`.
- `src/test/java/e2e/world/World.java` — new `sharedWithMeNGPage()` accessor.
- oCIS backend only; scenarios run under the existing `@nooc10` feature tag in `sharingng.feature`.
- All UI element locators are resolved: `nav_shared_by_link_files` (bottom-nav Shares tab), `shared_with_me_line` (sharer label), `file_list_size` (entry size), `members_section` ("Share with people"), `public_links_section` ("Public links").
