package com.pandatech.pages.warehouse;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Page Object cho module Quản lý kho (admin).
 */
public class AdminWarehousePage {

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final JavascriptExecutor js;

    // ===================== LOCATOR - TRANG DANH SACH BAO LON =====================
    private static final By BTN_THEM_BAO_LON = By.xpath("//button[contains(.,'Thêm bao lớn')]");
    private static final By INPUT_MA_BAO_LON = By.cssSelector("input[name='code']");
    private static final By BTN_XAC_NHAN_THEM = By.xpath("//button[contains(.,'Xác nhận thêm')]");

    // ===================== LOCATOR - TRANG CHI TIET BAO LON =====================
    private static final By INPUT_MA_KIEN_TRONG_BAO = By.cssSelector(
            "div.css-gndotk input[type='text'], input[placeholder*='Mã vận đơn'], input[placeholder*='mã quét']"
    );
    private static final By BTN_THEM_KIEN_HANG = By.xpath("//button[normalize-space()='Thêm kiện hàng']");
    private static final By DROPDOWN_TRANG_THAI_BAO = By.cssSelector(
            "div[aria-labelledby='partner-select-label'].MuiSelect-select:not(.MuiSelect-multiple)"
    );
    private static final By BTN_CAP_NHAT_TRANG_THAI = By.cssSelector("button.css-w6i6xz[aria-label='']");

    // ===================== LOCATOR - POPUP CAP NHAT CAN NANG =====================
    private static final By INPUT_KHOI_LUONG = By.cssSelector("input[name='volume']");
    private static final By INPUT_TRONG_LUONG = By.cssSelector("input[name='weight']");
    private static final By DROPDOWN_DOI_TAC = By.cssSelector("div[aria-labelledby='partner-select-label'].MuiSelect-multiple");
    private static final By OPTION_YEN = By.cssSelector("li[role='option'][data-value='68ff4ad87b91a0f705cba078']");
    private static final By BTN_CAP_NHAT_CAN_NANG = By.cssSelector("button.css-1r7ziji");

    // ===================== LOCATOR - KIEM TRA KIEN TAI KHO VIET NAM =====================
    private static final By INPUT_KIEM_TRA_KIEN = By.xpath("//button[contains(., 'Kiểm tra')]/preceding::input[@type='text'][1]");
    private static final By BTN_KIEM_TRA = By.xpath("//button[contains(@class, 'css-w6i6xz') and contains(., 'Kiểm tra')]");

    // ===================== LOCATOR - HANG CHUA LEN KE =====================
    private static final By INPUT_FILTER_MA_VAN_DON = By.cssSelector("input[name='codePackage'], input[placeholder='Mã vận đơn']");

    // Tìm các checkbox nằm trong cột đầu tiên (chứa MuiTableCell-paddingCheckbox)
    private static final By CHECKBOX_CHUA_LEN_KE = By.cssSelector("td.MuiTableCell-paddingCheckbox input[type='checkbox']");

    // Tìm chính xác nút có text "Thêm vào kệ" (bỏ dấu + nếu có)
    private static final By BTN_THEM_VAO_KE = By.xpath("//button[contains(normalize-space(), 'Thêm vào kệ')]");

    // Thêm div[role='dialog'] để ép Selenium chỉ tìm ô input bên TRONG popup
    private static final By INPUT_CHON_KE = By.cssSelector("div[role='dialog'] input[aria-autocomplete='list'][role='combobox']");
    private static final By BTN_XAC_NHAN_THEM_VAO_KE = By.xpath("//div[@role='dialog']//button[contains(.,'Xác nhận') and not(@disabled)]");
    // ===================== UTILITY =====================
    private static final By TOAST = By.cssSelector("#_rht_toaster div[role='status']");

    // ===================== CONSTRUCTOR =====================
    public AdminWarehousePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.js = (JavascriptExecutor) driver;
    }

    // ===================== NAVIGATION =====================
    public AdminWarehousePage navigateToBaoLon(String baseUrl) {
        driver.get(baseUrl + "admin/warehouse/packageContainer/");
        sleep(1500);
        System.out.println(">>> Da vao trang Quan ly bao lon");
        return this;
    }

    public AdminWarehousePage navigateToHangChuaLenKe(String baseUrl) {
        driver.get(baseUrl + "admin/warehouse/noShelf/");
        sleep(1500);
        System.out.println(">>> Da vao trang Hang chua len ke");
        return this;
    }

    // ===================== TAO BAO LON =====================
    public String taoMoiBaoLon(String maBaoLon, int indexVanChuyen) {
        wait.until(ExpectedConditions.elementToBeClickable(BTN_THEM_BAO_LON)).click();
        sleep(800);
        System.out.println(">>> Da click 'Them bao lon'");

        WebElement inputMa = wait.until(ExpectedConditions.visibilityOfElementLocated(INPUT_MA_BAO_LON));
        inputMa.clear();
        inputMa.sendKeys(maBaoLon);
        sleep(400);
        System.out.println(">>> Da nhap ma bao lon: " + maBaoLon);

        chonVanChuyenBaoLon(indexVanChuyen);

        wait.until(ExpectedConditions.elementToBeClickable(BTN_XAC_NHAN_THEM)).click();
        sleep(2000);
        System.out.println(">>> Da xac nhan tao bao lon -> dieu huong den chi tiet bao");

        return driver.getCurrentUrl();
    }

    private void chonVanChuyenBaoLon(int idx) {
        try {
            By dropdownSel = By.cssSelector("div#mui-component-select-methodShipping");
            wait.until(ExpectedConditions.elementToBeClickable(dropdownSel)).click();
            sleep(500);

            By options = By.cssSelector("ul[role='listbox'] li[role='option']");
            wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(options));
            List<WebElement> opts = driver.findElements(options);
            int pick = Math.min(idx, opts.size() - 1);
            opts.get(pick).click();
            sleep(400);
        } catch (Exception e) {
            System.err.println(">>> WARN: Khong chon duoc van chuyen bao lon: " + e.getMessage());
        }
    }

    // ===================== THEM KIEN VAO BAO =====================
    public AdminWarehousePage nhapMaKienVaoBao(String maVanDon) {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(INPUT_MA_KIEN_TRONG_BAO));
            List<WebElement> inputs = driver.findElements(INPUT_MA_KIEN_TRONG_BAO);
            if (!inputs.isEmpty()) {
                WebElement inp = inputs.get(0);
                inp.clear();
                inp.sendKeys(maVanDon);
                sleep(400);
                try {
                    wait.until(ExpectedConditions.elementToBeClickable(BTN_THEM_KIEN_HANG)).click();
                } catch (Exception btnEx) {
                    inp.sendKeys(Keys.ENTER);
                }
                sleep(1000);
                System.out.println(">>> Da them kien vao bao: " + maVanDon);
            }
        } catch (Exception e) {
            System.err.println(">>> WARN: Khong nhap duoc ma van don: " + e.getMessage());
        }
        return this;
    }

    // ===================== CAP NHAT TRANG THAI BAO LON =====================
    public AdminWarehousePage capNhatTrangThaiBao(String tenTrangThai) {
        wait.until(ExpectedConditions.elementToBeClickable(DROPDOWN_TRANG_THAI_BAO)).click();
        sleep(500);

        WebElement option = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//li[@role='option']//span[contains(@class,'MuiListItemText-primary') and normalize-space()='" + tenTrangThai + "']")));
        option.click();
        sleep(400);

        wait.until(ExpectedConditions.elementToBeClickable(BTN_CAP_NHAT_TRANG_THAI)).click();
        sleep(800);
        System.out.println(">>> Da click 'Cap nhat' -> " + tenTrangThai);

        if (tenTrangThai.contains("Đóng")) {
            xuLyPopupCanNang();
        }

        sleep(1000);
        return this;
    }

    private void xuLyPopupCanNang() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(INPUT_KHOI_LUONG));

            WebElement inputVol = driver.findElement(INPUT_KHOI_LUONG);
            inputVol.clear();
            inputVol.sendKeys("4");
            sleep(300);

            WebElement inputWt = driver.findElement(INPUT_TRONG_LUONG);
            inputWt.clear();
            inputWt.sendKeys("6");
            sleep(300);

            By ddDoiTacInDialog = By.cssSelector("div[role='dialog'] div[role='combobox'][aria-labelledby='partner-select-label'].MuiSelect-multiple");
            wait.until(ExpectedConditions.elementToBeClickable(ddDoiTacInDialog)).click();
            sleep(500);

            wait.until(ExpectedConditions.elementToBeClickable(OPTION_YEN)).click();
            sleep(200);

            // Click khoảng trắng bằng Actions để đóng dropdown
            try {
                WebElement dialog = driver.findElement(By.cssSelector("div[role='dialog']"));
                Actions actions = new Actions(driver);
                int yOffset = -(dialog.getSize().getHeight() / 2) + 20;
                actions.moveToElement(dialog, 0, yOffset).click().build().perform();
                sleep(500);
            } catch (Exception e) {
                new Actions(driver).sendKeys(Keys.ESCAPE).perform();
                sleep(300);
            }

            wait.until(ExpectedConditions.elementToBeClickable(BTN_CAP_NHAT_CAN_NANG)).click();
            sleep(1200);
            System.out.println(">>> Da xu ly popup can nang xong");

        } catch (Exception e) {
            System.err.println(">>> WARN xuLyPopupCanNang: " + e.getMessage());
        }
    }

    // ===================== KIEM TRA KIEN TAI KHO VIET NAM =====================
    public AdminWarehousePage kiemTraKienTaiKhoVN(String maVanDon) {
        try {
            sleep(2000); // Chờ UI re-render

            WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(INPUT_KIEM_TRA_KIEN));
            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", input);
            sleep(500);

            js.executeScript("arguments[0].click();", input);
            sleep(300);

            input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
            sleep(300);

            input.sendKeys(maVanDon);
            sleep(500);
            System.out.println(">>> Da dan ma kien kiem tra: " + maVanDon);

            wait.until(ExpectedConditions.elementToBeClickable(BTN_KIEM_TRA)).click();
            sleep(2000);
            System.out.println(">>> Da click 'Kiem tra' kien tai Kho VN");

        } catch (Exception e) {
            System.err.println(">>> WARN kiemTraKienTaiKhoVN: " + e.getMessage());
            throw new RuntimeException("Loi o buoc Kiem tra kien tai Kho VN", e);
        }
        return this;
    }

    // ===================== HANG CHUA LEN KE =====================
    public AdminWarehousePage themKienVaoKe(String maVanDon, String tenKe) {
        try {
            // 1. Nhập mã vận đơn vào ô Lọc dữ liệu
            WebElement inputFilter = wait.until(ExpectedConditions.visibilityOfElementLocated(INPUT_FILTER_MA_VAN_DON));
            inputFilter.clear();
            inputFilter.sendKeys(maVanDon);
            sleep(2000); // Chờ API lọc trả về đúng 1 dòng kết quả
            System.out.println(">>> Da loc danh sach hang chua len ke theo ma: " + maVanDon);

            // 2. Tick chọn kiện hàng (Chỉ lấy checkbox ở cột đầu tiên)
            wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(CHECKBOX_CHUA_LEN_KE));
            List<WebElement> cbs = driver.findElements(CHECKBOX_CHUA_LEN_KE);
            if (!cbs.isEmpty()) {
                // Do locator chỉ lấy checkbox trong thẻ <td> đầu tiên, nên get(0) sẽ ăn ngay dòng đầu
                WebElement checkbox = cbs.get(0);
                js.executeScript("arguments[0].click();", checkbox);
                sleep(800);
                System.out.println(">>> Da tick chon kien hang bang JS (cot dau tien)");
            } else {
                throw new Exception("Khong tim thay checkbox nao o cot dau tien!");
            }

            // 3. Click nút Thêm vào kệ
            WebElement btnThem = wait.until(ExpectedConditions.elementToBeClickable(BTN_THEM_VAO_KE));
            // Cuộn trang lên một chút đề phòng nút bị thanh công cụ đè
            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", btnThem);
            sleep(300);
            js.executeScript("arguments[0].click();", btnThem); // Ép click bằng JS luôn cho chắc cú
            sleep(1000);
            System.out.println(">>> Da click nut 'Them vao ke'");

            // 4. Mở popup, click vào ô "Chọn kệ"
            WebElement inputKe = wait.until(ExpectedConditions.visibilityOfElementLocated(INPUT_CHON_KE));
            js.executeScript("arguments[0].click();", inputKe); // Ép click bằng JS cho an toàn tuyệt đối
            sleep(500);

            // 5. Gõ tên kệ (A1) và chọn từ Dropdown
            if (tenKe != null && !tenKe.isEmpty()) {
                inputKe.sendKeys(tenKe);
                sleep(1000); // Chờ danh sách dropdown lọc ra chữ A1

                By optionKe = By.xpath("//li[@role='option' and text()='" + tenKe + "']");
                wait.until(ExpectedConditions.elementToBeClickable(optionKe)).click();
                sleep(500);
                System.out.println(">>> Da chon ke: " + tenKe);
            }

            // 6. Nhấn nút Xác nhận
            wait.until(ExpectedConditions.elementToBeClickable(BTN_XAC_NHAN_THEM_VAO_KE)).click();
            sleep(1500);
            System.out.println(">>> Da xac nhan dua kien vao ke thanh cong!");

        } catch (Exception e) {
            System.err.println(">>> WARN themKienVaoKe: " + e.getMessage());
            throw new RuntimeException("Loi o buoc Them kien vao ke", e);
        }
        return this;
    }

    // ===================== UTILITY =====================
    public String getToast() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(TOAST)).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}