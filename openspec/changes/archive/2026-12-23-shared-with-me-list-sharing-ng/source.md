# shared-with-me-list-sharing-ng

## Scenario 1: User sees who shared each resource in the Shares tab

Covers the core promise of the feature: the `Shares` tab carries the sharing context the plain WebDAV listing could not. The distinguishing precondition is that the account is spaces-enabled and has never cached the Shares jail root, which is exactly the case that previously showed a static empty placeholder. The user is expected to see the shared resource listed together with the name of the person who shared it.

```gherkin
  Given user "Mark" has shared the file "600_0985.JPG" with user "Alice"
  And user "Alice" has logged in to the Android client on a spaces-enabled account
  And user "Alice" has not opened the "Shares" tab before
  When user "Alice" taps the "Shares" tab
  Then the resource "600_0985.JPG" should be listed in the "Shared with me" list
  And the entry "600_0985.JPG" should display "Shared by Mark"
  And the entry "600_0985.JPG" should display its size
  And the entry "600_0985.JPG" should display no role information
```

## Scenario 2: Shared resource keeps its operations and offers only the permalink

Verifies that filtering the list did not cost the user any of the operations the previous listing supported, and that the share panel is trimmed to what actually applies to a resource shared with them. The distinguishing precondition is that the entry is a folder, so browsing, back navigation, available-offline and the share panel are all exercised on the same item. The folder must browse and sync normally while its share panel exposes the permalink alone.

```gherkin
  Given user "Mark" has shared the folder "Images" with user "Alice"
  And user "Alice" has logged in to the Android client on a spaces-enabled account
  When user "Alice" taps the "Shares" tab
  And user "Alice" taps the folder "Images"
  Then the contents of the folder "Images" should be listed
  When user "Alice" navigates back
  Then the resource "Images" should be listed in the "Shared with me" list
  When user "Alice" sets the resource "Images" as available offline
  Then the resource "Images" should display the available offline indicator
  When user "Alice" opens the sharing panel for the resource "Images"
  Then the permalink button should be displayed
  And the "Share with people" section should not be displayed
  And the "Public links" section should not be displayed
```