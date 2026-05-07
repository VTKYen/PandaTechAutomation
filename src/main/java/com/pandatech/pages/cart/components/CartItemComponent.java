package com.pandatech.pages.cart.components;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Component Object dai dien 1 DONG SAN PHAM trong gio hang.
 *
 * Moi instance wrap 1 element <div class="css-1dtnjt5"> cu the.
 * Tat ca locator deu la TUONG DOI (relative to rootElement),
 * dam bao moi thao tac chi anh huong dung dong SP nay.
 *
 * Su dung:
 *   CartItemComponent item = shop.getItem(0);
 *   item.increaseQuantity().getQuantity();
 */
public class CartItemComponent {

    private final WebDriver driver;
    private final WebElement root;  // div.css-1dtnjt5

    // --- Locators tuong doi ---
    private static final By CHECKBOX        = By.cssSelector("div.css-16xnzvh input[type='checkbox']");
    private static final By PRODUCT_NAME    = By.cssSelector("span.css-srdwwe");
    private static final By COLOR_TEXT      = By.cssSelector("p.css-18yn506");
    private static final By SIZE_TEXT       = By.cssSelector("p.css-1s1e2oy");
    private static final By BTN_DECREASE    = By.cssSelector("button.css-wro088");
    private static final By BTN_INCREASE    = By.cssSelector("button.css-1wqzgkn");
    private static final By INPUT_QTY       = By.cssSelector("input[name^='quantityOrder-']");
    private static final By UNIT_PRICE_VND  = By.cssSelector("div.css-16xusjh p");
    private static final By TOTAL_PRICE_VND = By.cssSelector("div.css-r8u7pm p");
    private static final By NOTE_TEXTAREA   = By.cssSelector("div.css-wfg5x textarea:not([aria-hidden='true'])");
    private static final By NOTE_COUNTER    = By.cssSelector("div.css-wfg5x p.MuiFormHelperText-root");
    private static final By BTN_DELETE      = By.cssSelector("div.css-yd8sa2 button:last-of-type");

    public CartItemComponent(WebDriver driver, WebElement root) {
        this.driver = driver;
        this.root   = root;
    }

    // ===================== GET DU LIEU =====================

    public String getProductName() {
        try { return root.findElement(PRODUCT_NAME).getText().trim(); }
        catch (Exception e) { return ""; }
    }

    public String getColor() {
        try { return root.findElement(COLOR_TEXT).getText().trim(); }
        catch (Exception e) { return "N/A"; }
    }

    public String getSize() {
        try { return root.findElement(SIZE_TEXT).getText().trim(); }
        catch (Exception e) { return "N/A"; }
    }

    /** Lay so luong hien tai tu input. */
    public int getQuantity() {
        try {
            String val = root.findElement(INPUT_QTY).getAttribute("value");
            return Integer.parseInt(val.trim());
        } catch (Exception e) { return 0; }
    }

    /** Lay don gia VND (da boc text). */
    public String getUnitPriceVNDText() {
        try { return root.findElement(UNIT_PRICE_VND).getText().trim(); }
        catch (Exception e) { return "0 VND"; }
    }

    /** Lay thanh tien VND (da boc text). */
    public String getTotalPriceVNDText() {
        try { return root.findElement(TOTAL_PRICE_VND).getText().trim(); }
        catch (Exception e) { return "0 VND"; }
    }

    /**
     * Parse so long tu chuoi "3.935.225 VND" -> 3935225.
     * VND dung dau cham (.) lam phan cach hang nghin.
     */
    public long getUnitPriceVND() {
        return parseVnd(getUnitPriceVNDText());
    }

    public long getTotalPriceVND() {
        return parseVnd(getTotalPriceVNDText());
    }

    /** Kiem tra SP co dang duoc check khong. */
    public boolean isChecked() {
        return root.findElement(CHECKBOX).isSelected();
    }

    /** Lay noi dung ghi chu hien tai. */
    public String getNote() {
        try { return root.findElement(NOTE_TEXTAREA).getAttribute("value"); }
        catch (Exception e) { return ""; }
    }

    /** Lay text counter ghi chu (vi du "26/200"). */
    public String getNoteCounter() {
        try { return root.findElement(NOTE_COUNTER).getText().trim(); }
        catch (Exception e) { return ""; }
    }

    /** Kiem tra nut giam co bi disabled khong. */
    public boolean isDecreaseButtonEnabled() {
        WebElement btn = root.findElement(BTN_DECREASE);
        return btn.isEnabled() && !btn.getAttribute("class").contains("Mui-disabled");
    }

    // ===================== HANH DONG =====================

    /** Tick chon SP (neu chua tick). */
    public CartItemComponent check() {
        if (!isChecked()) root.findElement(CHECKBOX).click();
        sleep(300);
        return this;
    }

    /** Bo tick SP (neu dang tick). */
    public CartItemComponent uncheck() {
        if (isChecked()) root.findElement(CHECKBOX).click();
        sleep(300);
        return this;
    }

    /** Click nut + tang so luong 1 lan. */
    public CartItemComponent increaseQuantity() {
        root.findElement(BTN_INCREASE).click();
        sleep(500);
        return this;
    }

    /** Click nut + tang so luong N lan. */
    public CartItemComponent increaseQuantity(int times) {
        for (int i = 0; i < times; i++) increaseQuantity();
        return this;
    }

    /**
     * Click nut - giam so luong 1 lan.
     * Luu y: khi qty=1, click van duoc nhung qty khong giam xuong duoi 1.
     */
    public CartItemComponent decreaseQuantity() {
        root.findElement(BTN_DECREASE).click();
        sleep(500);
        return this;
    }

    /** Set so luong truc tiep qua input. */
    public CartItemComponent setQuantity(int qty) {
        WebElement input = root.findElement(INPUT_QTY);
        input.click();
        // Xoa gia tri cu bang triple-click + DELETE (an toan hon clear())
        input.sendKeys(Keys.CONTROL + "a");
        input.sendKeys(Keys.DELETE);
        input.sendKeys(String.valueOf(qty));
        input.sendKeys(Keys.TAB);  // Trigger blur de UI cap nhat
        sleep(600);
        return this;
    }

    /**
     * Click nut xoa SP. KHONG tu dong confirm dialog.
     * Test phai goi ConfirmDialogHelper.clickConfirm() rieng.
     */
    public CartItemComponent clickDelete() {
        root.findElement(BTN_DELETE).click();
        sleep(300);
        return this;
    }

    /** Nhap ghi chu Bao Den. */
    public CartItemComponent enterNote(String note) {
        WebElement ta = root.findElement(NOTE_TEXTAREA);
        ta.click();
        ta.sendKeys(Keys.CONTROL + "a");
        ta.sendKeys(Keys.DELETE);
        ta.sendKeys(note);
        return this;
    }

    /** Nhan Enter de luu ghi chu (theo placeholder "Nhan Enter de luu"). */
    public CartItemComponent saveNote() {
        root.findElement(NOTE_TEXTAREA).sendKeys(Keys.ENTER);
        sleep(300);
        return this;
    }

    // ===================== HELPER =====================

    private long parseVnd(String text) {
        if (text == null) return 0;
        try {
            return Long.parseLong(text.replace("VND","").replace(".","").trim());
        } catch (NumberFormatException e) { return 0; }
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }

    public WebElement getRootElement() { return root; }
}
