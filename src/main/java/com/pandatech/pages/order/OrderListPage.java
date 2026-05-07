package com.pandatech.pages.order.user;

import com.pandatech.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object cho trang Danh sach don hang cua User.
 * URL: /orders/
 *
 * Sau khi dat hang thanh cong, he thong redirect ve trang nay.
 * Test case E2E ket thuc o day: kiem tra don vua tao co trang thai "Cho xac nhan".
 */
public class OrderListPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // URL trang danh sach don
    public static final String ORDERS_URL = "orders/";

    // ===================== LOCATOR =====================

    // Toast thong bao thanh cong sau khi dat hang
    private static final By TOAST_SUCCESS = By.cssSelector(
            "#_rht_toaster div[role='status']"
    );

    // Tieu de "Quan li don hang" hoac breadcrumb tren trang
    private static final By PAGE_INDICATOR = By.xpath(
            "//*[contains(text(),'Quản lí đơn hàng') or contains(text(),'Đơn hàng')]"
    );

    // Cac don hang hien thi (moi dong = 1 don)
    private static final By ORDER_ROWS = By.cssSelector(
            "div.MuiPaper-root table tbody tr"
    );

    // Trang thai don hang dau tien
    private static final By FIRST_ORDER_STATUS = By.xpath(
            "(//td[contains(.,'Chờ xác nhận') or contains(.,'Đang mua hàng') or contains(.,'Chờ')])[1]"
    );

    // ===================== CONSTRUCTOR =====================

    public OrderListPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    // ===================== VERIFICATION =====================

    /**
     * Kiem tra dang o trang danh sach don hang.
     */
    public boolean isOnOrderListPage() {
        return driver.getCurrentUrl().contains("/orders/");
    }

    /**
     * Doi trang don hang load xong sau khi redirect.
     * @return true neu da vao trang don hang
     */
    public boolean waitForRedirectToOrderList() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(ExpectedConditions.urlContains("/orders/"));
            System.out.println(">>> Da redirect den trang danh sach don: " + driver.getCurrentUrl());
            return true;
        } catch (Exception e) {
            System.err.println(">>> WARN: Khong redirect den /orders/ sau 15s. URL hien tai: "
                    + driver.getCurrentUrl());
            return false;
        }
    }

    /**
     * Doi toast thong bao "thanh cong" sau khi dat hang.
     * @return Text cua toast, hoac "" neu khong co
     */
    public String waitForSuccessToast() {
        try {
            WebElement toast = new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.visibilityOfElementLocated(TOAST_SUCCESS));
            String text = toast.getText().trim();
            System.out.println(">>> Toast sau dat hang: " + text);
            return text;
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Kiem tra co don hang co trang thai "Cho xac nhan" khong.
     * Dung de xac nhan E2E dat hang thanh cong.
     */
    public boolean hasOrderWithStatusChoXacNhan() {
        try {
            List<WebElement> els = driver.findElements(
                    By.xpath("//*[contains(text(),'Chờ xác nhận')]")
            );
            boolean found = !els.isEmpty();
            System.out.println(">>> Tim don trang thai 'Cho xac nhan': " + found);
            return found;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Lay URL hien tai.
     */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /**
     * Lay so don hang hien thi.
     */
    public int getOrderCount() {
        try { return driver.findElements(ORDER_ROWS).size(); }
        catch (Exception e) { return 0; }
    }
}