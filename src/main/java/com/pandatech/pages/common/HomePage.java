package com.pandatech.pages.common;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Class HomePage: Dai dien cho trang chu PandaTech
 * Chua cac element va hanh dong tren trang chu
 */
public class HomePage {

    private WebDriver driver;
    private WebDriverWait wait;

    // ======================================================
    // LOCATOR - Dinh nghia cac element tren trang chu
    // ======================================================

    // Nut "DANG KY/DANG NHAP" o goc phai tren
    // Dung XPath tim theo text vi button khong co id cu the
    private final By btnDangKyDangNhap = By.xpath("//button[contains(text(),'ĐĂNG KÝ/ĐĂNG NHẬP')]");

    /**
     * Constructor: Khoi tao khi tao object HomePage
     * @param driver Browser dang dung
     */
    public HomePage(WebDriver driver) {
        this.driver = driver;
        // Tao wait voi thoi gian 15 giay
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ======================================================
    // ACTIONS - Cac hanh dong tren trang
    // ======================================================

    /**
     * Click vao nut "DANG KY/DANG NHAP" de mo popup dang nhap
     */
    public void clickDangKyDangNhap() {
        // Cho den khi nut co the click duoc (an toan hon click ngay)
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(btnDangKyDangNhap));
        button.click();
        System.out.println(">>> Da click nut DANG KY/DANG NHAP");
    }

    /**
     * Kiem tra xem nut "DANG KY/DANG NHAP" co hien thi khong
     * @return true neu nut hien thi
     */
    public boolean isDangKyDangNhapDisplayed() {
        try {
            return driver.findElement(btnDangKyDangNhap).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}