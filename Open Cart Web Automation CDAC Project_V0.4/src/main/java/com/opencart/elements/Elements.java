package com.opencart.elements;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.microsoft.playwright.Dialog;
import com.microsoft.playwright.FrameLocator;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.options.MouseButton;
import com.microsoft.playwright.options.SelectOption;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.opencart.exceptions.ElementActionException;

/**
 * Reusable Playwright actions with centralised logging and exception handling.
 * Every failed action throws {@link ElementActionException} with the original cause.
 * Entered values are never logged, so passwords do not leak into reports.
 */
public class Elements {

    private static final Logger LOGGER = Logger.getLogger(Elements.class.getName());

    private final Page page;

    public Elements(Page page) {
        this.page = Objects.requireNonNull(page, "page must not be null");
    }

    // ==================================================
    // EXCEPTION HANDLING CORE
    // ==================================================

    private void execute(String action, Object target, Runnable operation) {
        query(action, target, () -> {
            operation.run();
            return null;
        });
    }

    private <T> T query(String action, Object target, Supplier<T> operation) {
        if (target == null) {
            throw new ElementActionException("Cannot " + action + ": target is null");
        }
        try {
            LOGGER.fine(() -> "Performing '" + action + "' on " + target);
            return operation.get();
        } catch (TimeoutError e) {
            throw failure("Timed out trying to " + action + " on " + target, e);
        } catch (PlaywrightException e) {
            throw failure("Failed to " + action + " on " + target, e);
        }
    }

    private ElementActionException failure(String message, Throwable cause) {
        LOGGER.log(Level.SEVERE, message, cause);
        return new ElementActionException(message, cause);
    }

    // ==================================================
    // WAIT METHODS
    // ==================================================

    public void waitForVisible(Locator locator) {
        execute("wait for visible", locator, () -> locator.waitFor());
    }

    public void waitForHidden(Locator locator) {
        execute("wait for hidden", locator, () -> locator.waitFor(
                new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN)));
    }

    public void waitForAttached(Locator locator) {
        execute("wait for attached", locator, () -> locator.waitFor(
                new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED)));
    }

    // ==================================================
    // CLICK ACTIONS
    // ==================================================

    public void click(Locator locator) {
        execute("click", locator, () -> locator.click());
    }

    public void doubleClick(Locator locator) {
        execute("double click", locator, () -> locator.dblclick());
    }

    public void rightClick(Locator locator) {
        execute("right click", locator, () -> locator.click(
                new Locator.ClickOptions().setButton(MouseButton.RIGHT)));
    }

    // ==================================================
    // TEXT ACTIONS
    // ==================================================

    public void enterText(Locator locator, String value) {
        Objects.requireNonNull(value, "value must not be null");
        execute("enter text", locator, () -> locator.fill(value));
    }

    public void clear(Locator locator) {
        execute("clear", locator, () -> locator.clear());
    }

    public void clearAndEnter(Locator locator, String value) {
        enterText(locator, value);
    }

    public void pressEnter(Locator locator) {
        pressKey(locator, "Enter");
    }

    public void pressTab(Locator locator) {
        pressKey(locator, "Tab");
    }

    // ==================================================
    // GET TEXT / ATTRIBUTE
    // ==================================================

    public String getText(Locator locator) {
        return query("get text", locator, () -> locator.innerText());
    }

    public String getAttribute(Locator locator, String attribute) {
        return query("get attribute '" + attribute + "'", locator,
                () -> locator.getAttribute(attribute));
    }

    public String getValue(Locator locator) {
        return query("get input value", locator, () -> locator.inputValue());
    }

    // ==================================================
    // ELEMENT STATE
    // ==================================================

    public boolean isDisplayed(Locator locator) {
        return query("check visibility", locator, () -> locator.isVisible());
    }

    public boolean isEnabled(Locator locator) {
        return query("check enabled state", locator, () -> locator.isEnabled());
    }

    public boolean isSelected(Locator locator) {
        return query("check selected state", locator, () -> locator.isChecked());
    }

    // ==================================================
    // CHECKBOX / RADIO
    // ==================================================

    public void check(Locator locator) {
        execute("check", locator, () -> locator.check());
    }

    public void uncheck(Locator locator) {
        execute("uncheck", locator, () -> locator.uncheck());
    }

    public void selectRadio(Locator locator) {
        execute("select radio button", locator, () -> locator.check());
    }

    // ==================================================
    // DROPDOWN
    // ==================================================

    public void selectByText(Locator locator, String text) {
        execute("select option by text '" + text + "'", locator,
                () -> locator.selectOption(new SelectOption().setLabel(text)));
    }

    public void selectByValue(Locator locator, String value) {
        execute("select option by value '" + value + "'", locator,
                () -> locator.selectOption(value));
    }

    public void selectByIndex(Locator locator, int index) {
        requireNonNegative(index, "index");
        execute("select option by index " + index, locator,
                () -> locator.selectOption(new SelectOption().setIndex(index)));
    }

    public String getSelectedText(Locator locator) {
        return query("get selected option", locator,
                () -> locator.locator("option:checked").innerText());
    }

    public List<String> getDropdownOptions(Locator locator) {
        return query("get dropdown options", locator,
                () -> locator.locator("option").allInnerTexts());
    }

    // ==================================================
    // ELEMENT COLLECTION
    // ==================================================

    public List<Locator> getElements(Locator locator) {
        return query("get elements", locator, () -> locator.all());
    }

    public int getCount(Locator locator) {
        return query("count elements", locator, () -> locator.count());
    }

    // ==================================================
    // SCROLL
    // ==================================================

    public void scrollToElement(Locator locator) {
        execute("scroll to element", locator, () -> locator.scrollIntoViewIfNeeded());
    }

    public void scrollToTop() {
        execute("scroll to top", page,
                () -> page.evaluate("window.scrollTo(0, 0)"));
    }

    public void scrollToBottom() {
        execute("scroll to bottom", page,
                () -> page.evaluate("window.scrollTo(0, document.body.scrollHeight)"));
    }

    // ==================================================
    // JAVASCRIPT
    // ==================================================

    public void jsClick(Locator locator) {
        execute("JavaScript click", locator,
                () -> locator.evaluate("(element) => element.click()"));
    }

    public void jsEnterText(Locator locator, String value) {
        Objects.requireNonNull(value, "value must not be null");
        execute("JavaScript enter text", locator, () -> locator.evaluate(
                "(element, value) => { element.value = value; "
                + "element.dispatchEvent(new Event('input', {bubbles:true})); "
                + "element.dispatchEvent(new Event('change', {bubbles:true})); }",
                value));
    }

    // ==================================================
    // KEYBOARD ACTIONS
    // ==================================================

    public void pressKey(String key) {
        execute("press key '" + key + "'", page, () -> page.keyboard().press(key));
    }

    public void pressKey(Locator locator, String key) {
        execute("press key '" + key + "'", locator, () -> locator.press(key));
    }

    public void copy(Locator locator) {
        execute("copy", locator, () -> {
            locator.press("Control+A");
            locator.press("Control+C");
        });
    }

    public void paste(Locator locator) {
        execute("paste", locator, () -> locator.press("Control+V"));
    }

    // ==================================================
    // MOUSE ACTIONS
    // ==================================================

    public void hover(Locator locator) {
        execute("hover", locator, () -> locator.hover());
    }

    public void dragAndDrop(Locator source, Locator target) {
        Objects.requireNonNull(target, "target must not be null");
        execute("drag and drop to " + target, source, () -> source.dragTo(target));
    }

    // ==================================================
    // ALERT (call BEFORE the action that opens the dialog)
    // ==================================================

    public void acceptAlert() {
        execute("register alert accept", page, () -> page.onceDialog(Dialog::accept));
    }

    public void dismissAlert() {
        execute("register alert dismiss", page, () -> page.onceDialog(Dialog::dismiss));
    }

    // ==================================================
    // FRAME
    // ==================================================

    public FrameLocator switchToFrame(Locator locator) {
        return query("switch to frame", locator, () -> locator.contentFrame());
    }

    public FrameLocator switchToFrame(String frameSelector) {
        return query("switch to frame", frameSelector,
                () -> page.frameLocator(frameSelector));
    }

    // ==================================================
    // WINDOW / TAB
    // ==================================================

    public Page switchToNewWindow(Locator locator) {
        return query("open new window", locator,
                () -> page.waitForPopup(() -> locator.click()));
    }

    public void closeCurrentWindow() {
        execute("close window", page, () -> page.close());
    }

    // ==================================================
    // FILE UPLOAD
    // ==================================================

    public void uploadFile(Locator locator, String filePath) {
        Objects.requireNonNull(filePath, "filePath must not be null");
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            throw new ElementActionException(
                    "Upload file not found: " + path.toAbsolutePath());
        }
        execute("upload file " + path, locator, () -> locator.setInputFiles(path));
    }

    // ==================================================
    // TABLE (row and column are zero-based)
    // ==================================================

    public int getTableRowCount(Locator table) {
        return query("count table rows", table, () -> table.locator("tr").count());
    }

    public int getTableColumnCount(Locator table) {
        return query("count table columns", table,
                () -> table.locator("tr").first().locator("th, td").count());
    }

    public String getTableCellText(Locator table, int row, int column) {
        requireNonNegative(row, "row");
        requireNonNegative(column, "column");
        return query("get text of cell [" + row + "][" + column + "]", table,
                () -> table.locator("tr").nth(row)
                        .locator("th, td").nth(column)
                        .innerText());
    }

    // ==================================================
    // WAIT FOR TEXT
    // ==================================================

    /** Returns false only on timeout; any other failure is thrown. */
    public boolean waitForText(Locator locator, String text) {
        return query("wait for text '" + text + "'", locator, () -> {
            try {
                locator.getByText(text).waitFor(
                        new Locator.WaitForOptions()
                                .setState(WaitForSelectorState.VISIBLE));
                return true;
            } catch (TimeoutError e) {
                LOGGER.warning("Text '" + text + "' did not appear in " + locator);
                return false;
            }
        });
    }

    // ==================================================
    // VALIDATION
    // ==================================================

    private static void requireNonNegative(int number, String name) {
        if (number < 0) {
            throw new ElementActionException(name + " must be 0 or greater: " + number);
        }
    }
}
