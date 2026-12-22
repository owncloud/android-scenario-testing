/**
 * ownCloud Android Scenario Tests
 *
 * @author Jesús Recio Rincón (@jesmrec)
 */

package e2e.pages;

import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.logging.Level;

import e2e.support.log.Log;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;

public class SharedWithMeNGPage extends CommonPage {

    private static final String FILE_LIST_ITEM_ID = "com.owncloud.android:id/file_list_constraint_layout";
    private static final String FILE_LIST_NAME_ID = "com.owncloud.android:id/Filename";
    private static final String SHARED_WITH_ME_LINE_ID = "com.owncloud.android:id/shared_with_me_line";
    private static final String FILE_LIST_SIZE_ID = "com.owncloud.android:id/file_list_size";
    private static final String MEMBER_ROLE_ID = "com.owncloud.android:id/member_role";
    private static final String SHARES_COORDINATOR_LAYOUT_ID = "com.owncloud.android:id/shares_coordinator_layout";

    public SharedWithMeNGPage(AndroidDriver driver) {
        super(driver);
    }

    public void waitForSharesListLoaded() {
        Log.log(Level.FINE, "Wait for shares list to be loaded");
        waitById(WAIT_TIME, SHARES_COORDINATOR_LAYOUT_ID);
    }

    public void navigateBack() {
        Log.log(Level.FINE, "Press Android back button");
        driver.navigate().back();
    }

    public boolean isItemListedInSharedWithMe(String itemName) {
        Log.log(Level.FINE, "Check item listed in Shared with me: " + itemName);
        return findItemInSharedListOrNull(itemName) != null;
    }

    public String getSharedByText(String itemName) {
        Log.log(Level.FINE, "Get shared-by text for: " + itemName);
        WebElement row = findItemInSharedListOrNull(itemName);
        if (row == null) return null;
        List<WebElement> elements = row.findElements(AppiumBy.id(SHARED_WITH_ME_LINE_ID));
        return elements.isEmpty() ? null : elements.get(0).getText();
    }

    public boolean isSizeDisplayedForItem(String itemName) {
        Log.log(Level.FINE, "Check size displayed for: " + itemName);
        WebElement row = findItemInSharedListOrNull(itemName);
        if (row == null) return false;
        List<WebElement> elements = row.findElements(AppiumBy.id(FILE_LIST_SIZE_ID));
        return !elements.isEmpty() && elements.get(0).isDisplayed();
    }

    public boolean isRoleDisplayedInRow(String itemName) {
        Log.log(Level.FINE, "Check role displayed for: " + itemName);
        WebElement row = findItemInSharedListOrNull(itemName);
        if (row == null) return false;
        return !row.findElements(AppiumBy.id(MEMBER_ROLE_ID)).isEmpty();
    }

    private WebElement findItemInSharedListOrNull(String itemName) {
        for (WebElement item : waitForListById(WAIT_TIME, FILE_LIST_ITEM_ID)) {
            List<WebElement> names = item.findElements(AppiumBy.id(FILE_LIST_NAME_ID));
            if (!names.isEmpty() && names.get(0).getText().equals(itemName)) {
                return item;
            }
        }
        return null;
    }
}
