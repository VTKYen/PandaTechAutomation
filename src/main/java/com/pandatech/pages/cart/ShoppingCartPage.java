package com.pandatech.pages.cart;

import com.pandatech.config.ConfigReader;
import com.pandatech.pages.cart.components.CartItemComponent;
import com.pandatech.pages.cart.components.CartShopComponent;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Page Object cho trang Gio hang (/shoppingcart/).
 *
 * Quan he giua cac class:
 *   ShoppingCartPage
 *     -> CartShopComponent  (1 shop)
 *          -> CartItemComponent  (1 SP trong shop)
 *
 * Trach nhiem cua class nay:
 *   - Navigate den trang gio hang
 *   - Lay danh sach cac CartShopComponent
 *   - Xu ly cac element cap trang (tieu de, tong tam tinh, footer)
 *   - Xu ly Toast thong bao
 *   - Kiem tra trang thai goi hang (empty / co hang)
 */
public class ShoppingCartPage {

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String baseUrl;

    // ===================== LOCATORS CAP TRANG =====================

    // Icon gio hang tren header (ShoppingCartOutlinedIcon)
    // Path SVG doc dao: "M15.55 13c.75 0 1.41-.41..." - dung data-testid
    private static final By HEADER_CART_ICON = By.cssSelector(
            "a[href='/shoppingcart/'] svg[data-testid='ShoppingCartOutlinedIcon']"
    );
    // Hoac click vao the <a> bao ngoai icon
    private static final By HEADER_CART_LINK = By.cssSelector("a[href='/shoppingcart/']");

    // Tieu de gio hang: "Gio hang cua ban ( X shop / Y san pham / Z link)"
    private static final By CART_TITLE = By.cssSelector("p.css-geuu0n");

    // Danh sach cac shop (moi shop la 1 MuiPaper)
    private static final By SHOP_CONTAINERS = By.cssSelector("div.MuiPaper-root.css-1me71jb");

    // Footer cuoi trang (chua checkbox "Chon tat ca", tong tam tinh, nut dat hang)
    private static final By FOOTER_BAR = By.cssSelector("div.MuiPaper-root.css-nj2de6");

    // Checkbox "Chon tat ca" trong footer
    private static final By CHECKBOX_SELECT_ALL = By.cssSelector("div.css-20tnkx input[type='checkbox']");

    // "Tong tam tinh" trong footer
    private static final By FOOTER_TOTAL = By.cssSelector("p.css-6jpc4j");

    // Nut "Dat hang ngay" CHINH trong footer (ngoai cung, khac voi nut cua tung shop)
    private static final By BTN_ORDER_NOW_FOOTER = By.cssSelector(
            "div.MuiPaper-root.css-nj2de6 button[type='button']:last-of-type"
    );

    // Nut "Chon phi dich vu va van chuyen"
    private static final By BTN_SELECT_SERVICE = By.cssSelector("button.css-gg49z5");

    // Empty cart: kiem tra bang CSS selector chinh xac
    // HTML: <div class="MuiBox-root css-1o0tv20"><div class="MuiBox-root css-79elbk">
    //           <p ...>Giỏ hàng trống</p></div><img alt="empty" .../></div>
    private static final By EMPTY_CART_CONTAINER = By.cssSelector(
            "div.MuiBox-root.css-1o0tv20"
    );
    private static final By EMPTY_CART_TEXT = By.xpath(
            "//*[contains(text(),'Gi\u1ecf h\u00e0ng tr\u1ed1ng')]"
    );

    // Toast container
    private static final By TOAST_CONTAINER = By.id("_rht_toaster");
    private static final By TOAST_MESSAGE   = By.cssSelector("#_rht_toaster div[role='status']");

    // Badge so luong tren icon gio hang header
    private static final By HEADER_CART_BADGE = By.cssSelector(
            "span.MuiBadge-root:has(a[href='/shoppingcart/']) span.MuiBadge-badge"
    );

    // Ty gia hien thi tren header
    private static final By HEADER_EXCHANGE_RATE = By.cssSelector("p.css-1jvvque");

    public ShoppingCartPage(WebDriver driver) {
        this.driver  = driver;
        this.wait    = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.baseUrl = ConfigReader.get("base.url");
    }

    // ===================== NAVIGATION =====================

    /**
     * Dieu huong truc tiep den trang gio hang bang URL.
     */
    public ShoppingCartPage navigateDirect() {
        driver.get(baseUrl + "shoppingcart/");
        waitForPageLoad();
        return this;
    }

    /**
     * Click icon gio hang tren header de dieu huong.
     * Test TC_CART_000: Kiem tra icon header -> dieu huong dung.
     */
    public ShoppingCartPage clickCartIconOnHeader() {
        WebElement link = wait.until(ExpectedConditions.elementToBeClickable(HEADER_CART_LINK));
        link.click();
        waitForPageLoad();
        return this;
    }

    /** Lay URL hien tai cua trang. */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /** Doi trang load xong (doi cho title hoac empty text xuat hien). */
    private void waitForPageLoad() {
        try {
            wait.until(driver -> {
                // Cho den khi co title gio hang HOAC empty cart text
                List<WebElement> titles = driver.findElements(CART_TITLE);
                List<WebElement> empty  = driver.findElements(EMPTY_CART_TEXT);
                return !titles.isEmpty() || !empty.isEmpty();
            });
        } catch (Exception ignored) {
            sleep(2000);  // Fallback cho truong hop load cham
        }
    }

    // ===================== DOC THONG TIN TRANG =====================

    /**
     * Lay tieu de day du (vi du: "Gio hang cua ban ( 3 shop / 13 san pham / 5 link)").
     */
    public String getCartTitle() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(CART_TITLE))
                    .getText().trim();
        } catch (Exception e) { return ""; }
    }

    /**
     * Lay so shop tu tieu de (parse "4 shop" -> 4).
     */
    public int getShopCountFromTitle() {
        return parseTitleNumber(getCartTitle(), "shop");
    }

    /**
     * Lay tong so luong SP tu tieu de (parse "565 san pham" -> 565).
     */
    public int getTotalQuantityFromTitle() {
        return parseTitleNumber(getCartTitle(), "s\u1ea3n ph\u1ea9m");
    }

    /**
     * Lay so link SP tu tieu de (parse "5 link" -> 5).
     */
    public int getLinkCountFromTitle() {
        return parseTitleNumber(getCartTitle(), "link");
    }

    /** Kiem tra gio hang dang trong (empty). */
    public boolean isCartEmpty() {
        // Uu tien check CSS container (nhanh hon xpath text search)
        if (!driver.findElements(EMPTY_CART_CONTAINER).isEmpty()) return true;
        return !driver.findElements(EMPTY_CART_TEXT).isEmpty();
    }

    /** Kiem tra gio hang co san pham. */
    public boolean hasItems() {
        return !driver.findElements(SHOP_CONTAINERS).isEmpty();
    }

    /** Lay tong tam tinh o footer. */
    public String getFooterTotalText() {
        try { return driver.findElement(FOOTER_TOTAL).getText().trim(); }
        catch (Exception e) { return "0 VND"; }
    }

    /** Lay gia tri tong tam tinh la so long. */
    public long getFooterTotal() {
        String text = getFooterTotalText();
        try {
            return Long.parseLong(text.replace("VND","").replace(".","").trim());
        } catch (NumberFormatException e) { return 0; }
    }

    /** Kiem tra nut "Dat hang ngay" o footer co bi disabled khong. */
    public boolean isOrderButtonDisabled() {
        WebElement btn = driver.findElement(BTN_ORDER_NOW_FOOTER);
        return btn.getAttribute("disabled") != null
                || btn.getAttribute("class").contains("Mui-disabled");
    }

    /** Kiem tra checkbox "Chon tat ca" co dang duoc check. */
    public boolean isSelectAllChecked() {
        return driver.findElement(CHECKBOX_SELECT_ALL).isSelected();
    }

    /** Lay ty gia hien thi o header (vi du "3.955 VND"). */
    public String getExchangeRateText() {
        try { return driver.findElement(HEADER_EXCHANGE_RATE).getText().trim(); }
        catch (Exception e) { return ""; }
    }

    /**
     * Parse ty gia tu chuoi "3.955 VND" -> 3955.
     */
    public long getExchangeRate() {
        String text = getExchangeRateText();
        try {
            return Long.parseLong(text.replace("VND","").replace(".","").trim());
        } catch (NumberFormatException e) { return 0; }
    }

    /** Lay so hien thi tren badge icon gio hang header. */
    public int getHeaderCartBadgeCount() {
        try {
            String text = driver.findElement(HEADER_CART_BADGE).getText().trim();
            if (text.contains("+")) return 99;
            return Integer.parseInt(text);
        } catch (Exception e) { return 0; }
    }

    // ===================== LAY SHOP COMPONENTS =====================

    /**
     * Lay tat ca CartShopComponent hien tai trong gio.
     */
    public List<CartShopComponent> getAllShops() {
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(SHOP_CONTAINERS));
        return driver.findElements(SHOP_CONTAINERS).stream()
                .map(el -> new CartShopComponent(driver, el))
                .collect(Collectors.toList());
    }

    /** Lay so shop hien tai trong DOM. */
    public int getShopCount() {
        return driver.findElements(SHOP_CONTAINERS).size();
    }

    /** Lay 1 shop theo index (0-based). */
    public CartShopComponent getShop(int index) {
        List<CartShopComponent> shops = getAllShops();
        if (index < 0 || index >= shops.size()) {
            throw new IndexOutOfBoundsException(
                    "Index " + index + " vuot qua tong so shop: " + shops.size()
            );
        }
        return shops.get(index);
    }

    /** Tim shop theo ten (contains, khong phan biet hoa thuong). */
    public CartShopComponent findShopByName(String nameKeyword) {
        return getAllShops().stream()
                .filter(s -> s.getShopName().toLowerCase()
                        .contains(nameKeyword.toLowerCase()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException(
                        "Khong tim thay shop ten '" + nameKeyword + "'"
                ));
    }

    /** Dem tong so SP (dong) trong tat ca cac shop. */
    public int getTotalItemCount() {
        return getAllShops().stream()
                .mapToInt(CartShopComponent::getItemCount)
                .sum();
    }

    // ===================== HANH DONG TOAN TRANG =====================

    /**
     * Click checkbox "Chon tat ca".
     */
    public ShoppingCartPage clickSelectAll() {
        driver.findElement(CHECKBOX_SELECT_ALL).click();
        sleep(400);
        return this;
    }

    /**
     * Click nut "Dat hang ngay" o footer.
     */
    public void clickOrderNow() {
        driver.findElement(BTN_ORDER_NOW_FOOTER).click();
        sleep(500);
    }

    /**
     * Click nut "Chon phi dich vu va van chuyen".
     */
    public void clickSelectServiceAndShipping() {
        driver.findElement(BTN_SELECT_SERVICE).click();
        sleep(500);
    }

    // ===================== TOAST =====================

    /**
     * Doi toast xuat hien va lay text.
     * @return text cua toast, hoac "" neu het thoi gian cho
     */
    public String waitForToastMessage() {
        try {
            WebElement toast = new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(TOAST_MESSAGE));
            return toast.getText().trim();
        } catch (Exception e) { return ""; }
    }

    /** Kiem tra toast co hien thi voi text cu the. */
    public boolean isToastVisible(String expectedText) {
        return waitForToastMessage().contains(expectedText);
    }

    /** Doi toast bien mat (phai goi truoc khi test tiep). */
    public void waitForToastDisappear() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(8))
                    .until(ExpectedConditions.invisibilityOfElementLocated(TOAST_MESSAGE));
        } catch (Exception ignored) {}
    }

    // ===================== UTILITY =====================

    /**
     * Reload trang gio hang de kiem tra du lieu persist.
     */
    public ShoppingCartPage reload() {
        driver.navigate().refresh();
        waitForPageLoad();
        return this;
    }

    /**
     * Xoa toan bo gio hang (dung cho cleanup sau test).
     * Lap: click xoa shop dau tien -> confirm -> lap lai den khi het shop.
     * Goi method nay o @AfterClass de dam bao sach sau moi lan test.
     */
    public void clearAllCart(com.pandatech.utils.ConfirmDialogHelper confirmHelper) {
        int maxRetry = 30;  // Tranh infinite loop
        int retry = 0;
        while (getShopCount() > 0 && retry < maxRetry) {
            try {
                getShop(0).clickDeleteShop();
                confirmHelper.clickConfirm();
                waitForToastDisappear();
                sleep(500);
                retry++;
            } catch (Exception e) {
                break;
            }
        }
    }

    /**
     * Scroll xuong cuoi trang (de hien footer).
     */
    public void scrollToFooter() {
        ((JavascriptExecutor) driver).executeScript(
                "window.scrollTo(0, document.body.scrollHeight)"
        );
        sleep(300);
    }

    /**
     * Parse so tu chuoi tieu de.
     * Vi du: parseTitleNumber("Gio hang (3 shop / 13 san pham / 5 link)", "shop") -> 3
     */
    private int parseTitleNumber(String title, String keyword) {
        try {
            // Tim phan tu co keyword, lay so truoc no
            String[] parts = title.split("/");
            for (String part : parts) {
                String trimmed = part.replaceAll("[()]", "").trim();
                if (trimmed.contains(keyword)) {
                    String numberStr = trimmed.replaceAll("[^0-9]", "").trim();
                    return Integer.parseInt(numberStr);
                }
            }
        } catch (Exception ignored) {}
        return 0;
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}
