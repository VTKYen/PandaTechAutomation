package com.pandatech.pages.common;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Class HomePageAfterLogin: Dai dien cho trang chu SAU KHI dang nhap
 * Chua menu dieu huong: Trang chu, Tao don moi, Quan ly don hang, Ky gui...
 */
public class HomePageAfterLogin {

    private WebDriver driver;
    private WebDriverWait wait;

    // ================= LOCATOR =================

    // Menu "Tao don moi" tren thanh dieu huong
    private final By menuTaoDonMoi = By.xpath("//a[contains(text(),'Tạo đơn mới')] | //button[contains(text(),'Tạo đơn mới')] | //*[text()='Tạo đơn mới']");

    // Menu "Trang chu"
    private final By menuTrangChu = By.xpath("//*[text()='Trang chủ']");

    // Icon gio hang (goc phai tren)
    private final By iconGioHang = By.cssSelector("[data-testid='ShoppingCartIcon'], .MuiSvgIcon-root[data-testid*='Cart']");

    public HomePageAfterLogin(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ================= ACTIONS =================

    /**
     * Click menu "Tao don moi" de vao trang tao don
     */
    public void clickTaoDonMoi() {
        WebElement menu = wait.until(ExpectedConditions.elementToBeClickable(menuTaoDonMoi));
        menu.click();
        System.out.println(">>> Da click menu Tao don moi");
    }

    /**
     * Kiem tra da vao trang chu sau login chua
     */
    public boolean isOnHomePage() {
        return driver.getCurrentUrl().contains("/homepage/");
    }
}