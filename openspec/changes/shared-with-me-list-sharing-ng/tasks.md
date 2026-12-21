## Adapted Scenarios

> These are the agreed Gherkin scenarios in final project format. The apply phase copies them verbatim into the new feature file.
>
> Predefined users: **Alice** (primary actor), **Bob**, **Charles**.

These three scenarios are appended to the existing `src/test/resources/io/cucumber/sharingng.feature` (which already provides the `@sharingng @nooc10` feature tag and the `Background: Given user Alice is logged`).

```gherkin
  @sharedwithmelistng
  Scenario: User sees who shared each resource in the Shares tab
    Given the following items have been created in Bob account
      | type | name            |
      | file | listshares1.txt |
    And Bob has shared file listshares1.txt with Alice with
      | permission | Viewer |
    When Alice taps the Shares tab
    Then listshares1.txt should be listed in the Shared with me list
    And the entry listshares1.txt should be displayed with the following fields
      | shared by | Bob   |
      | size      | shown |
      | role      | none  |

  @sharedwithmefabng
  Scenario Outline: FAB visibility inside a shared folder depends on permission
    Given the following items have been created in Bob account
      | type   | name        |
      | folder | listshares2 |
    And Bob has shared folder listshares2 with Alice with
      | permission | <permission> |
    When Alice taps the Shares tab
    And Alice browses into listshares2
    Then folder listshares2 is opened in the app
    And the upload FAB is <fab>
    When Alice navigates back
    Then listshares2 should be listed in the Shared with me list

    Examples:
      | permission | fab    |
      | Viewer     | hidden |
      | Editor     | shown  |

  @sharedwithmeopsng
  Scenario: Viewer-shared folder can be set offline and shows only the permalink
    Given the following items have been created in Bob account
      | type   | name        |
      | folder | listshares2 |
    And Bob has shared folder listshares2 with Alice with
      | permission | Viewer |
    When Alice taps the Shares tab
    And Alice selects to set as av.offline the item listshares2
    Then Alice should see folder listshares2 as av.offline
    When Alice selects to share the folder listshares2
    Then the sharing panel shows the following sections
      | permalink         | shown  |
      | Share with people | hidden |
      | Public links      | hidden |
```

---

## Step Reuse Table

| Source.md phrasing | Decision | Existing step (file:line) | Notes |
|---|---|---|---|
| `user "Bob" has shared the file/folder with user "Alice"` | **REUSED** | `{word} has shared {itemtype} {word} with {word} with` — ShareNGSteps.java:26 | Requires DataTable; use `permission: Viewer` |
| `user "Alice" has logged in to the Android client on a spaces-enabled account` | **REUSED** | `user {word} is logged` — LoginSteps.java:23 | oCIS is spaces-enabled by default; qualifier is implicit |
| `user "Alice" has not opened the "Shares" tab before` | **DROPPED** — implementation detail; the behavioral test only requires that an incoming share is present | — | Not included in the adapted scenarios |
| `user "Alice" taps the "Shares" tab` | **NEW STEP** — `Alice taps the Shares tab` | — | Locator: `nav_shared_by_link_files` (item) — `bottom_navbar_menu.xml` |
| `the resource "listshares1.txt" should be listed in the "Shared with me" list` | **NEW STEP** — `{word} should be listed in the Shared with me list` | — | `shares_coordinator_layout` (CoordinatorLayout) — `shares_fragment.xml`; list items use `file_list_item.xml` |
| `the entry should display sharer name, size, no role` | **NEW STEP** — `the entry {word} should be displayed with the following fields` | — | Single DataTable step (map). Keys: `shared by` → `shared_with_me_line` (TextView, `file_list_item.xml`); `size` → `file_list_size` (TextView, `file_list_item.xml`); `role: none` → assert no role-like element visible in the entry |
| `user "Alice" taps the folder "listshares2"` | **REUSED** | `Alice browses into {word}` — FileListSteps.java:162 | Standard folder navigation step |
| `the contents of the folder "listshares2" should be listed` | **REUSED** | `{itemtype} {word} is opened in the app` — FileListSteps.java:382 | Used as `folder listshares2 is opened in the app` |
| `the upload FAB should not be visible (Viewer) / should be visible (Editor)` | **NEW STEP** — `the upload FAB is {word}` | — | Locator: `fab_main` (FloatingActionsMenu) — `file_list.xml`. Values: `shown` / `hidden`. No existing FAB visibility step found. |
| `user "Alice" navigates back` | **NEW STEP** — `Alice navigates back` | — | Simple Android back-button press; no existing equivalent |
| `user "Alice" sets the resource "listshares2" as available offline` | **REUSED** | `Alice selects to set as av.offline the item {word}` — FileListSteps.java:78 | Context-menu action from the Shared-with-me list |
| `the resource "listshares2" should display the available offline indicator` | **REUSED** | `Alice should{typePosNeg} see {itemtype} {word} as av.offline` — FileListSteps.java:326 | Used as `Alice should see folder listshares2 as av.offline` (positive form) |
| `user "Alice" opens the sharing panel for the resource "listshares2"` | **REUSED** | `Alice selects to {word} the {itemtype} {word}` — FileListSteps.java:90 | Used as `Alice selects to share the folder listshares2`; see mismatch trap in `steps_rules.md` |
| `permalink shown, Share with people and Public links not shown` | **NEW STEP** — `the sharing panel shows the following sections` | — | Single DataTable step (map). Keys: `permalink` → assert permalink button displayed; `Share with people` → `members_section` (LinearLayout, `members_fragment.xml`); `Public links` → `public_links_section` (LinearLayout, `members_fragment.xml`). Values: `shown` / `hidden` |

---

## 1. Locator Resolution

- [x] 1.1 Shares-tab bottom-nav item: `nav_shared_by_link_files` (item) — `bottom_navbar_menu.xml`. Confirmed present in dictionary.

## 2. Page Object

- [x] 2.1 **`SharedWithMeNGPage` (new class)**: `waitForSharesListLoaded()` waits for `shares_coordinator_layout`. Nav tap reuses `FileListPage.openLinkShortcut()` (already uses `nav_shared_by_link_files`).
- [x] 2.2 **`SharedWithMeNGPage`**: `isItemListedInSharedWithMe()`, `getSharedByText()` (`shared_with_me_line`), `isSizeDisplayedForItem()` (`file_list_size`), `isRoleDisplayedInRow()` (checks `member_role` absence).
- [x] 2.3 **`FileListPage`**: `isFabDisplayed()` — reuses existing `FAB_EXPAND_MENU_BUTTON_ID` constant.
- [x] 2.4 **`ShareNGPage`**: `isMembersSectionDisplayed()` (`members_section`), `isPublicLinksSectionDisplayed()` (`public_links_section`) — sharing panel only, not the list view.

## 3. Task Class

- [ ] 3.1 Add `tapSharesTab()` to `ShareNGTasks.java`: calls `world.fileListPage().openLinkShortcut()` then `world.sharedWithMeNGPage().waitForSharesListLoaded()`.
- [ ] 3.2 Add `navigateBack()` to `ShareNGTasks.java`: presses the Android back button (use `driver.navigate().back()` or the equivalent Appium call).

## 4. Assertion Class

- [ ] 4.1 Add `assertItemListedInSharedWithMe(String itemName)` to `ShareNGAssertions.java` — delegates to `world.sharedWithMeNGPage().isItemListedInSharedWithMe()`.
- [ ] 4.2 Add `assertEntryFields(String itemName, Map<String,String> fields)` to `ShareNGAssertions.java`. Dispatches on keys: `shared by` → `world.sharedWithMeNGPage().getSharedByText()`; `size: shown` → `world.sharedWithMeNGPage().isSizeDisplayedForItem()`; `role: none` → `!world.sharedWithMeNGPage().isRoleDisplayedInRow()`.
- [ ] 4.3 Add `assertUploadFabVisibility(String state)` to `ShareNGAssertions.java` — delegates to `world.fileListPage().isFabDisplayed()`; `shown` expects true, `hidden` expects false.
- [ ] 4.4 Add `assertSharingPanelSections(Map<String,String> sections)` to `ShareNGAssertions.java`. Dispatches on keys: `permalink` → `world.shareNGPage().isPermalinkButtonDisplayed()`; `Share with people` → `world.shareNGPage().isMembersSectionDisplayed()`; `Public links` → `world.shareNGPage().isPublicLinksSectionDisplayed()`. Values `shown`/`hidden` drive the boolean expectation.

## 5. Step Definitions

- [ ] 5.1 Add the `@When` step `Alice taps the Shares tab` to `ShareNGSteps.java` — calls `world.shareNGTasks().tapSharesTab()`.
- [ ] 5.2 Add the `@When` step `Alice navigates back` to `ShareNGSteps.java` — calls `world.shareNGTasks().navigateBack()`.
- [ ] 5.3 Add the `@Then` step `{word} should be listed in the Shared with me list` to `ShareNGSteps.java` — delegates to `shareNGAssertions().assertItemListedInSharedWithMe(itemName)`.
- [ ] 5.4 Add the `@Then` step `the entry {word} should be displayed with the following fields` to `ShareNGSteps.java` — accepts a DataTable, calls `shareNGAssertions().assertEntryFields(itemName, table.asMap(...))`.
- [ ] 5.5 Add the `@Then` step `the upload FAB is {word}` to `ShareNGSteps.java` — calls `shareNGAssertions().assertUploadFabVisibility(state)`. Values: `shown` / `hidden`.
- [ ] 5.6 Add the `@Then` step `the sharing panel shows the following sections` to `ShareNGSteps.java` — accepts a DataTable, calls `shareNGAssertions().assertSharingPanelSections(table.asMap(...))`.

## 6. Feature File

- [ ] 6.1 Append the three scenarios from the **Adapted Scenarios** section above to `src/test/resources/io/cucumber/sharingng.feature`.

## 7. steps_rules.md Update

- [ ] 7.1 Add a row to the **Navigation verbs** table in `openspec/steps_rules.md` for `Alice taps the Shares tab` (bottom-nav tab tap, locator `nav_shared_by_link_files`).
- [ ] 7.2 Add a row for `Alice navigates back` (back-button press).
- [ ] 7.3 Add a row to the **Common mismatch traps** table: `Alice opens the Shares tab` → `Alice taps the Shares tab`.

## 8. Compilation Check

- [ ] 8.1 Run `./gradlew clean compileJava compileTestJava` and confirm no errors. Backend: oCIS.
