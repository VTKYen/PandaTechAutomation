package com.pandatech.pages.cart;

import com.pandatech.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object cho trang Checkout (Thanh toan dat coc).
 * URL: /shoppingcart/checkout/
 *
 * Luong:
 *   1. Trang hien san pham da chon
 *   2. Dia chi nhan hang (lay mac dinh da luu)
 *   3. Chon kho dich (dropdown)
 *   4. Chon vi thanh toan (radio: vi thuong / vi tra sau)
 *   5. Click "Dat hang ngay!" -> popup xac nhan
 *   6. Click "Xac nhan" -> popup nhap PIN
 */
public class CheckoutPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // ===================== LOCATOR =====================

    // Checkout URL
    private static final String CHECKOUT_URL = "shoppingcart/checkout/";

    // Tieu de trang (xac nhan da vao dung trang)
    private static final By PAGE_TITLE = By.cssSelector("span.css-prdaw9");

    // Dia chi nhan hang (ten nguoi nhan)
    private static final By RECEIVER_NAME = By.cssSelector("p.css-5ibrka");

    // Dropdown "Chon kho dich" - native input (de lay value)
    private static final By KHO_DICH_SELECT = By.cssSelector("div.MuiSelect-root .MuiSelect-nativeInput");

    // Hien thi ten kho dich dang chon
    private static final By KHO_DICH_DISPLAY = By.cssSelector(
            "div[role='combobox'][aria-haspopup='listbox']"
    );

    // Radio "vi thuong" (mac dinh duoc check)
    // value="normal"
    private static final By RADIO_VI_THUONG = By.cssSelector("input[type='radio'][value='normal']");

    // Radio "vi tra sau"
    // value="credit"
    private static final By RADIO_VI_TRA_SAU = By.cssSelector("input[type='radio'][value='credit']");

    // So du vi thuong
    private static final By SO_DU_VI_THUONG = By.cssSelector("p.css-3ym36v");

    // Tong thanh toan
    private static final By TONG_THANH_TOAN = By.cssSelector("span.css-rhe1u");

    // So tien dat coc
    private static final By SO_TIEN_DAT_COC = By.cssSelector("div.css-15zkt0z");

    // Nut "Dat hang ngay!" (button chinh o cuoi trang)
    // css-1ep1pt6 = MuiButton-sizeLarge + fullWidth
    private static final By BTN_DAT_HANG_NGAY = By.cssSelector("button.css-1ep1pt6");

    // ===================== POPUP XAC NHAN dat hang =====================

    // Container modal xac nhan "Xac nhan dat hang"
    private static final By POPUP_XAC_NHAN = By.cssSelector("div.MuiCard-root");

    // Tieu de popup xac nhan
    private static final By POPUP_TITLE = By.cssSelector("h6.css-1f4xyqs");

    // Nut "Xac nhan" trong popup
    private static final By BTN_XAC_NHAN_POPUP = By.cssSelector("button.css-10fjpca");

    // Nut "Huy bo" trong popup
    private static final By BTN_HUY_BO_POPUP = By.cssSelector("button.css-1uhm8dj");

    // ===================== CONSTRUCTOR =====================

    public CheckoutPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    // ===================== NAVIGATION =====================

    /**
     * Doi trang checkout load xong (xac nhan bang tieu de).
     */
    public CheckoutPage waitForPageLoad() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(BTN_DAT_HANG_NGAY));
        System.out.println(">>> Trang Checkout da load xong");
        return this;
    }

    /**
     * Kiem tra dang o trang Checkout.
     */
    public boolean isOnCheckoutPage() {
        return driver.getCurrentUrl().contains("checkout");
    }

    // ===================== DOC THONG TIN =====================

    /**
     * Lay ten nguoi nhan hang hien thi.
     */
    public String getReceiverName() {
        try { return driver.findElement(RECEIVER_NAME).getText().trim(); }
        catch (Exception e) { return ""; }
    }

    /**
     * Lay tong thanh toan hien thi.
     */
    public String getTongThanhToan() {
        try { return driver.findElement(TONG_THANH_TOAN).getText().trim(); }
        catch (Exception e) { return "0 VND"; }
    }

    /**
     * Lay so tien dat coc hien thi.
     */
    public String getSoTienDatCoc() {
        try { return driver.findElement(SO_TIEN_DAT_COC).getText().trim(); }
        catch (Exception e) { return "0 VND"; }
    }

    /**
     * Lay so du vi thuong hien thi.
     */
    public String getSoDuViThuong() {
        try { return driver.findElement(SO_DU_VI_THUONG).getText().trim(); }
        catch (Exception e) { return ""; }
    }

    // ===================== ACTIONS =====================

    /**
     * Click nut "Dat hang ngay!" de hien popup xac nhan.
     */
    public CheckoutPage clickDatHangNgay() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(BTN_DAT_HANG_NGAY));
        btn.click();
        System.out.println(">>> Da click 'Dat hang ngay!'");
        return this;
    }

    /**
     * Doi popup xac nhan hien ra, kiem tra tieu de.
     * @return true neu popup hien dung
     */
    public boolean waitForConfirmPopup() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(POPUP_XAC_NHAN));
            System.out.println(">>> Popup xac nhan dat hang hien ra");
            return true;
        } catch (Exception e) {
            System.err.println(">>> WARN: Popup xac nhan khong hien!");
            return false;
        }
    }

    /**
     * Lay tieu de popup xac nhan.
     */
    public String getPopupTitle() {
        try { return driver.findElement(POPUP_TITLE).getText().trim(); }
        catch (Exception e) { return ""; }
    }

    /**
     * Click "Xac nhan" trong popup -> hien popup nhap PIN.
     */
    public CheckoutPage clickXacNhanTrongPopup() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(BTN_XAC_NHAN_POPUP));
        btn.click();
        System.out.println(">>> Da click 'Xac nhan' trong popup");
        return this;
    }

    /**
     * Click "Huy bo" trong popup.
     */
    public CheckoutPage clickHuyBoTrongPopup() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(BTN_HUY_BO_POPUP));
        btn.click();
        return this;
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}