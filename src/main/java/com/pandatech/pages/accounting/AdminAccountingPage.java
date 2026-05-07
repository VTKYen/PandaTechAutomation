package com.pandatech.pages.accounting;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object cho module Ke toan - Danh sach cho duyet.
 *
 * LUONG BUOC 15:
 *  1. Navigate: /admin/pending-approval-requests/?tab=orders
 *  2. Click tab "Thanh toan don hang" neu chua active
 *     HTML: <button id="orders" role="tab" aria-selected="false">Thanh toan don hang (14)</button>
 *  3. Nhap maDon vao filter
 *     HTML: <input placeholder="Ma don hang" class="...css-1gt5iw7" type="text">
 *  4. Doi row hien ra (retry reload neu can)
 *  5. Click dropdown "Tai khoan chi (¥)"
 *     HTML: <div role="combobox" class="MuiSelect-select...css-1ivythq">Tai khoan chi (¥)</div>
 *  6. Chon option HPT2025CNY
 *     HTML: <li data-value="69200b930d47a596765efac7">Hoang Phuong Thao - HPT2025CNY...</li>
 *  7. Click "Duyet"
 *     HTML: <button class="...css-7hcpya">Duyet</button>
 */
public class AdminAccountingPage {

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final WebDriverWait shortWait;

    // ----------------------------------------------------------------
    // LOCATORS (tu HTML thuc te)
    // ----------------------------------------------------------------

    // Tab "Thanh toan don hang" - id="orders"
    private static final By TAB_ORDERS = By.id("orders");

    // O filter ma don hang TREN TRANG KE TOAN cho duyet
    // HTML: <div class="...css-1ouseb9">
    //         <input placeholder="Ma don hang" class="...css-1gt5iw7" type="text">
    //       </div>
    // Dung container css-1ouseb9 de phan biet voi o filter trang admin order list (css-i8f4rz)
    private static final By INPUT_MA_DON = By.cssSelector("input[placeholder='Mã đơn hàng']");

    // Row trong bang ket qua
    private static final By CARD_ROWS = By.cssSelector("div.MuiGrid-root.MuiGrid-container.MuiGrid-spacing-xs-2");

    // Dropdown "Tai khoan chi (¥)" - phan biet voi "Loai don hang" (cung class css-1ivythq)
    // HTML: <div role="combobox" class="...css-1ivythq">Tài khoản chi (¥)</div>
    // Dung XPath text() de chon dung dropdown co chu "Tai khoan chi"
    private static final By DROPDOWN_TAI_KHOAN = By.xpath(
            "//div[@role='combobox' and @aria-haspopup='listbox' and contains(.,'Tài khoản chi')]"
    );

    // Option HPT2025CNY (data-value co dinh tu HTML)
    // HTML: <li data-value="69200b930d47a596765efac7">Hoang Phuong Thao - HPT2025CNY...</li>
    private static final By OPTION_HPT = By.cssSelector(
            "li[role='option'][data-value='69200b930d47a596765efac7']"
    );

    // Fallback: bat ky option nao co the chon duoc
    private static final By OPTIONS_ENABLED = By.cssSelector(
            "li[role='option']:not([aria-disabled='true'])"
    );

    // Nut "Duyet" - button.css-7hcpya (tu HTML thuc te)
    private static final By BTN_DUYET = By.cssSelector("button.css-7hcpya");

    // Toast thong bao
    private static final By TOAST = By.cssSelector("#_rht_toaster div[role='status']");

    // ----------------------------------------------------------------

    public AdminAccountingPage(WebDriver driver) {
        this.driver    = driver;
        this.wait      = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }
    // Nut "Xac nhan" trong popup duyet lenh
// HTML: <button class="...css-10fjpca">Xac nhan</button>
    private static final By BTN_XAC_NHAN_POPUP = By.cssSelector("button.css-10fjpca");

    /**
     * Navigate den trang cho duyet ke toan, thang vao tab don hang.
     */
    public AdminAccountingPage navigateTo(String baseUrl) {
        // Navigate thang vao URL co tab=orders de tiet kiem buoc click
        String url = baseUrl
                + "admin/pending-approval-requests/"
                + "?page=1&limit=10&status=pending&sortBy=createdAt&sortOrder=desc&tab=orders";
        driver.get(url);
        wait.until(ExpectedConditions.urlContains("pending-approval"));
        System.out.println(">>> Vao trang ke toan cho duyet: " + url);
        return this;
    }

    /**
     * Duyet lenh thanh toan cua don hang cu the.
     *
     * @param maDon        Ma don hang can duyet (vi du "44106EQ", khong co "#").
     *                     Dung de filter chinh xac giao dich cua don do.
     * @param fallbackIndex Index tai khoan chi neu option HPT khong tim thay.
     */
    public AdminAccountingPage duyetLenhDauTien(String maDon, int fallbackIndex) {

        // BUOC A: Dam bao dang o tab "Thanh toan don hang"
        clickTabDonHangNeuChuaActive();

        // BUOC B: Nhap ma don vao filter
        if (maDon != null && !maDon.isEmpty()) {
            nhapMaDonFilter(maDon);
        }

        // BUOC C: Doi row xuat hien (retry neu can)
        doiRowHienRa(maDon);

        // BUOC D: Click dropdown "Tai khoan chi" va chon HPT2025CNY
        chonTaiKhoanChi(fallbackIndex);

        // BUOC E: Click "Duyet"
        clickDuyet();

        return this;
    }

    /**
     * Overload cu: duyet khong filter (giu tuong thich voi code cu).
     */
    public AdminAccountingPage duyetLenhDauTien(int fallbackIndex) {
        return duyetLenhDauTien(null, fallbackIndex);
    }

    // ----------------------------------------------------------------
    // PRIVATE HELPERS
    // ----------------------------------------------------------------

    private void clickTabDonHangNeuChuaActive() {
        try {
            WebElement tab = wait.until(
                    ExpectedConditions.presenceOfElementLocated(TAB_ORDERS));
            String selected = tab.getAttribute("aria-selected");
            if (!"true".equals(selected)) {
                tab.click();
                System.out.println(">>> Click tab 'Thanh toan don hang'");
                // Doi tab active
                wait.until(ExpectedConditions.attributeToBe(TAB_ORDERS, "aria-selected", "true"));
                System.out.println(">>> Tab 'Thanh toan don hang' da active");
            } else {
                System.out.println(">>> Tab 'Thanh toan don hang' da active san");
            }
        } catch (Exception e) {
            System.err.println(">>> WARN clickTab: " + e.getMessage());
        }
    }

    private void nhapMaDonFilter(String maDon) {
        try {
            // Locator chinh xac: container css-1ouseb9 > input css-1gt5iw7
            // HTML: <div class="...css-1ouseb9">
            //         <input placeholder="Ma don hang" class="...css-1gt5iw7" type="text">
            //       </div>
            WebElement input = wait.until(
                    ExpectedConditions.elementToBeClickable(INPUT_MA_DON));

            // React controlled input: phai dung nativeInputValueSetter de set value
            // roi dispatch 'input' va 'change' event voi bubbles:true
            // Neu dung input.clear() + sendKeys() thong thuong, React se KHONG nhan
            ((JavascriptExecutor) driver).executeScript(
                    "var nativeInputValueSetter = Object.getOwnPropertyDescriptor(" +
                            "    window.HTMLInputElement.prototype, 'value').set;" +
                            "nativeInputValueSetter.call(arguments[0], arguments[1]);" +
                            "arguments[0].dispatchEvent(new Event('input',  {bubbles:true}));" +
                            "arguments[0].dispatchEvent(new Event('change', {bubbles:true}));",
                    input, maDon);

            System.out.println(">>> Da nhap ma don filter (css-1ouseb9): " + maDon);
            // Cho debounce server
            try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
        } catch (Exception e) {
            System.err.println(">>> WARN nhapMaDon: " + e.getMessage());
        }
    }

    private void doiRowHienRa(String maDon) {
        int maxRetry = 5;
        for (int i = 1; i <= maxRetry; i++) {
            try {
                wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(CARD_ROWS));

                System.out.println(">>> Row hien ra sau lan " + i);
                return;
            } catch (Exception e) {
                System.out.println(">>> WAIT: Chua co row (lan " + i + "/" + maxRetry + ") - reload...");
                driver.navigate().refresh();
                wait.until(ExpectedConditions.urlContains("pending-approval"));
                // Click lai tab va nhap lai ma don sau reload
                clickTabDonHangNeuChuaActive();
                if (maDon != null && !maDon.isEmpty()) {
                    nhapMaDonFilter(maDon);
                }
            }
        }
        throw new RuntimeException(
                "FAIL B15: Bang cho duyet van rong sau " + maxRetry + " lan reload. " +
                        "Ma don: [" + maDon + "]. " +
                        "Kiem tra: Buoc 14 'Gui yeu cau thanh toan' da thanh cong chua?");
    }

    private void chonTaiKhoanChi(int fallbackIndex) {
        // Click dropdown "Tai khoan chi (¥)"
        List<WebElement> dropdowns = driver.findElements(DROPDOWN_TAI_KHOAN);
        if (dropdowns.isEmpty()) {
            System.err.println(">>> WARN: Khong tim thay dropdown 'Tai khoan chi'");
            return;
        }
        WebElement dd = dropdowns.get(0);
        try {
            wait.until(ExpectedConditions.elementToBeClickable(dd)).click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click()", dd);
        }
        System.out.println(">>> Da click dropdown 'Tai khoan chi'");

        // Chon option HPT2025CNY (data-value co dinh)
        WebElement chosen;
        try {
            chosen = wait.until(ExpectedConditions.elementToBeClickable(OPTION_HPT));
            System.out.println(">>> Chon: Hoang Phuong Thao - HPT2025CNY - ALI PAY");
        } catch (Exception e) {
            System.out.println(">>> WARN: Khong tim option HPT2025CNY, fallback index " + fallbackIndex);
            List<WebElement> opts = wait.until(
                    ExpectedConditions.presenceOfAllElementsLocatedBy(OPTIONS_ENABLED));
            if (opts.isEmpty()) {
                System.err.println(">>> WARN: Khong co option tai khoan nao!");
                return;
            }
            int idx = Math.min(fallbackIndex, opts.size() - 1);
            chosen = opts.get(idx);
            System.out.println(">>> Chon fallback: " + chosen.getText().trim());
        }
        chosen.click();

        // Doi dropdown dong lai
        try {
            wait.until(ExpectedConditions.attributeToBe(
                    dropdowns.get(0), "aria-expanded", "false"));
        } catch (Exception ignored) {}
        System.out.println(">>> Dropdown dong, da chon xong tai khoan chi");
    }

    private void clickDuyet() {
        // button.css-7hcpya "Duyet"
        List<WebElement> btns = wait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(BTN_DUYET));
        if (btns.isEmpty()) {
            throw new RuntimeException("FAIL B15: Khong tim thay nut 'Duyet' (css-7hcpya)");
        }
        try {
            wait.until(ExpectedConditions.elementToBeClickable(btns.get(0))).click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click()", btns.get(0));
        }
        System.out.println(">>> Da click 'Duyet'");
        // Doi popup xac nhan xuat hien va click "Xac nhan"
        try {
            WebElement btnXacNhan = wait.until(
                    ExpectedConditions.elementToBeClickable(BTN_XAC_NHAN_POPUP));
            btnXacNhan.click();
            System.out.println(">>> Da click 'Xac nhan' trong popup duyet");
        } catch (Exception e) {
            System.err.println(">>> WARN: Khong tim thay popup Xac nhan: " + e.getMessage());
        }
    }

    public String getToast() {
        try {
            return shortWait.until(
                    ExpectedConditions.visibilityOfElementLocated(TOAST)).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }
}