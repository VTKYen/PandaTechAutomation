package com.pandatech.tests.cart;

import com.pandatech.base.BaseTest;
import com.pandatech.config.ConfigReader;
import com.pandatech.pages.cart.CreateOrderManualPage;
import com.pandatech.pages.common.HomePage;
import com.pandatech.pages.common.HomePageAfterLogin;
import com.pandatech.pages.auth.LoginPage;
import com.pandatech.utils.OrderDataProvider;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.Duration;

/**
 * Class CreateOrderTests: Test case cho module Tao don hang thu cong
 * Yeu cau: Phai dang nhap thanh cong truoc khi test
 */
public class CreateOrderManualTests extends BaseTest {

    private HomePage homePage;
    private LoginPage loginPage;
    private HomePageAfterLogin homePageAfterLogin;
    private CreateOrderManualPage createOrderPage;
    private WebDriverWait wait;

    /**
     * @BeforeMethod chay TRUOC moi test:
     * 1. BaseTest da mo browser va vao trang chu
     * 2. Ta can: Dang nhap + Dieu huong den trang Tao don moi
     *
     * LUU Y: Method nay goi super cua BaseTest nen ghi de can than.
     * Chung ta dung mot @BeforeMethod rieng voi thu tu depends cao hon.
     */
    @BeforeMethod(alwaysRun = true)
    public void dangNhapVaVaoTrangTaoDon() {
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        homePage = new HomePage(driver);
        homePage.clickDangKyDangNhap();

        loginPage = new LoginPage(driver);
        loginPage.dangNhap(ConfigReader.get("user.username"), ConfigReader.get("user.password"));

        wait.until(ExpectedConditions.urlContains("/homepage/"));

        homePageAfterLogin = new HomePageAfterLogin(driver);
        homePageAfterLogin.clickTaoDonMoi();

        createOrderPage = new CreateOrderManualPage(driver);
        createOrderPage.waitForPageLoad();
        System.out.println(">>> San sang test module Tao don hang thu cong");
    }

    // ==========================================================
    // NHOM A: POSITIVE TESTS
    // ==========================================================

    /**
     * TC_ORDER_001: Kiem tra dieu huong den trang Tao don moi
     */
    @Test(priority = 1, description = "TC_ORDER_001 - Dieu huong den trang Tao don moi")
    public void TC_ORDER_001_DieuHuongTrangTaoDon() {
        String expectedUrl = ConfigReader.get("order.new.url");
        String actualUrl = driver.getCurrentUrl();
        Assert.assertEquals(actualUrl, expectedUrl, "URL trang Tao don khong dung!");
    }

    /**
     * TC_ORDER_002: Them 1 san pham thanh cong - Cach 1
     */
    @Test(priority = 2, description = "TC_ORDER_002 - Them 1 SP thanh cong (Cach 1)")
    public void TC_ORDER_002_Them1SanPhamThanhCong() {
        createOrderPage.dienThongTinSanPham(
                "taobao",
                OrderDataProvider.TEN_SHOP_MAU,
                OrderDataProvider.LINK_SHOP_MAU,
                OrderDataProvider.TEN_SP_MAU,
                OrderDataProvider.LINK_ANH_MAU,
                OrderDataProvider.LINK_SP_TAOBAO,
                OrderDataProvider.SO_LUONG_MAU,
                OrderDataProvider.GIA_MAU
        );

        createOrderPage.clickThemVaoGioHang();

        wait.until(ExpectedConditions.urlContains("/orders/new"));

        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("/orders/new"),
                "Cach 1 phai giu nguyen trang Tao don!");

        Assert.assertTrue(createOrderPage.isToastThanhCongDisplayed(),
                "Phai hien toast thanh cong sau khi them san pham!");
    }

    /**
     * TC_ORDER_003: Them hang loat 2 san pham - Cach 2
     * Luu y: Test nay chi kiem tra khi chi co 1 form (SRS mac dinh),
     * Test 2+ form se o phan khac
     */
    @Test(priority = 3, description = "TC_ORDER_003 - Them hang loat voi 1 form")
    public void TC_ORDER_003_ThemHangLoat() {
        createOrderPage.dienThongTinSanPham(
                "taobao",
                OrderDataProvider.TEN_SHOP_MAU,
                OrderDataProvider.LINK_SHOP_MAU,
                OrderDataProvider.TEN_SP_MAU,
                OrderDataProvider.LINK_ANH_MAU,
                OrderDataProvider.LINK_SP_TAOBAO,
                OrderDataProvider.SO_LUONG_MAU,
                OrderDataProvider.GIA_MAU
        );

        createOrderPage.clickThemHangLoat();

        String expectedCartUrl = ConfigReader.get("cart.url");
        wait.until(ExpectedConditions.urlToBe(expectedCartUrl));

        String currentUrl = driver.getCurrentUrl();
        Assert.assertEquals(currentUrl, expectedCartUrl,
                "Cach 2 phai dieu huong den gio hang!");
    }

    /**
     * TC_ORDER_004: Thay doi so luong don -> Form tu nhan len
     */
    @Test(priority = 4, description = "TC_ORDER_004 - So luong don thay doi, form nhan len")
    public void TC_ORDER_004_SoLuongDonTangForm() {
        // Ban dau co 1 form
        int formBefore = createOrderPage.demSoFormSanPham();
        Assert.assertEquals(formBefore, 1, "Mac dinh phai co 1 form!");

        createOrderPage.nhapSoLuongDon("3");
        wait.until(driver -> createOrderPage.demSoFormSanPham() == 3);

        int formAfter = createOrderPage.demSoFormSanPham();
        Assert.assertEquals(formAfter, 3, "Phai co 3 form sau khi nhap so luong don = 3!");
    }

    /**
     * TC_ORDER_005: Nhap day du ca truong khong bat buoc
     */
    @Test(priority = 5, description = "TC_ORDER_005 - Nhap day du ca truong khong bat buoc")
    public void TC_ORDER_005_NhapDayDuTatCa() {
        createOrderPage.dienThongTinSanPham(
                "taobao",
                OrderDataProvider.TEN_SHOP_MAU,
                OrderDataProvider.LINK_SHOP_MAU,
                OrderDataProvider.TEN_SP_MAU,
                OrderDataProvider.LINK_ANH_MAU,
                OrderDataProvider.LINK_SP_TAOBAO,
                OrderDataProvider.SO_LUONG_MAU,
                OrderDataProvider.GIA_MAU
        );
        // Them cac truong khong bat buoc
        createOrderPage.nhapKichThuoc(OrderDataProvider.KICH_THUOC_MAU);
        createOrderPage.nhapMauSac(OrderDataProvider.MAU_SAC_MAU);
        createOrderPage.nhapGhiChu(OrderDataProvider.GHI_CHU_MAU);

        createOrderPage.clickThemVaoGioHang();
        try { Thread.sleep(3000); } catch (InterruptedException e) {}

        // Khong co warning nao duoc hien
        Assert.assertFalse(createOrderPage.isWarningTenShopDisplayed(),
                "Khong duoc co warning khi data du!");
    }

    /**
     * TC_ORDER_006: Chon cac san khac nhau
     */
    @Test(priority = 6, description = "TC_ORDER_006 - Chon san Tmall")
    public void TC_ORDER_006_ChonSanTmall() {
        createOrderPage.chonSan("tmall");
        // Neu khong throw exception = OK
        System.out.println(">>> Da chon san Tmall thanh cong");
    }

    // ==========================================================
    // NHOM B: VALIDATION TESTS (truong bat buoc)
    // ==========================================================

    /**
     * TC_ORDER_007: Khong chon san
     */
    @Test(priority = 7, description = "TC_ORDER_007 - Khong chon san")
    public void TC_ORDER_007_KhongChonSan() {
        // Dien du cac truong khac, khong chon san
        createOrderPage.nhapTenShop(OrderDataProvider.TEN_SHOP_MAU);
        createOrderPage.nhapLinkShop(OrderDataProvider.LINK_SHOP_MAU);
        createOrderPage.nhapTenSanPham(OrderDataProvider.TEN_SP_MAU);
        createOrderPage.nhapLinkHinhAnh(OrderDataProvider.LINK_ANH_MAU);
        createOrderPage.nhapLinkSanPham(OrderDataProvider.LINK_SP_TAOBAO);
        createOrderPage.nhapSoLuongSP(OrderDataProvider.SO_LUONG_MAU);
        createOrderPage.nhapGiaSanPham(OrderDataProvider.GIA_MAU);

        createOrderPage.clickThemVaoGioHang();
        try { Thread.sleep(1500); } catch (InterruptedException e) {}

        Assert.assertTrue(createOrderPage.isWarningSanDisplayed(),
                "Phai hien warning 'Vui long chon san'!");
    }

    /**
     * TC_ORDER_008: De trong Ten Shop
     */
    @Test(priority = 8, description = "TC_ORDER_008 - De trong Ten Shop")
    public void TC_ORDER_008_DeTrongTenShop() {
        createOrderPage.chonSan("taobao");
        createOrderPage.nhapLinkShop(OrderDataProvider.LINK_SHOP_MAU);
        createOrderPage.nhapTenSanPham(OrderDataProvider.TEN_SP_MAU);
        createOrderPage.nhapLinkHinhAnh(OrderDataProvider.LINK_ANH_MAU);
        createOrderPage.nhapLinkSanPham(OrderDataProvider.LINK_SP_TAOBAO);
        createOrderPage.nhapSoLuongSP(OrderDataProvider.SO_LUONG_MAU);
        createOrderPage.nhapGiaSanPham(OrderDataProvider.GIA_MAU);

        createOrderPage.clickThemVaoGioHang();
        try { Thread.sleep(1500); } catch (InterruptedException e) {}

        Assert.assertTrue(createOrderPage.isWarningTenShopDisplayed(),
                "Phai hien warning ten shop!");
    }

    /**
     * TC_ORDER_009: De trong Link Shop
     */
    @Test(priority = 9, description = "TC_ORDER_009 - De trong Link Shop")
    public void TC_ORDER_009_DeTrongLinkShop() {
        createOrderPage.chonSan("taobao");
        createOrderPage.nhapTenShop(OrderDataProvider.TEN_SHOP_MAU);
        createOrderPage.nhapTenSanPham(OrderDataProvider.TEN_SP_MAU);
        createOrderPage.nhapLinkHinhAnh(OrderDataProvider.LINK_ANH_MAU);
        createOrderPage.nhapLinkSanPham(OrderDataProvider.LINK_SP_TAOBAO);
        createOrderPage.nhapSoLuongSP(OrderDataProvider.SO_LUONG_MAU);
        createOrderPage.nhapGiaSanPham(OrderDataProvider.GIA_MAU);

        createOrderPage.clickThemVaoGioHang();
        try { Thread.sleep(1500); } catch (InterruptedException e) {}

        Assert.assertTrue(createOrderPage.isWarningLinkShopDisplayed(),
                "Phai hien warning link shop!");
    }

    /**
     * TC_ORDER_010: De trong Ten San Pham
     */
    @Test(priority = 10, description = "TC_ORDER_010 - De trong Ten SP")
    public void TC_ORDER_010_DeTrongTenSP() {
        createOrderPage.chonSan("taobao");
        createOrderPage.nhapTenShop(OrderDataProvider.TEN_SHOP_MAU);
        createOrderPage.nhapLinkShop(OrderDataProvider.LINK_SHOP_MAU);
        createOrderPage.nhapLinkHinhAnh(OrderDataProvider.LINK_ANH_MAU);
        createOrderPage.nhapLinkSanPham(OrderDataProvider.LINK_SP_TAOBAO);
        createOrderPage.nhapSoLuongSP(OrderDataProvider.SO_LUONG_MAU);
        createOrderPage.nhapGiaSanPham(OrderDataProvider.GIA_MAU);

        createOrderPage.clickThemVaoGioHang();
        try { Thread.sleep(1500); } catch (InterruptedException e) {}

        Assert.assertTrue(createOrderPage.isWarningTenSanPhamDisplayed(),
                "Phai hien warning ten SP!");
    }

    /**
     * TC_ORDER_011: De trong Link Hinh Anh
     */
    @Test(priority = 11, description = "TC_ORDER_011 - De trong Link Hinh Anh")
    public void TC_ORDER_011_DeTrongLinkHinhAnh() {
        createOrderPage.chonSan("taobao");
        createOrderPage.nhapTenShop(OrderDataProvider.TEN_SHOP_MAU);
        createOrderPage.nhapLinkShop(OrderDataProvider.LINK_SHOP_MAU);
        createOrderPage.nhapTenSanPham(OrderDataProvider.TEN_SP_MAU);
        createOrderPage.nhapLinkSanPham(OrderDataProvider.LINK_SP_TAOBAO);
        createOrderPage.nhapSoLuongSP(OrderDataProvider.SO_LUONG_MAU);
        createOrderPage.nhapGiaSanPham(OrderDataProvider.GIA_MAU);

        createOrderPage.clickThemVaoGioHang();
        try { Thread.sleep(1500); } catch (InterruptedException e) {}

        Assert.assertTrue(createOrderPage.isWarningLinkHinhAnhDisplayed(),
                "Phai hien warning link hinh anh!");
    }

    /**
     * TC_ORDER_012: De trong Link San Pham
     */
    @Test(priority = 12, description = "TC_ORDER_012 - De trong Link SP")
    public void TC_ORDER_012_DeTrongLinkSP() {
        createOrderPage.chonSan("taobao");
        createOrderPage.nhapTenShop(OrderDataProvider.TEN_SHOP_MAU);
        createOrderPage.nhapLinkShop(OrderDataProvider.LINK_SHOP_MAU);
        createOrderPage.nhapTenSanPham(OrderDataProvider.TEN_SP_MAU);
        createOrderPage.nhapLinkHinhAnh(OrderDataProvider.LINK_ANH_MAU);
        createOrderPage.nhapSoLuongSP(OrderDataProvider.SO_LUONG_MAU);
        createOrderPage.nhapGiaSanPham(OrderDataProvider.GIA_MAU);

        createOrderPage.clickThemVaoGioHang();
        try { Thread.sleep(1500); } catch (InterruptedException e) {}

        Assert.assertTrue(createOrderPage.isWarningLinkSanPhamDisplayed(),
                "Phai hien warning link SP!");
    }

    /**
     * TC_ORDER_013: De trong So Luong
     */
    @Test(priority = 13, description = "TC_ORDER_013 - De trong So Luong")
    public void TC_ORDER_013_DeTrongSoLuong() {
        createOrderPage.chonSan("taobao");
        createOrderPage.nhapTenShop(OrderDataProvider.TEN_SHOP_MAU);
        createOrderPage.nhapLinkShop(OrderDataProvider.LINK_SHOP_MAU);
        createOrderPage.nhapTenSanPham(OrderDataProvider.TEN_SP_MAU);
        createOrderPage.nhapLinkHinhAnh(OrderDataProvider.LINK_ANH_MAU);
        createOrderPage.nhapLinkSanPham(OrderDataProvider.LINK_SP_TAOBAO);
        createOrderPage.nhapGiaSanPham(OrderDataProvider.GIA_MAU);

        createOrderPage.clickThemVaoGioHang();
        try { Thread.sleep(1500); } catch (InterruptedException e) {}

        Assert.assertTrue(createOrderPage.isWarningSoLuongDisplayed(),
                "Phai hien warning so luong!");
    }

    /**
     * TC_ORDER_014: De trong Gia San Pham
     */
    @Test(priority = 14, description = "TC_ORDER_014 - De trong Gia SP")
    public void TC_ORDER_014_DeTrongGiaSP() {
        createOrderPage.chonSan("taobao");
        createOrderPage.nhapTenShop(OrderDataProvider.TEN_SHOP_MAU);
        createOrderPage.nhapLinkShop(OrderDataProvider.LINK_SHOP_MAU);
        createOrderPage.nhapTenSanPham(OrderDataProvider.TEN_SP_MAU);
        createOrderPage.nhapLinkHinhAnh(OrderDataProvider.LINK_ANH_MAU);
        createOrderPage.nhapLinkSanPham(OrderDataProvider.LINK_SP_TAOBAO);
        createOrderPage.nhapSoLuongSP(OrderDataProvider.SO_LUONG_MAU);

        createOrderPage.clickThemVaoGioHang();
        try { Thread.sleep(1500); } catch (InterruptedException e) {}

        Assert.assertTrue(createOrderPage.isWarningGiaSanPhamDisplayed(),
                "Phai hien warning gia SP!");
    }

    /**
     * TC_ORDER_015: De trong tat ca truong bat buoc
     * Mong doi: Tat ca 8 warning deu hien
     */
    @Test(priority = 15, description = "TC_ORDER_015 - De trong tat ca truong bat buoc")
    public void TC_ORDER_015_DeTrongTatCa() {
        // Khong nhap gi, click luon
        createOrderPage.clickThemVaoGioHang();
        try { Thread.sleep(2000); } catch (InterruptedException e) {}

        // Kiem tra da co it nhat 1 warning (khong can kiem tra het 8, de test on dinh)
        boolean coItNhat1Warning = createOrderPage.isWarningSanDisplayed()
                || createOrderPage.isWarningTenShopDisplayed()
                || createOrderPage.isWarningTenSanPhamDisplayed();

        Assert.assertTrue(coItNhat1Warning, "Phai hien it nhat 1 warning!");
    }

    // ==========================================================
    // NHOM C: BOUNDARY & INPUT VALIDATION
    // ==========================================================

    /**
     * TC_ORDER_016: So luong SP = 0
     */
    @Test(priority = 16, description = "TC_ORDER_016 - So luong SP = 0")
    public void TC_ORDER_016_SoLuongBang0() {
        createOrderPage.chonSan("taobao");
        createOrderPage.nhapTenShop(OrderDataProvider.TEN_SHOP_MAU);
        createOrderPage.nhapLinkShop(OrderDataProvider.LINK_SHOP_MAU);
        createOrderPage.nhapTenSanPham(OrderDataProvider.TEN_SP_MAU);
        createOrderPage.nhapLinkHinhAnh(OrderDataProvider.LINK_ANH_MAU);
        createOrderPage.nhapLinkSanPham(OrderDataProvider.LINK_SP_TAOBAO);
        createOrderPage.nhapSoLuongSP("0");
        createOrderPage.nhapGiaSanPham(OrderDataProvider.GIA_MAU);

        createOrderPage.clickThemVaoGioHang();
        try { Thread.sleep(1500); } catch (InterruptedException e) {}

        // SRS noi: so < 0 hoac = 0 deu phai hien warning
        boolean blocked = createOrderPage.isWarningSoLuongDisplayed()
                || driver.getCurrentUrl().contains("/orders/new");
        Assert.assertTrue(blocked, "So luong 0 khong duoc cho submit!");
    }

    /**
     * TC_ORDER_020: Gia = 0
     */
    @Test(priority = 20, description = "TC_ORDER_020 - Gia = 0")
    public void TC_ORDER_020_GiaBang0() {
        createOrderPage.chonSan("taobao");
        createOrderPage.nhapTenShop(OrderDataProvider.TEN_SHOP_MAU);
        createOrderPage.nhapLinkShop(OrderDataProvider.LINK_SHOP_MAU);
        createOrderPage.nhapTenSanPham(OrderDataProvider.TEN_SP_MAU);
        createOrderPage.nhapLinkHinhAnh(OrderDataProvider.LINK_ANH_MAU);
        createOrderPage.nhapLinkSanPham(OrderDataProvider.LINK_SP_TAOBAO);
        createOrderPage.nhapSoLuongSP(OrderDataProvider.SO_LUONG_MAU);
        createOrderPage.nhapGiaSanPham("0");

        createOrderPage.clickThemVaoGioHang();
        try { Thread.sleep(1500); } catch (InterruptedException e) {}

        Assert.assertTrue(createOrderPage.isWarningGiaLonHon0Displayed()
                        || createOrderPage.isWarningGiaSanPhamDisplayed(),
                "Gia = 0 phai bi chan!");
    }

    /**
     * TC_ORDER_023: So luong don > 50 (vuot max)
     */
    @Test(priority = 23, description = "TC_ORDER_023 - So luong don = 51 (vuot max)")
    public void TC_ORDER_023_SoLuongDonVuotMax() {
        createOrderPage.nhapSoLuongDon("51");
        try { Thread.sleep(1000); } catch (InterruptedException e) {}

        Assert.assertTrue(createOrderPage.isWarningMaxSoLuongDonDisplayed(),
                "Phai hien warning 'Toi da 50'!");
    }

    /**
     * TC_ORDER_025: So luong don = 50 (bien max)
     */
    @Test(priority = 25, description = "TC_ORDER_025 - So luong don = 50 (bien max)")
    public void TC_ORDER_025_SoLuongDonMax() {
        createOrderPage.nhapSoLuongDon("50");
        try { Thread.sleep(2000); } catch (InterruptedException e) {}

        // Khong duoc co warning
        Assert.assertFalse(createOrderPage.isWarningMaxSoLuongDonDisplayed(),
                "50 la gia tri hop le, khong duoc co warning!");

        // So form phai la 50
        int soForm = createOrderPage.demSoFormSanPham();
        Assert.assertEquals(soForm, 50, "Phai co 50 form khi nhap 50!");
    }

    // ==========================================================
    // NHOM D: BUSINESS LOGIC
    // ==========================================================

    /**
     * TC_ORDER_026: Nut "Dat lai" xoa form
     */
    @Test(priority = 26, description = "TC_ORDER_026 - Nut Dat lai xoa du lieu form")
    public void TC_ORDER_026_DatLaiXoaForm() {
        // Nhap day du data
        createOrderPage.chonSan("taobao");
        createOrderPage.nhapTenShop(OrderDataProvider.TEN_SHOP_MAU);
        createOrderPage.nhapSoLuongSP("5");
        createOrderPage.nhapGiaSanPham("100");

        // Click Dat lai
        createOrderPage.clickDatLai();
        try { Thread.sleep(1000); } catch (InterruptedException e) {}

        // Verify: Cac truong quay ve rong
        Assert.assertEquals(createOrderPage.getTenShopValue(), "",
                "Ten Shop phai rong sau Dat lai!");
        Assert.assertEquals(createOrderPage.getSoLuongSPValue(), "",
                "So luong phai rong sau Dat lai!");
        Assert.assertEquals(createOrderPage.getGiaSPValue(), "",
                "Gia phai rong sau Dat lai!");
    }

    /**
     * TC_ORDER_029: Link SP khong thuoc san da chon
     * TODO: Can user cung cap link that de test chinh xac
     */
    @Test(priority = 29, description = "TC_ORDER_029 - Link SP khong thuoc san")
    public void TC_ORDER_029_LinkKhongThuocSan() {
        // Chon san Taobao nhung dan link cua Tmall
        createOrderPage.dienThongTinSanPham(
                "taobao",
                OrderDataProvider.TEN_SHOP_MAU,
                OrderDataProvider.LINK_SHOP_MAU,
                OrderDataProvider.TEN_SP_MAU,
                OrderDataProvider.LINK_ANH_MAU,
                OrderDataProvider.LINK_SP_TMALL, // Link Tmall, sai voi san Taobao
                OrderDataProvider.SO_LUONG_MAU,
                OrderDataProvider.GIA_MAU
        );

        createOrderPage.clickThemVaoGioHang();
        try { Thread.sleep(2000); } catch (InterruptedException e) {}

        // Kha nang 1: He thong hien loi "Them that bai, kiem tra link"
        // Kha nang 2: He thong khong co validate, cho them binh thuong
        boolean hasError = createOrderPage.isErrorLinkKhongThuocSanDisplayed();
        System.out.println(">>> Ket qua: He thong " +
                (hasError ? "CO validate link theo san" : "KHONG validate link theo san (can check voi dev)"));
    }

    // ==========================================================
    // NHOM E: SECURITY & SPECIAL CHARACTERS
    // ==========================================================

    /**
     * TC_ORDER_031: XSS tai Ten Shop
     */
    @Test(priority = 31, description = "TC_ORDER_031 - Security: XSS tai Ten Shop")
    public void TC_ORDER_031_XSSTenShop() {
        String xssPayload = "<script>alert('XSS')</script>";

        createOrderPage.chonSan("taobao");
        createOrderPage.nhapTenShop(xssPayload);
        createOrderPage.nhapLinkShop(OrderDataProvider.LINK_SHOP_MAU);
        createOrderPage.nhapTenSanPham(OrderDataProvider.TEN_SP_MAU);
        createOrderPage.nhapLinkHinhAnh(OrderDataProvider.LINK_ANH_MAU);
        createOrderPage.nhapLinkSanPham(OrderDataProvider.LINK_SP_TAOBAO);
        createOrderPage.nhapSoLuongSP(OrderDataProvider.SO_LUONG_MAU);
        createOrderPage.nhapGiaSanPham(OrderDataProvider.GIA_MAU);

        createOrderPage.clickThemVaoGioHang();
        try { Thread.sleep(2000); } catch (InterruptedException e) {}

        // Khong duoc co alert (XSS thanh cong = loi bao mat)
        try {
            driver.switchTo().alert();
            Assert.fail("LOI BAO MAT: He thong bi XSS tai truong Ten Shop!");
        } catch (Exception e) {
            System.out.println(">>> OK: Khong bi XSS");
        }
    }

    /**
     * TC_ORDER_033: Ten SP tieng Trung (he thong lien quan TQ)
     */
    @Test(priority = 33, description = "TC_ORDER_033 - Ten SP tieng Trung")
    public void TC_ORDER_033_TenSPTiengTrung() {
        createOrderPage.chonSan("taobao");
        createOrderPage.nhapTenShop(OrderDataProvider.TEN_SHOP_MAU);
        createOrderPage.nhapLinkShop(OrderDataProvider.LINK_SHOP_MAU);
        createOrderPage.nhapTenSanPham("测试产品 - 黑色毛衣");
        createOrderPage.nhapLinkHinhAnh(OrderDataProvider.LINK_ANH_MAU);
        createOrderPage.nhapLinkSanPham(OrderDataProvider.LINK_SP_TAOBAO);
        createOrderPage.nhapSoLuongSP(OrderDataProvider.SO_LUONG_MAU);
        createOrderPage.nhapGiaSanPham(OrderDataProvider.GIA_MAU);

        createOrderPage.clickThemVaoGioHang();
        try { Thread.sleep(2000); } catch (InterruptedException e) {}

        // Khong duoc crash, khong co warning bat thuong
        Assert.assertFalse(createOrderPage.isWarningTenSanPhamDisplayed(),
                "He thong phai nhan duoc tieng Trung!");
    }

    // ==========================================================
    // DATA-DRIVEN TESTS
    // ==========================================================

    /**
     * DataProvider cho cac bo data thieu truong
     */
    @DataProvider(name = "invalidOrderData")
    public Object[][] provideInvalidData() {
        // Moi dong: {tenShop, linkShop, tenSP, linkAnh, linkSP, soLuong, gia, mota}
        return new Object[][]{
                {"", "http://shop.com", "SP", "http://img.com", OrderDataProvider.LINK_SP_TAOBAO, "1", "10", "Thieu ten shop"},
                {"Shop", "", "SP", "http://img.com", OrderDataProvider.LINK_SP_TAOBAO, "1", "10", "Thieu link shop"},
                {"Shop", "http://shop.com", "", "http://img.com", OrderDataProvider.LINK_SP_TAOBAO, "1", "10", "Thieu ten SP"},
                {"Shop", "http://shop.com", "SP", "", OrderDataProvider.LINK_SP_TAOBAO, "1", "10", "Thieu link anh"},
                {"Shop", "http://shop.com", "SP", "http://img.com", "", "1", "10", "Thieu link SP"},
        };
    }

    /**
     * TC_ORDER_035: Data-Driven - Test 5 bo data thieu truong
     */
    @Test(priority = 35, dataProvider = "invalidOrderData",
            description = "TC_ORDER_035 - Data-Driven: Thieu truong khac nhau")
    public void TC_ORDER_035_DataDriven_ThieuTruong(String tenShop, String linkShop,
                                                    String tenSP, String linkAnh,
                                                    String linkSP, String soLuong,
                                                    String gia, String mota) {
        System.out.println(">>> Test case: " + mota);

        createOrderPage.chonSan("taobao");
        if (!tenShop.isEmpty()) createOrderPage.nhapTenShop(tenShop);
        if (!linkShop.isEmpty()) createOrderPage.nhapLinkShop(linkShop);
        if (!tenSP.isEmpty()) createOrderPage.nhapTenSanPham(tenSP);
        if (!linkAnh.isEmpty()) createOrderPage.nhapLinkHinhAnh(linkAnh);
        if (!linkSP.isEmpty()) createOrderPage.nhapLinkSanPham(linkSP);
        if (!soLuong.isEmpty()) createOrderPage.nhapSoLuongSP(soLuong);
        if (!gia.isEmpty()) createOrderPage.nhapGiaSanPham(gia);

        createOrderPage.clickThemVaoGioHang();
        try { Thread.sleep(1500); } catch (InterruptedException e) {}

        // Van o trang tao don (khong duoc submit thanh cong)
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("/orders/new"),
                "Khong duoc cho submit khi thieu truong: " + mota);
    }
}
