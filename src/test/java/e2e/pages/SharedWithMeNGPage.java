/**
 * ownCloud Android Scenario Tests
 *
 * @author Jesús Recio Rincón (@jesmrec)
 */

package e2e.pages;

import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.function.Function;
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
    private static final String RECYCLER_VIEW_ID = "com.owncloud.android:id/recyclerView_main_file_list";

    public SharedWithMeNGPage(AndroidDriver driver) {
        super(driver);
    }

    public void waitForSharesListLoaded() {
        Log.log(Level.FINE, "Wait for shares list to be loaded");
        waitById(WAIT_TIME, RECYCLER_VIEW_ID);
    }

    public void navigateBack() {
        Log.log(Level.FINE, "Press Android back button");
        driver.navigate().back();
    }

    public boolean isItemListedInSharedWithMe(String itemName) {
        Log.log(Level.FINE, "Check item listed in Shared with me: " + itemName);
        return findInSharedList(itemName, item -> true, false);
    }

    public String getSharedByText(String itemName) {
        Log.log(Level.FINE, "Get shared-by text for: " + itemName);
        return findInSharedList(itemName, item -> {
            List<WebElement> lines = item.findElements(AppiumBy.id(SHARED_WITH_ME_LINE_ID));
            return lines.isEmpty() ? null : lines.get(0).getText();
        }, null);
    }

    public boolean isSizeDisplayedForItem(String itemName) {
        Log.log(Level.FINE, "Check size displayed for: " + itemName);
        return findInSharedList(itemName, item -> {
            List<WebElement> sizes = item.findElements(AppiumBy.id(FILE_LIST_SIZE_ID));
            return !sizes.isEmpty() && sizes.get(0).isDisplayed();
        }, false);
    }

    public boolean isRoleDisplayedInRow(String itemName) {
        Log.log(Level.FINE, "Check role displayed for: " + itemName);
        return findInSharedList(itemName,
                item -> !item.findElements(AppiumBy.id(MEMBER_ROLE_ID)).isEmpty(), false);
    }

    // Keep find + child lookup in the same loop iteration so the WebElement never
    // escapes the try block. Returning a cached WebElement and reading its children
    // later causes StaleElementReferenceException when the list refreshes between
    // the two calls.
    private <T> T findInSharedList(String itemName, Function<WebElement, T> extractor, T defaultValue) {
        for (WebElement item : waitForListById(WAIT_TIME, FILE_LIST_ITEM_ID)) {
            try {
                List<WebElement> names = item.findElements(AppiumBy.id(FILE_LIST_NAME_ID));
                if (!names.isEmpty() && names.get(0).getText().equals(itemName)) {
                    return extractor.apply(item);
                }
            } catch (StaleElementReferenceException ignored) {}
        }
        return defaultValue;
    }
}
