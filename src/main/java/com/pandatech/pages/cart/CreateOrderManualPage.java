package com.pandatech.pages.cart;

import com.pandatech.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Class CreateOrderPage: Dai dien trang Tao don hang thu cong
 * URL: /orders/new/
 * Chua form nhap thong tin san pham + cac nut thao tac
 */
public class CreateOrderManualPage {

    private WebDriver driver;
    private WebDriverWait wait;
    private String baseUrl;

    // ================= LOCATOR =================

    // --- Phan dau trang: So luong don + Them hang loat ---
    // --- Toast thong bao (tren cung man hinh) ---
    // Container co id co dinh cua react-hot-toast
    private final By toastContainer = By.id("_rht_toaster");
    private final By toastMessage = By.cssSelector("#_rht_toaster div[role='status']");

    // Toast loi "Vui long dien day du thong tin" - hien khi bam Them hang loat co form sai
    private final By toastErrorDienDayDu = By.xpath(
            "//div[@id='_rht_toaster']//div[@role='status']" +
                    "[contains(text(),'Vui lòng điền đầy đủ thông tin')]");

    // Toast thanh cong (chua chinh xac text, dung contains)
    private final By toastSuccess = By.xpath(
            "//div[@id='_rht_toaster']//div[@role='status']" +
                    "[contains(text(),'thành công') or contains(text(),'thành')]");
    // O input So luong don (nhap so form can tao, max 50)
    private final By inputSoLuongDon = By.cssSelector("input[inputmode='numeric'][max='50']");

    // Warning text khi vuot qua 50
    private final By warningMaxSoLuongDon = By.xpath("//p[contains(text(),'Tối đa 50')]");

    // Nut "Them hang loat" (chu y: ten chinh xac co dau)
    private final By btnThemHangLoat = By.xpath("//button[contains(., 'Thêm hàng loạt')]");

    // --- Phan form san pham (moi form la 1 khung) ---
    // Vi co the co nhieu form, ta dung index de chon form thu may
    // Khi chi co 1 form, tat ca dung input[name='xxx'] la du

    // Trong FORM: co cac input co thuoc tinh "name" cu the
    private final By inputTenShop = By.cssSelector("input[name='nameShop']");
    private final By inputLinkShop = By.cssSelector("input[name='shopLink']");
    private final By inputTenSanPham = By.cssSelector("input[name='productName']");
    private final By inputLinkHinhAnh = By.cssSelector("input[name='productImage']");
    private final By inputLinkSanPham = By.cssSelector("input[name='productLink']");
    private final By inputSoLuongSP = By.cssSelector("input[name='quantityOrder']");
    private final By inputGiaSanPham = By.cssSelector("input[name='price']");
    private final By inputKichThuoc = By.cssSelector("input[name='productSize']");
    private final By textareaMauSac = By.cssSelector("textarea[name='productColor']");
    private final By textareaGhiChu = By.cssSelector("textarea[name='noteBaoDen']");

    // Dropdown Sàn (MUI dropdown can click de mo)
    private final By dropdownSan = By.id("mui-component-select-commercialPlatform");

    // Cac item trong dropdown (hien ra sau khi click dropdown)
    // data-value la gia tri: other, 1688, tao_bao, t_mall
    private final By itemSanTaobao = By.cssSelector("li[data-value='tao_bao']");
    private final By itemSanTmall = By.cssSelector("li[data-value='t_mall']");
    private final By itemSan1688 = By.cssSelector("li[data-value='1688']");
    private final By itemSanNgoai = By.cssSelector("li[data-value='other']");

    // --- Cac nut ---
    private final By btnDatLai = By.xpath("//button[contains(., 'Đặt lại')]");
    // Luu y: Button "Them vao gio hang" co the trung class voi "Dat lai" do HTML bi loi trong tai lieu
    // Nen ta dung TEXT chinh xac de phan biet
    private final By btnThemVaoGioHang = By.xpath("//button[contains(., 'Thêm vào giỏ hàng')]");

    // --- Warning text (dung cho form dau tien, id dong cua MUI) ---
    // Ta dung contains text de tim thay gia tri cu the
    private final By warningSan = By.xpath("//span[contains(text(),'Vui lòng chọn sàn')]");
    private final By warningTenShop = By.xpath("//p[contains(text(),'Vui lòng nhập tên shop')] | //span[contains(text(),'Vui lòng nhập tên shop')]");
    private final By warningLinkShop = By.xpath("//p[contains(text(),'Vui lòng nhập Link shop')] | //span[contains(text(),'Vui lòng nhập Link shop')]");
    private final By warningTenSanPham = By.xpath("//p[contains(text(),'Vui lòng nhập tên sản phẩm')]");
    private final By warningLinkHinhAnh = By.xpath("//p[contains(text(),'Vui lòng nhập link hình ảnh')]");
    private final By warningLinkSanPham = By.xpath("//p[contains(text(),'Vui lòng nhập link sản phẩm')]");
    private final By warningSoLuong = By.xpath("//p[contains(text(),'Vui lòng nhập số lượng')]");
    private final By warningGiaSanPham = By.xpath("//p[contains(text(),'Vui lòng nhập giá sản phẩm')]");
    private final By warningGiaLonHon0 = By.xpath("//p[contains(text(),'Giá phải lớn hơn 0')]");

    // Thong bao loi khi link SP khong thuoc san
    private final By errorLinkKhongThuocSan = By.xpath("//*[contains(text(),'Thêm sản phẩm vào giỏ hàng thất bại')]");

    // Thong bao loi khi co form khong hop le (Cach 2)
    private final By errorKhongHopLe = By.xpath("//*[contains(text(),'Vui lòng điền đầy đủ và hợp lệ thông tin')]");

    // Heading cua form (de dem so luong form)
    private final By headingFormSP = By.xpath("//*[contains(text(),'Thêm sản phẩm vào giỏ hàng bằng link')]");

    public CreateOrderManualPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.baseUrl = ConfigReader.get("base.url");
    }

    public void navigateTo() {
        driver.get(baseUrl + "orders/new/");
        waitForPageLoad();
    }

    // =====================================================
    // ACTIONS - Cac hanh dong co ban
    // =====================================================

    /**
     * Cho trang tao don load xong
     */
    public void waitForPageLoad() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(inputSoLuongDon));
    }

    /**
     * Nhap so luong don (so form can tao)
     * @param soLuong Gia tri muon nhap (1-50)
     */
    public void nhapSoLuongDon(String soLuong) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(inputSoLuongDon));
        // Xoa gia tri cu bang cach select all + delete
        input.sendKeys(Keys.CONTROL + "a");
        input.sendKeys(Keys.DELETE);
        input.sendKeys(soLuong);
        // Tab ra ngoai de trigger validate
        input.sendKeys(Keys.TAB);
        System.out.println(">>> Da nhap so luong don: " + soLuong);
    }

    /**
     * Chon san tu dropdown
     * @param san Gia tri: "taobao", "tmall", "1688", "other"
     */
    public void chonSan(String san) {
        // Click de mo dropdown
        WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(dropdownSan));
        dropdown.click();

        // Doi cho menu hien ra, roi chon option tuong ung
        try { Thread.sleep(500); } catch (InterruptedException e) {}

        By itemLocator;
        switch (san.toLowerCase()) {
            case "taobao":
                itemLocator = itemSanTaobao;
                break;
            case "tmall":
                itemLocator = itemSanTmall;
                break;
            case "1688":
                itemLocator = itemSan1688;
                break;
            case "other":
            case "sanngoai":
                itemLocator = itemSanNgoai;
                break;
            default:
                throw new IllegalArgumentException("San khong hop le: " + san);
        }

        WebElement item = wait.until(ExpectedConditions.elementToBeClickable(itemLocator));
        item.click();
        System.out.println(">>> Da chon san: " + san);
    }

    /**
     * Nhap Ten Shop
     */
    public void nhapTenShop(String tenShop) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(inputTenShop));
        input.clear();
        input.sendKeys(tenShop);
        System.out.println(">>> Da nhap ten shop: " + tenShop);
    }

    /**
     * Nhap Link Shop
     */
    public void nhapLinkShop(String linkShop) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(inputLinkShop));
        input.clear();
        input.sendKeys(linkShop);
        System.out.println(">>> Da nhap link shop: " + linkShop);
    }

    /**
     * Nhap Ten San Pham
     */
    public void nhapTenSanPham(String tenSP) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(inputTenSanPham));
        input.clear();
        input.sendKeys(tenSP);
        System.out.println(">>> Da nhap ten san pham: " + tenSP);
    }

    /**
     * Nhap Link Hinh Anh
     */
    public void nhapLinkHinhAnh(String linkAnh) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(inputLinkHinhAnh));
        input.clear();
        input.sendKeys(linkAnh);
        System.out.println(">>> Da nhap link hinh anh: " + linkAnh);
    }

    /**
     * Nhap Link San Pham
     */
    public void nhapLinkSanPham(String linkSP) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(inputLinkSanPham));
        input.clear();
        input.sendKeys(linkSP);
        System.out.println(">>> Da nhap link san pham: " + linkSP);
    }

    /**
     * Nhap So Luong san pham
     */
    public void nhapSoLuongSP(String soLuong) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(inputSoLuongSP));
        input.clear();
        input.sendKeys(soLuong);
        System.out.println(">>> Da nhap so luong SP: " + soLuong);
    }

    /**
     * Nhap Gia San Pham
     */
    public void nhapGiaSanPham(String gia) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(inputGiaSanPham));
        input.clear();
        input.sendKeys(gia);
        System.out.println(">>> Da nhap gia SP: " + gia);
    }

    /**
     * Nhap Kich Thuoc (khong bat buoc)
     */
    public void nhapKichThuoc(String size) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(inputKichThuoc));
        input.clear();
        input.sendKeys(size);
    }

    /**
     * Nhap Mau Sac / Mau (khong bat buoc)
     */
    public void nhapMauSac(String mau) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(textareaMauSac));
        input.clear();
        input.sendKeys(mau);
    }

    /**
     * Nhap Ghi Chu Cho Bao Den (khong bat buoc)
     */
    public void nhapGhiChu(String ghiChu) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(textareaGhiChu));
        input.clear();
        input.sendKeys(ghiChu);
    }

    // =====================================================
    // ACTIONS - Thao tac tien loi (combo)
    // =====================================================

    /**
     * Dien toan bo thong tin bat buoc cho 1 san pham
     * Tien loi khi can dien nhanh cho test
     */
    public void dienThongTinSanPham(String san, String tenShop, String linkShop,
                                    String tenSP, String linkAnh, String linkSP,
                                    String soLuong, String gia) {
        chonSan(san);
        nhapTenShop(tenShop);
        nhapLinkShop(linkShop);
        nhapTenSanPham(tenSP);
        nhapLinkHinhAnh(linkAnh);
        nhapLinkSanPham(linkSP);
        nhapSoLuongSP(soLuong);
        nhapGiaSanPham(gia);
    }

    /**
     * Click nut "Them vao gio hang" (Cach 1 - them tung SP)
     */
    public void clickThemVaoGioHang() {
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(btnThemVaoGioHang));
        button.click();
        System.out.println(">>> Da click Them vao gio hang");
    }

    /**
     * Click nut "Them hang loat" (Cach 2 - them tat ca form)
     */
    public void clickThemHangLoat() {
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(btnThemHangLoat));
        button.click();
        System.out.println(">>> Da click Them hang loat");
    }

    /**
     * Click nut "Dat lai" de xoa form
     */
    public void clickDatLai() {
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(btnDatLai));
        button.click();
        System.out.println(">>> Da click Dat lai");
    }

    // =====================================================
    // VERIFY - Cac ham kiem tra
    // =====================================================

    /**
     * Dem so form san pham hien thi tren man hinh
     */
    public int demSoFormSanPham() {
        List<WebElement> forms = driver.findElements(headingFormSP);
        return forms.size();
    }

    /**
     * Lay gia tri hien tai cua o So luong don
     */
    public String getSoLuongDonValue() {
        return driver.findElement(inputSoLuongDon).getAttribute("value");
    }

    /**
     * Lay gia tri cua Ten Shop (de verify khi Dat lai)
     */
    public String getTenShopValue() {
        return driver.findElement(inputTenShop).getAttribute("value");
    }

    /**
     * Lay gia tri So luong SP
     */
    public String getSoLuongSPValue() {
        return driver.findElement(inputSoLuongSP).getAttribute("value");
    }

    /**
     * Lay gia tri Gia SP
     */
    public String getGiaSPValue() {
        return driver.findElement(inputGiaSanPham).getAttribute("value");
    }

    // --- Kiem tra warning text ---

    public boolean isWarningMaxSoLuongDonDisplayed() {
        try { return wait.until(ExpectedConditions.visibilityOfElementLocated(warningMaxSoLuongDon)).isDisplayed(); }
        catch (Exception e) { return false; }
    }

    public boolean isWarningSanDisplayed() {
        try { return wait.until(ExpectedConditions.visibilityOfElementLocated(warningSan)).isDisplayed(); }
        catch (Exception e) { return false; }
    }

    public boolean isWarningTenShopDisplayed() {
        try { return wait.until(ExpectedConditions.visibilityOfElementLocated(warningTenShop)).isDisplayed(); }
        catch (Exception e) { return false; }
    }

    public boolean isWarningLinkShopDisplayed() {
        try { return wait.until(ExpectedConditions.visibilityOfElementLocated(warningLinkShop)).isDisplayed(); }
        catch (Exception e) { return false; }
    }

    public boolean isWarningTenSanPhamDisplayed() {
        try { return wait.until(ExpectedConditions.visibilityOfElementLocated(warningTenSanPham)).isDisplayed(); }
        catch (Exception e) { return false; }
    }

    public boolean isWarningLinkHinhAnhDisplayed() {
        try { return wait.until(ExpectedConditions.visibilityOfElementLocated(warningLinkHinhAnh)).isDisplayed(); }
        catch (Exception e) { return false; }
    }

    public boolean isWarningLinkSanPhamDisplayed() {
        try { return wait.until(ExpectedConditions.visibilityOfElementLocated(warningLinkSanPham)).isDisplayed(); }
        catch (Exception e) { return false; }
    }

    public boolean isWarningSoLuongDisplayed() {
        try { return wait.until(ExpectedConditions.visibilityOfElementLocated(warningSoLuong)).isDisplayed(); }
        catch (Exception e) { return false; }
    }

    public boolean isWarningGiaSanPhamDisplayed() {
        try { return wait.until(ExpectedConditions.visibilityOfElementLocated(warningGiaSanPham)).isDisplayed(); }
        catch (Exception e) { return false; }
    }

    public boolean isWarningGiaLonHon0Displayed() {
        try { return wait.until(ExpectedConditions.visibilityOfElementLocated(warningGiaLonHon0)).isDisplayed(); }
        catch (Exception e) { return false; }
    }

    public boolean isErrorLinkKhongThuocSanDisplayed() {
        try { return wait.until(ExpectedConditions.visibilityOfElementLocated(errorLinkKhongThuocSan)).isDisplayed(); }
        catch (Exception e) { return false; }
    }
    // =====================================================
    // VERIFY TOAST - Cac ham kiem tra toast tren cung
    // =====================================================

    /**
     * Lay text toast hien tai (de debug hoac verify)
     * @return Noi dung toast, hoac "" neu khong co
     */
    public String getToastText() {
        try {
            WebElement toast = wait.until(ExpectedConditions.visibilityOfElementLocated(toastMessage));
            String text = toast.getText();
            System.out.println(">>> Toast hien tai: " + text);
            return text;
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Kiem tra toast loi "Vui long dien day du thong tin" co hien khong
     */
    public boolean isToastDienDayDuDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(toastErrorDienDayDu)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Kiem tra toast thanh cong (generic - chua text "thanh cong")
     */
    public boolean isToastThanhCongDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(toastSuccess)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Cho toast bien mat (de test ke tiep khong bi anh huong)
     * Toast react-hot-toast thuong hien 3s roi tu bien mat
     */
    public void waitForToastDisappear() {
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(toastMessage));
        } catch (Exception e) {
            // Neu khong cho duoc thi vai thoi gian
            try { Thread.sleep(4000); } catch (InterruptedException ex) {}
        }
    }
}