package com.pandatech.pages.delivery;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class AdminDeliveryPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final JavascriptExecutor js;

    // ===================== LOCATORS =====================
    private static final By MENU_GIAO_HANG = By.xpath("//button[.//div[contains(text(), 'Giao hàng')]]");

    // Bắt ô input Mã đơn hàng (Hỗ trợ nhiều kiểu DOM của Material UI)
    private static final By INPUT_MA_DON = By.xpath("//fieldset[.//span[contains(text(), 'Mã đơn hàng')]]/preceding-sibling::input | //label[contains(text(), 'Mã đơn hàng')]/following-sibling::div//input | (//input[contains(@class, 'css-1pet0hk')])[2]");

    private static final By BTN_CHI_TIET = By.xpath("//button[contains(., 'Chi tiết')]");

    // Màn hình chi tiết
    private static final By CHECKBOX_ALL_HEAD = By.xpath("//thead//input[@type='checkbox']"); // Checkbox đầu bảng
    private static final By BTN_TAO_PHIEU_XUAT = By.xpath("//button[contains(., 'Tạo phiếu xuất kho')]");
    private static final By BTN_XAC_NHAN_TAO_PHIEU = By.xpath("//div[@role='dialog']//button[contains(., 'Tạo phiếu')]");

    // Cập nhật trạng thái
    private static final By DDL_TRANG_THAI = By.xpath("//p[contains(text(), 'Trạng thái phiếu giao hàng')]/following-sibling::div//div[@role='combobox']");
    private static final By BTN_CAP_NHAT_TRANG_THAI = By.xpath("//p[contains(text(), 'Trạng thái phiếu giao hàng')]/following-sibling::div//button[contains(., 'Cập nhật')]");
    private static final By BTN_XAC_NHAN_POPUP = By.xpath("//div[@role='dialog']//button[contains(., 'Xác nhận')]");

    // ===================== CONSTRUCTOR =====================
    public AdminDeliveryPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.js = (JavascriptExecutor) driver;
    }

    // ===================== ACTIONS =====================
    public AdminDeliveryPage navigateViaMenu(String baseUrl) {
        try {
            WebElement menu = wait.until(ExpectedConditions.presenceOfElementLocated(MENU_GIAO_HANG));
            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", menu);
            js.executeScript("arguments[0].click();", menu);
            Thread.sleep(1500);
            System.out.println(">>> Da click menu Giao hang (Admin)");
        } catch (Exception e) {
            System.err.println(">>> WARN navigateViaMenu: Khong the click menu. Fallback ban URL truc tiep.");
            driver.get(baseUrl + "admin/delivery/");
            try { Thread.sleep(1500); } catch (Exception ignored) {}
        }
        return this;
    }

    public AdminDeliveryPage timKiemVaVaoChiTiet(String maDon) {
        try {
            WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(INPUT_MA_DON));
            input.clear();
            input.sendKeys(maDon);
            Thread.sleep(2000); // Chờ API search đơn
            System.out.println(">>> Da nhap ma don de tim: " + maDon);

            WebElement btnChiTiet = wait.until(ExpectedConditions.elementToBeClickable(BTN_CHI_TIET));
            js.executeScript("arguments[0].click();", btnChiTiet);
            Thread.sleep(2000); // Chờ load trang chi tiết
            System.out.println(">>> Da vao trang Chi tiet don giao");
        } catch (Exception e) {
            throw new RuntimeException("Loi buoc tim kiem hoac vao chi tiet: " + e.getMessage());
        }
        return this;
    }

    public AdminDeliveryPage taoPhieuXuatKho() {
        try {
            // Tick ô checkbox trên cùng ở thead để chọn hết kiện hàng
            WebElement cbAll = wait.until(ExpectedConditions.presenceOfElementLocated(CHECKBOX_ALL_HEAD));
            js.executeScript("arguments[0].click();", cbAll);
            Thread.sleep(500);

            WebElement btnTaoXuat = wait.until(ExpectedConditions.presenceOfElementLocated(BTN_TAO_PHIEU_XUAT));
            js.executeScript("arguments[0].click();", btnTaoXuat);
            Thread.sleep(1000);

            WebElement btnXacNhan = wait.until(ExpectedConditions.presenceOfElementLocated(BTN_XAC_NHAN_TAO_PHIEU));
            js.executeScript("arguments[0].click();", btnXacNhan);
            Thread.sleep(1500);
            System.out.println(">>> Da tao Phieu xuat kho thanh cong");
        } catch (Exception e) {
            throw new RuntimeException("Loi o buoc tao phieu xuat kho: " + e.getMessage());
        }
        return this;
    }

    public AdminDeliveryPage capNhatTrangThai(String dataValue, String tenTrangThaiLog) {
        try {
            WebElement ddl = wait.until(ExpectedConditions.presenceOfElementLocated(DDL_TRANG_THAI));
            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", ddl);
            js.executeScript("arguments[0].click();", ddl);
            Thread.sleep(800);

            By option = By.xpath("//li[@data-value='" + dataValue + "']");
            WebElement optEl = wait.until(ExpectedConditions.presenceOfElementLocated(option));
            js.executeScript("arguments[0].click();", optEl);
            Thread.sleep(500);

            WebElement btnCapNhat = wait.until(ExpectedConditions.presenceOfElementLocated(BTN_CAP_NHAT_TRANG_THAI));
            js.executeScript("arguments[0].click();", btnCapNhat);
            Thread.sleep(1000);

            WebElement btnXacNhan = wait.until(ExpectedConditions.presenceOfElementLocated(BTN_XAC_NHAN_POPUP));
            js.executeScript("arguments[0].click();", btnXacNhan);
            Thread.sleep(2000); // Đợi trạng thái đổi xong
            System.out.println(">>> Da cap nhat trang thai phiếu giao: " + tenTrangThaiLog);
        } catch (Exception e) {
            throw new RuntimeException("Loi o buoc cap nhat trang thai: " + e.getMessage());
        }
        return this;
    }
}