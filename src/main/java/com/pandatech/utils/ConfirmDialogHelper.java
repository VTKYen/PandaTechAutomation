package com.pandatech.utils;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Helper xu ly cac dialog xac nhan kieu MUI Modal dung chung cho tat ca module.
 *
 * Tat ca dialog xac nhan trong PandaTech deu co cau truc giong nhau:
 *   <div class="MuiModal-root">
 *     <h6>Tieu de (Xoa san pham / Xoa shop / ...)</h6>
 *     <h6>Noi dung xac nhan</h6>
 *     <button> Huy bo </button>
 *     <button> Xac nhan </button>
 *   </div>
 */
public class ConfirmDialogHelper {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private static final By DIALOG_ROOT    = By.cssSelector("div.MuiModal-root");
    private static final By DIALOG_TITLE   = By.cssSelector("div.MuiModal-root h6.MuiTypography-subtitle1");
    private static final By DIALOG_MESSAGE = By.cssSelector("div.MuiModal-root h6.MuiTypography-subtitle2");

    private static final By BTN_CANCEL = By.xpath(
            "//div[contains(@class,'MuiModal-root')]//button[.//p[normalize-space()='H\u1ee7y b\u1ecf']]"
    );
    private static final By BTN_CONFIRM = By.xpath(
            "//div[contains(@class,'MuiModal-root')]//button[.//p[normalize-space()='X\u00e1c nh\u1eadn']]"
    );

    public ConfirmDialogHelper(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    /** Doi cho dialog xuat hien. @return true neu xuat hien trong thoi gian cho */
    public boolean waitForDialogVisible() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(DIALOG_ROOT));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** Doi cho dialog bien mat. */
    public boolean waitForDialogInvisible() {
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(DIALOG_ROOT));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** Lay tieu de dialog (vi du: "Xoa san pham"). */
    public String getTitle() {
        try { return driver.findElement(DIALOG_TITLE).getText().trim(); }
        catch (Exception e) { return ""; }
    }

    /** Lay noi dung confirm message. */
    public String getMessage() {
        try { return driver.findElement(DIALOG_MESSAGE).getText().trim(); }
        catch (Exception e) { return ""; }
    }

    /** Kiem tra dialog co dang hien thi. */
    public boolean isVisible() {
        try { return driver.findElement(DIALOG_ROOT).isDisplayed(); }
        catch (Exception e) { return false; }
    }

    /** Click "Xac nhan" va doi dialog dong. */
    public void clickConfirm() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(BTN_CONFIRM));
        btn.click();
        waitForDialogInvisible();
    }

    /** Click "Huy bo" va doi dialog dong. */
    public void clickCancel() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(BTN_CANCEL));
        btn.click();
        waitForDialogInvisible();
    }
}
