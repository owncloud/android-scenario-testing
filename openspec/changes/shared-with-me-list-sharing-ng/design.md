## Context

See proposal.md – Why for motivation.

The existing test infrastructure covers NG sharing from the owner's perspective (`ShareNGSteps`, `ShareNGTasks`, `ShareNGAssertions`) and the classic oC10 Shares list (`SharesSteps`). There is no coverage for the spaces-enabled "Shared with me" list view populated via the NG API: navigating to the Shares tab, asserting per-entry metadata (sharer name, size, no role badge), or asserting that sharing-panel sections are absent for received shares.

The oCIS Shares tab is a distinct screen from the NG sharing panel. It is reached via a bottom-navigation tap rather than a context-menu action on a file, and its entries carry metadata not shown elsewhere (sharer display name, resource size, explicit absence of role badge).

All UI element locators for the new Shares-tab views are present: `nav_shared_by_link_files` (Shares-tab bottom-nav item), `shared_with_me_line`, `file_list_size`, `members_section`, `public_links_section`.

## Goals / Non-Goals

**Goals:**
- Three new Gherkin scenarios covering the Shares-tab NG listing feature, the Viewer FAB restriction, and the restricted sharing panel.
- New methods added to the existing NG step, task, assertion, and page classes.
- Reuse of existing steps wherever a semantically equivalent step already exists.

**Non-Goals:**
- Testing the sharing panel's add/remove collaborator flows — covered by `ShareNGSteps`.
- oC10 compatibility — the oC10 "Shares" section uses a different model; it is covered by the existing `SharesSteps`.
- Testing the "available offline" sync behaviour — this change asserts the indicator only, not download completion.

## Decisions

### Extend existing `ShareNGSteps.java` (and backing classes)

New steps are added to `ShareNGSteps.java` rather than a new file. Rationale: the new scenarios live in `sharingng.feature` and cover the same NG sharing domain. All backing methods go into the existing `ShareNGTasks`, `ShareNGAssertions`, and the relevant NG page class — keeping the NG sharing feature consolidated in one set of classes.

### Reuse of existing steps

The following existing steps are reused without modification:

| Step | Source |
|------|--------|
| `{word} has shared {itemtype} {word} with {word} with` | `ShareNGSteps` — precondition |
| `user {word} is logged` | `LoginSteps` — login precondition |
| `Alice browses into {word}` | `FileListSteps` — folder navigation |
| `Alice selects to set as av.offline the item {word}` | `FileListSteps` — available-offline action |
| `Alice should{typePosNeg} see {word} as av.offline` | `FileListSteps` — available-offline assertion |
| `Alice selects to share the {itemtype} {word}` | `FileListSteps` (context-menu) — open sharing panel |
| `{itemtype} {word} is opened in the app` | `FileListSteps` — folder opened assertion |

### New steps required

The following steps have no existing equivalent and must be added to `ShareNGSteps.java`:

- `Alice taps the Shares tab` — taps `nav_shared_by_link_files` bottom-nav item
- `{word} should be listed in the Shared with me list` — asserts item present in list
- `the entry {word} should be displayed with the following fields` — DataTable (map) asserting sharer name, size visibility, and role absence in one step
- `the upload FAB is {word}` — asserts `fab_main` (FloatingActionsMenu) visible or hidden; parametrized so a Scenario Outline covers both Viewer (hidden) and Editor (shown) with one step definition
- `Alice navigates back` — presses Android back button
- `the sharing panel shows the following sections` — DataTable (map) asserting `shown`/`hidden` for `permalink`, `Share with people`, and `Public links` in one step

### Existing classes extended

- `steps/ShareNGSteps.java` — new step definitions for Shares-tab navigation and list-entry assertions
- `tasks/ShareNGTasks.java` — new task methods (tap Shares tab, navigate back)
- `assertions/ShareNGAssertions.java` — new assertion methods (list entry metadata, sharing-panel section visibility)
- **New** `pages/SharedWithMeNGPage.java` — page object for the Shared with me tab view (list container wait, item lookup, sharer text, size, role)
- `pages/ShareNGPage.java` — extended with `isMembersSectionDisplayed()` and `isPublicLinksSectionDisplayed()` for the sharing panel; list-related finders live in `SharedWithMeNGPage` instead
- `pages/FileListPage.java` — extended with `isFabDisplayed()` for FAB visibility assertion
- `world/World.java` — new `sharedWithMeNGPage()` lazy accessor
- Preconditions, feature file, and all other existing classes are unchanged.

## Risks / Trade-offs

- **Timing sensitivity on list load**: The Shares tab triggers a NG API request on navigation. Entries may not appear immediately. → Mitigation: use an explicit `WebDriverWait` with the standard `WAIT_TIME = 7 s` constant in the page finder.
- **Locators resolved**: All required locators are confirmed in `ui_elements_dictionary.md` (`nav_shared_by_link_files`, `shared_with_me_line`, `file_list_size`, `members_section`, `public_links_section`). No unresolved locators remain.
- **Scenario split and Outline**: The original single "operations" scenario has been split into two. The FAB-visibility scenario (scenario 2) becomes a Scenario Outline covering Viewer (FAB hidden) and Editor (FAB shown) with the same step sequence — the only variation is the `permission` / `fab` columns in the Examples table. The av.offline + sharing panel flow remains a plain scenario (scenario 3).
