@sharingng @nooc10
Feature: Sharing NG

  As a user
  I want to share my files and folders with other users via Sharing NG
  So that they can access my content with the appropriate permissions

  Background: User is logged in
    Given user Alice is logged

  @addshareng
  Rule: Add a share

    @smoke
    Scenario Outline: Share a file with a user and permission
      Given the following items have been created in Alice account
        | type   | name   |
        | <type> | <item> |
      When Alice selects to share the file <item>
      And Alice adds <shareeType> <sharee> via Sharing NG with
        | permission      | <permission>     |
        | expirationDate  | <expirationDate> |
      Then <sharee> should be visible in Sharing NG with
        | permission      | <permission>     |
        | expirationDate  | <expirationDate> |
      And <shareeType> <sharee> should have access via NG to <item>

      Examples:
        | type   | item          | permission             | expirationDate  | sharee  | shareeType |
        | file   | ShareNG1.txt  | Can view               |                 | Bob     | user       |
        | file   | ShareNG2.txt  | Can edit               |  5              | Bob     | user       |
        | folder | ShareNG3      | Can edit with trashbin |  10             | Charles | user       |
        | folder | ShareNG4      | Can edit               |                 | test    | group      |

  @removeshareng
  Rule: Remove a share

    Scenario Outline: Remove an existing share
      Given the following items have been created in Alice account
        | type   | name   |
        | <type> | <item> |
      And Alice has shared <type> <item> with <sharee> with
        | permission      | <permission>   |
        | expirationDate  |                |
      When Alice selects to share the <type> <item>
      And Alice removes the share on <type> <item> for user <sharee>
      Then <sharee> should not be visible in Sharing NG
      And user <sharee> should not have access via NG to <item>

      Examples:
        | type | item          | permission | sharee |
        | file | ShareNG5.txt  | Can view   | Bob    |

  @editshareng
  Rule: Edit a share

    Scenario Outline: Edit an existing share
      Given the following items have been created in Alice account
        | type   | name   |
        | <type> | <item> |
      And Alice has shared <type> <item> with <sharee> with
        | permission      | <permission>     |
        | expirationDate  | <expirationDate> |
        | shareeType      | <shareeType>     |
      When Alice selects to share the <type> <item>
      And Alice edits the share on <type> <item> for user <sharee> with
        | permission      | <newPermission>     |
        | expirationDate  | <newExpirationDate> |
      Then <sharee> should be visible in Sharing NG with
        | permission      | <newPermission>     |
        | expirationDate  | <newExpirationDate> |
      And <shareeType> <sharee> should have access via NG to <item>

      Examples:
        | type   | item          | sharee | shareeType | permission             | expirationDate | newPermission          | newExpirationDate |
        | file   | ShareNG6.txt  | Bob    | user       | Can view               |                | Can edit               | 10                |
        | folder | ShareNG7      | Bob    | user       | Can edit               | 10             | Can edit with trashbin | 20                |
        | folder | ShareNG8      | test   | group      | Can edit with trashbin | 10             | Can view               |                   |
        | file   | ShareNG9.txt  | Bob    | user       | Can view               | 10             | Can edit               | 10                |
        | folder | ShareNG10     | Bob    | user       | Can edit               | 10             | Can edit               | 20                |

  @sharedwithmeng
  Rule: Shared with me list via NG

    @smoke
    Scenario Outline: User sees who shared each resource in the Shares tab
      Given the following items have been created in <sharer> account
        | type   | name   |
        | <type> | <item> |
      And <sharer> has shared <type> <item> with Alice with
        | permission | <permission> |
      When Alice taps the Shares tab
      Then <item> should be listed in the Shared with me list
      And the entry <item> should be displayed with the following fields
        | shared by | <sharer> |
        | size      | shown    |
        | role      | none     |

      Examples:
        | type | item            | sharer | permission |
        | file | listshares1.txt | Bob    | Viewer     |

    Scenario Outline: FAB visibility inside a shared folder depends on permission
      Given the following items have been created in Bob account
        | type   | name   |
        | folder | <item> |
      And Bob has shared folder <item> with Alice with
        | permission | <permission> |
      When Alice taps the Shares tab
      And Alice browses into <item>
      Then folder <item> is opened in the app
      And the upload FAB is <fab>
      When Alice navigates back
      Then <item> should be listed in the Shared with me list

      Examples:
        | item        | permission | fab    |
        | listshares2 | Viewer     | hidden |
        | listshares3 | Editor     | shown  |

    Scenario Outline: Viewer-shared folder can be set as available offline
      Given the following items have been created in Bob account
        | type   | name   |
        | <type> | <item> |
      And Bob has shared <type> <item> with Alice with
        | permission | <permission> |
      When Alice taps the Shares tab
      And Alice selects to set as av.offline the item <item>
      Then Alice should see the <type> <item> as av.offline

      Examples:
        | type   | item        | permission |
        | folder | listshares4 | Viewer     |

    Scenario Outline: Viewer-shared folder sharing panel shows only the permalink
      Given the following items have been created in Bob account
        | type   | name   |
        | <type> | <item> |
      And Bob has shared <type> <item> with Alice with
        | permission | <permission> |
      When Alice taps the Shares tab
      And Alice selects to share the <type> <item>
      Then the sharing panel shows the following sections
        | permalink         | shown  |
        | Share with people | hidden |
        | Public links      | hidden |

      Examples:
        | type   | item        | permission |
        | folder | listshares5 | Viewer     |
