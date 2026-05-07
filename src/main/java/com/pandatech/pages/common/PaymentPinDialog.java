package com.pandatech.pages.common;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Dialog nhap ma PIN thanh toan (6 so).
 * Dung chung cho nhieu noi: Checkout, Thanh toan lan 2, Tao phieu giao hang...
 *
 * Cau truc HTML popup:
 *   - 6 o input type="password" co name="otp-input-xxxx"
 *   - Nut "XAC NHAN" (disabled cho den khi nhap du 6 so)
 *
 * Cach nhap PIN:
 *   - Nhap tung so vao tung o (focus tu dong chuyen qua o tiep theo)
 *   - Sau khi nhap du 6 so, nut XAC NHAN tu dong enable
 *   - Khong can click XAC NHAN - he thong tu dong submit
 */
public class PaymentPinDialog {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // ===================== LOCATOR =====================

    // Container modal PIN
    private static final By MODAL_CONTAINER = By.cssSelector("div.css-1wi8fqm");

    // Tieu de "Nhap ma PIN"
    private static final By MODAL_TITLE = By.cssSelector("h6.css-1qbs4mb");

    // 6 o input PIN (lay tat ca, sort theo thu tu)
    // name bat dau bang "otp-input-"
    private static final By PIN_INPUTS = By.cssSelector("input[name^='otp-input-']");

    // Nut "XAC NHAN" (ban dau disabled, enable sau khi nhap du 6 so)
    private static final By BTN_XAC_NHAN = By.cssSelector(
            "div.css-1wi8fqm button[type='button']"
    );

    // Nut dong (X) modal
    private static final By BTN_CLOSE = By.cssSelector("div.css-1kw3y0a button");

    // ===================== CONSTRUCTOR =====================

    public PaymentPinDialog(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    // ===================== ACTIONS =====================

    /**
     * Doi popup PIN hien ra.
     * @return true neu hien trong thoi han
     */
    public boolean waitForVisible() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(MODAL_CONTAINER));
            System.out.println(">>> Popup nhap ma PIN hien ra");
            return true;
        } catch (Exception e) {
            System.err.println(">>> WARN: Popup PIN khong hien!");
            return false;
        }
    }

    /**
     * Kiem tra popup dang hien thi.
     */
    public boolean isVisible() {
        try { return driver.findElement(MODAL_CONTAINER).isDisplayed(); }
        catch (Exception e) { return false; }
    }

    /**
     * Lay tieu de popup.
     */
    public String getTitle() {
        try { return driver.findElement(MODAL_TITLE).getText().trim(); }
        catch (Exception e) { return ""; }
    }

    /**
     * Nhap ma PIN 6 so.
     * Moi so nhap vao 1 o input rieng (focus tu dong chuyen).
     *
     * @param pin Chuoi 6 so, vi du "123456"
     */
    public PaymentPinDialog nhapPin(String pin) {
        if (pin == null || pin.length() != 6) {
            throw new IllegalArgumentException("PIN phai co dung 6 so. PIN truyen vao: " + pin);
        }

        // Doi cac o input hien ra
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(PIN_INPUTS));
        List<WebElement> inputs = driver.findElements(PIN_INPUTS);

        if (inputs.size() < 6) {
            throw new RuntimeException("Khong tim thay du 6 o input PIN. Chi tim thay: " + inputs.size());
        }

        System.out.println(">>> Bat dau nhap PIN...");

        // Nhap tung so vao tung o
        for (int i = 0; i < 6; i++) {
            WebElement input = inputs.get(i);
            // Doi o input co the nhap
            wait.until(ExpectedConditions.elementToBeClickable(input));
            input.click();
            input.sendKeys(String.valueOf(pin.charAt(i)));
            sleep(200); // Cho React xu ly
            System.out.println(">>> Da nhap so " + (i + 1) + ": " + pin.charAt(i));
        }

        System.out.println(">>> Da nhap xong PIN: " + pin);
        return this;
    }

    /**
     * Kiem tra nut XAC NHAN co dang enabled khong
     * (enabled sau khi nhap du 6 so).
     */
    public boolean isXacNhanEnabled() {
        try {
            WebElement btn = driver.findElement(BTN_XAC_NHAN);
            String cssClass = btn.getAttribute("class");
            boolean disabled = btn.getAttribute("disabled") != null
                    || cssClass.contains("Mui-disabled");
            return !disabled;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Click nut XAC NHAN (sau khi nhap du 6 so).
     * Luu y: sau khi nhap du PIN, he thong co the tu dong submit
     * khong can click nut nay. Nhung de an toan, van click.
     */
    public PaymentPinDialog clickXacNhan() {
        try {
            // Doi nut enabled
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
            shortWait.until(driver -> {
                WebElement btn = driver.findElement(BTN_XAC_NHAN);
                String cls = btn.getAttribute("class");
                return !cls.contains("Mui-disabled");
            });
            driver.findElement(BTN_XAC_NHAN).click();
            System.out.println(">>> Da click XAC NHAN trong popup PIN");
        } catch (Exception e) {
            // Co the he thong da tu submit -> khong can click nut
            System.out.println(">>> Khong click duoc nut XAC NHAN (co the da tu submit)");
        }
        return this;
    }

    /**
     * Nhap PIN va tu dong click XAC NHAN neu can.
     * Wrapper tien loi cho E2E test.
     *
     * @param pin Chuoi 6 so
     */
    public void nhapPinVaXacNhan(String pin) {
        waitForVisible();
        nhapPin(pin);

        // Cho he thong xu ly (co the tu submit)
        sleep(1000);

        // Neu nut con visible, click
        if (isXacNhanEnabled()) {
            clickXacNhan();
        }
    }

    /**
     * Doi popup dong lai (sau khi submit PIN thanh cong).
     * @return true neu popup da dong
     */
    public boolean waitForClose() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(ExpectedConditions.invisibilityOfElementLocated(MODAL_CONTAINER));
            System.out.println(">>> Popup PIN da dong");
            return true;
        } catch (Exception e) {
            System.out.println(">>> Popup PIN chua dong sau 15s");
            return false;
        }
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}