## Purpose

Specifies the behaviour of the "Shared with me" list in the Shares tab on oCIS (spaces-enabled) accounts — entry-level metadata display via the NG sharing API, and the restricted sharing panel shown for resources the user received but did not originate.

## ADDED Requirements

### Requirement: Shared resources are listed in the Shares tab

On an oCIS backend, when a user opens the Shares tab, the app SHALL load and display each resource that has been shared with that user via the NG sharing API.

#### Scenario: Shared file is listed in the Shares tab

- **GIVEN** another user has shared a file with Alice on an oCIS account
- **WHEN** Alice opens the Shares tab
- **THEN** the shared file SHALL be listed in the "Shared with me" list

### Requirement: Each shared-resource entry displays the sharer's display name

For every resource listed in the "Shared with me" list, the app SHALL display the display name of the user who shared it, formatted as "Shared by <display-name>".

#### Scenario: Entry shows "Shared by <name>" label

- **WHEN** a file shared by Mark is listed in the "Shared with me" list
- **THEN** the entry SHALL display a "Shared by Mark" label

### Requirement: Each shared-resource entry displays the resource size

For every resource listed in the "Shared with me" list, the app SHALL display the resource's size.

#### Scenario: Entry shows file size

- **WHEN** a file is listed in the "Shared with me" list
- **THEN** the entry SHALL display the file's size

### Requirement: Shared-resource entries do not display role information

For resources listed in the "Shared with me" list, the app SHALL NOT display a role badge or any role text on the list entry. Role information is not meaningful for a resource the user received.

#### Scenario: Entry has no role badge

- **WHEN** a received file is listed in the "Shared with me" list
- **THEN** the entry SHALL NOT display any role information

### Requirement: User can browse into a shared folder and navigate back

A shared folder listed in the "Shared with me" list SHALL be browsable. After entering the folder and navigating back, the entry SHALL remain in the list.

#### Scenario: Browse into shared folder and navigate back to list

- **GIVEN** a folder shared with Alice is listed in the "Shared with me" list
- **WHEN** Alice taps the folder to browse its contents
- **THEN** the folder contents SHALL be listed
- **WHEN** Alice navigates back
- **THEN** the shared folder SHALL still be listed in the "Shared with me" list

### Requirement: User can mark a shared resource as available offline

A resource listed in the "Shared with me" list SHALL support the available-offline action. After the action is applied, the entry SHALL show the available-offline indicator.

#### Scenario: Shared folder marked as available offline

- **GIVEN** a shared folder is listed in the "Shared with me" list
- **WHEN** Alice sets the folder as available offline
- **THEN** the folder entry SHALL display the available-offline indicator

### Requirement: Sharing panel for a received share shows only the permalink

When the user opens the sharing panel for a resource in the "Shared with me" list, the app SHALL display the permalink button. The "Share with people" section and the "Public links" section SHALL NOT be displayed, because the user is a recipient — not an owner — of the share.

#### Scenario: Sharing panel shows permalink only

- **GIVEN** a shared folder is listed in the "Shared with me" list
- **WHEN** Alice opens the sharing panel for the folder
- **THEN** the permalink button SHALL be displayed
- **AND** the "Share with people" section SHALL NOT be displayed
- **AND** the "Public links" section SHALL NOT be displayed
