package com.pandatech.pages.order;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object cho trang Chi tiet don hang thuong (admin).
 * URL: /admin/order/list/{orderId}/
 *
 * Cac chuc nang chinh:
 *   - Xem chi tiet don
 *   - Cap nhat nhan vien mua hang
 *   - Them ma Dingdan
 *   - Yeu cau thanh toan
 *   - Them kien hang
 */
public class AdminOrderDetailPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // ===================== LOCATOR =====================

    // Nut "Cap nhat nhan vien mua hang"
    // HTML: <button class="...css-bpeor6..." type="button">Cap nhat nhan vien mua hang</button>
    private static final By BTN_CAP_NHAT_NHAN_VIEN = By.xpath(
            "//button[contains(@class,'css-bpeor6') and contains(.,'Cập nhật nhân viên')]"
                    + " | //button[normalize-space()='Cập nhật nhân viên mua hàng']"
    );

    // Dau "+" de them ma Dingdan
    private static final By BTN_THEM_DINGDAN = By.xpath(
            "//*[@data-testid='AddIcon']/parent::*[self::button or self::span/parent::button]"
                    + " | //button[.//*[@data-testid='AddIcon']]"
    );

    // Input ma Dingdan trong popup
    private static final By INPUT_DINGDAN = By.cssSelector("input[name='codeDingdan']");

    // Nut "Tao moi" trong popup Dingdan
    private static final By BTN_TAO_MOI_DINGDAN = By.xpath(
            "//button[@type='submit' and normalize-space()='Tạo mới']"
                    + " | //button[@type='submit' and .//*[@data-testid='DoneAllIcon'] and contains(.,'Tạo mới')]"
    );

    // Nut "Yeu cau thanh toan"
    private static final By BTN_YEU_CAU_THANH_TOAN = By.xpath(
            "//button[normalize-space()='Yêu cầu thanh toán']"
    );

    // Popup yeu cau thanh toan: input tong tien CNY
    private static final By INPUT_TONG_TIEN_CNY = By.cssSelector("input[name='totalOrderAmountCNY']");

    // Nut "Gui yeu cau thanh toan"
    private static final By BTN_GUI_YEU_CAU = By.xpath(
            "//button[@type='submit' and contains(.,'Gửi yêu cầu thanh toán')]"
    );

    // Nut "Them kien hang"
    private static final By BTN_THEM_KIEN_HANG = By.xpath(
            "//button[normalize-space()='Thêm kiện hàng']"
    );

    // Input ma van don trong popup them kien hang
    private static final By INPUT_MA_VAN_DON = By.cssSelector("input[name='packageCode']");

    // Nut submit "Them kien hang" trong popup
    private static final By BTN_SUBMIT_THEM_KIEN = By.xpath(
            "//button[@type='submit' and contains(.,'Thêm kiện hàng')]"
    );

    // Toast thong bao
    private static final By TOAST = By.cssSelector("#_rht_toaster div[role='status']");

    // ===================== CONSTRUCTOR =====================

    public AdminOrderDetailPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    // ===================== NAVIGATION =====================

    /**
     * Dieu huong truc tiep den trang chi tiet don.
     */
    public AdminOrderDetailPage navigateTo(String baseUrl, String orderId) {
        driver.get(baseUrl + "admin/order/list/" + orderId + "/");
        wait.until(ExpectedConditions.urlContains(orderId));
        System.out.println(">>> Da vao trang chi tiet don: " + orderId);
        return this;
    }

    // ===================== CAP NHAT NHAN VIEN MUA HANG =====================

    /**
     * Nhan vao nut "Cap nhat nhan vien mua hang".
     */
    public AdminOrderDetailPage clickCapNhatNhanVien() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(BTN_CAP_NHAT_NHAN_VIEN));
        btn.click();
        System.out.println(">>> Da click 'Cap nhat nhan vien mua hang'");
        return this;
    }

    // ===================== THEM MA DINGDAN =====================

    /**
     * Click nut "+" de mo popup tao ma Dingdan.
     */
    public AdminOrderDetailPage clickThemMaDingdan() {
        // Tim nut "+" trong khu vuc ma dingdan
        try {
            // Thu tim theo data-testid AddIcon trong pham vi field dingdan
            By plusBtn = By.xpath(
                    "//button[.//*[@data-testid='AddIcon'] and not(contains(@class,'Mui-disabled'))]"
            );
            List<WebElement> btns = driver.findElements(plusBtn);
            if (!btns.isEmpty()) {
                btns.get(0).click();
                System.out.println(">>> Da click nut them ma Dingdan");
                return this;
            }
        } catch (Exception ignored) {}

        // Fallback: tim svg AddIcon truc tiep
        By svgAdd = By.cssSelector("svg[data-testid='AddIcon']");
        wait.until(ExpectedConditions.presenceOfElementLocated(svgAdd));
        WebElement svg = driver.findElements(svgAdd).get(0);
        svg.click();
        System.out.println(">>> Da click nut + (svg) them ma Dingdan");
        return this;
    }

    /**
     * Nhap ma Dingdan vao popup va nhan "Tao moi".
     *
     * @param maDingdan Ma Dingdan can tao
     */
    public AdminOrderDetailPage taoMaDingdan(String maDingdan) {
        // Doi popup hien
        wait.until(ExpectedConditions.visibilityOfElementLocated(INPUT_DINGDAN));
        WebElement input = driver.findElement(INPUT_DINGDAN);
        input.clear();
        input.sendKeys(maDingdan);
        System.out.println(">>> Da nhap ma Dingdan: " + maDingdan);

        // Doi nut "Tao moi" enable (sau khi co noi dung)
        wait.until(ExpectedConditions.elementToBeClickable(BTN_TAO_MOI_DINGDAN));
        driver.findElement(BTN_TAO_MOI_DINGDAN).click();
        System.out.println(">>> Da click 'Tao moi' Dingdan");
        return this;
    }

    // ===================== YEU CAU THANH TOAN =====================

    /**
     * Click nut "Yeu cau thanh toan" va dien so tien.
     *
     * @param tongTienCNY So tien thanh toan (CNY), vi du "55"
     */
    public AdminOrderDetailPage guiYeuCauThanhToan(String tongTienCNY) {
        // Click nut yeu cau thanh toan
        wait.until(ExpectedConditions.elementToBeClickable(BTN_YEU_CAU_THANH_TOAN));
        driver.findElement(BTN_YEU_CAU_THANH_TOAN).click();
        System.out.println(">>> Da click 'Yeu cau thanh toan'");

        // Doi popup hien, nhap so tien
        wait.until(ExpectedConditions.visibilityOfElementLocated(INPUT_TONG_TIEN_CNY));
        WebElement inputTien = driver.findElement(INPUT_TONG_TIEN_CNY);
        inputTien.clear();
        inputTien.sendKeys(tongTienCNY);
        System.out.println(">>> Da nhap tong tien CNY: " + tongTienCNY);

        // Click "Gui yeu cau thanh toan"
        wait.until(ExpectedConditions.elementToBeClickable(BTN_GUI_YEU_CAU));
        driver.findElement(BTN_GUI_YEU_CAU).click();
        System.out.println(">>> Da gui yeu cau thanh toan");
        return this;
    }

    // ===================== THEM KIEN HANG =====================

    /**
     * Them kien hang vao don.
     *
     * @param maVanDon Ma van don cua kien hang
     */
    public AdminOrderDetailPage themKienHang(String maVanDon) {
        // Click nut "Them kien hang"
        wait.until(ExpectedConditions.elementToBeClickable(BTN_THEM_KIEN_HANG));
        driver.findElement(BTN_THEM_KIEN_HANG).click();
        System.out.println(">>> Da click 'Them kien hang'");

        // Nhap ma van don
        wait.until(ExpectedConditions.visibilityOfElementLocated(INPUT_MA_VAN_DON));
        WebElement inputMVD = driver.findElement(INPUT_MA_VAN_DON);
        inputMVD.clear();
        inputMVD.sendKeys(maVanDon);
        System.out.println(">>> Da nhap ma van don: " + maVanDon);

        // Click submit
        wait.until(ExpectedConditions.elementToBeClickable(BTN_SUBMIT_THEM_KIEN));
        driver.findElement(BTN_SUBMIT_THEM_KIEN).click();
        System.out.println(">>> Da them kien hang: " + maVanDon);
        return this;
    }

    // ===================== UTILITIES =====================

    /**
     * Lay noi dung toast thong bao.
     */
    /**
     * Doi toast hien ra roi bien mat (dam bao action hoan thanh truoc khi lam tiep).
     */
    public AdminOrderDetailPage waitForToastAndClose() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(8))
                    .until(ExpectedConditions.visibilityOfElementLocated(TOAST));
            new WebDriverWait(driver, Duration.ofSeconds(8))
                    .until(ExpectedConditions.invisibilityOfElementLocated(TOAST));
        } catch (Exception ignored) {}
        return this;
    }

    public String getToast() {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(TOAST))
                    .getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}