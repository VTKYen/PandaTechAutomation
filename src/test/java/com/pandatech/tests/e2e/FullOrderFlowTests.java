package com.pandatech.tests.e2e;

import com.pandatech.base.BaseTest;
import com.pandatech.config.ConfigReader;
import com.pandatech.pages.accounting.AdminAccountingPage;
import com.pandatech.pages.auth.LoginPage;
import com.pandatech.pages.cart.CheckoutPage;
import com.pandatech.pages.cart.CreateOrderManualPage;
import com.pandatech.pages.cart.ShoppingCartPage;
import com.pandatech.pages.cart.components.CartShopComponent;
import com.pandatech.pages.common.HomePage;
import com.pandatech.pages.common.PaymentPinDialog;
import com.pandatech.pages.delivery.UserDeliveryPage;
import com.pandatech.pages.delivery.AdminDeliveryPage;
import com.pandatech.pages.order.AdminOrderDetailPage;
import com.pandatech.pages.order.user.OrderListPage;
import com.pandatech.pages.warehouse.AdminWarehousePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.time.Duration;
import java.util.List;

/**
 * Test E2E (End-to-End) luong don hang thuong.
 */
public class FullOrderFlowTests extends BaseTest {

    // ================================================================
    // DU LIEU TEST
    // ================================================================
    private static final String LINK_SP_1688  = "https://detail.1688.com/offer/824548703325.html?offerId=824548703325&spm=a260k.home2025.recommendpart.1";
    private static final String TEN_SHOP     = "E2E Test Shop";
    private static final String LINK_SHOP    = "https://shop.1688.com/shop/e2e-test-shop.html";
    private static final String TEN_SP       = "E2E SP 1688 Test";
    private static final String LINK_ANH     = "https://nhaphang-dev.pandatech.hilab.cloud/images/imageDefault.png";
    private static final String SO_LUONG     = "1";
    private static final String GIA_CNY      = "10";
    private static final String KICH_THUOC   = "M";
    private static final String MAU_SAC      = "Den";
    private static final String PAYMENT_PIN  = "123456";
    private static final String MA_DINGDAN   = "DINGDAN_E2E_" + System.currentTimeMillis();
    private static final String MA_VAN_DON   = "PKG_E2E_"     + System.currentTimeMillis();
    private static final String MA_BAO_LON   = "BAO_E2E_"     + System.currentTimeMillis();
    private static final String TONG_TIEN_CNY = "55";

    // ================================================================
    // LOCATOR DUNG CHUNG
    // ================================================================
    private static final By AVATAR = By.cssSelector("div.MuiAvatar-root.css-702w6r, div.MuiAvatar-root.MuiAvatar-circular");
    private static final By MENU_LOGOUT = By.xpath("//li[contains(@class,'css-64tffb') and .//*[@data-testid='LogoutIcon']] | //li[@role='menuitem' and .//*[@data-testid='LogoutIcon']] | //li[@role='menuitem' and contains(.,'Dang xuat')] | //li[@role='menuitem' and contains(.,'\\u0110\\u0103ng xu\\u1ea5t')]");
    private static final By BTN_DANG_KY = By.xpath("//button[contains(.,'\\u0110\\u0102NG K\\u00dd') or contains(.,'DANG KY')]");

    // ================================================================
    // TEST CHINH
    // ================================================================
    @Test(description = "TC_E2E_001: Full order flow hoan chinh", priority = 1)
    public void testFullOrderFlow() {
        String baseUrl = ConfigReader.get("base.url");

        // BUOC 1: LOGIN USER
        System.out.println("\n========== BUOC 1: LOGIN USER ==========");
        new HomePage(driver).clickDangKyDangNhap();
        new LoginPage(driver).dangNhap(ConfigReader.get("user.username"), ConfigReader.get("user.password"));
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(ExpectedConditions.urlContains("/homepage/"));
        System.out.println(">>> Login OK: " + ConfigReader.get("user.username"));

        // BUOC 2: KIEM TRA GIO HANG
        System.out.println("\n========== BUOC 2: KIEM TRA GIO HANG ==========");
        ShoppingCartPage cartPage = new ShoppingCartPage(driver);
        cartPage.navigateDirect();

        if (cartPage.hasItems() && !cartPage.isCartEmpty()) {
            System.out.println(">>> Gio hang DA CO hang -> skip tao thu cong");
        } else {
            // BUOC 3: GIO HANG RONG -> TAO DON THU CONG
            System.out.println("\n========== BUOC 3: TAO DON THU CONG ==========");
            CreateOrderManualPage createPage = new CreateOrderManualPage(driver);
            createPage.navigateTo();
            createPage.waitForPageLoad();
            createPage.chonSan("1688");
            createPage.nhapTenShop(TEN_SHOP);
            createPage.nhapLinkShop(LINK_SHOP);
            createPage.nhapTenSanPham(TEN_SP);
            createPage.nhapLinkHinhAnh(LINK_ANH);
            createPage.nhapLinkSanPham(LINK_SP_1688);
            createPage.nhapSoLuongSP(SO_LUONG);
            createPage.nhapGiaSanPham(GIA_CNY);
            createPage.nhapKichThuoc(KICH_THUOC);
            createPage.nhapMauSac(MAU_SAC);
            createPage.clickThemVaoGioHang();
            String toastText = createPage.getToastText();
            Assert.assertFalse(toastText.toLowerCase().contains("th\u1ea5t b\u1ea1i"), "FAIL Buoc 3: " + toastText);
            cartPage.navigateDirect();
        }

        // BUOC 4: GIO HANG - TICK CHON & CHON VAN CHUYEN
        System.out.println("\n========== BUOC 4: GIO HANG - TICK & VAN CHUYEN ==========");
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("div.MuiPaper-root.css-1me71jb")));
        CartShopComponent shop = cartPage.getShop(0);
        shop.check();
        chonVanChuyen();

        // BUOC 5: DAT HANG NGAY -> CHECKOUT
        System.out.println("\n========== BUOC 5: DAT HANG NGAY ==========");
        clickDatHangNgayPanelShop();
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(ExpectedConditions.urlContains("checkout"));

        // BUOC 6: CHECKOUT
        System.out.println("\n========== BUOC 6: CHECKOUT ==========");
        CheckoutPage checkoutPage = new CheckoutPage(driver);
        checkoutPage.waitForPageLoad();
        checkoutPage.clickDatHangNgay();
        Assert.assertTrue(checkoutPage.waitForConfirmPopup(), "FAIL B6: Popup xac nhan khong hien!");

        // BUOC 7: XAC NHAN DAT HANG
        System.out.println("\n========== BUOC 7: XAC NHAN ==========");
        checkoutPage.clickXacNhanTrongPopup();

        // BUOC 8: NHAP PIN
        System.out.println("\n========== BUOC 8: NHAP PIN ==========");
        PaymentPinDialog pin1 = new PaymentPinDialog(driver);
        Assert.assertTrue(pin1.waitForVisible(), "FAIL B8: Popup PIN khong hien!");
        pin1.nhapPinVaXacNhan(PAYMENT_PIN);

        // BUOC 9: LAY MA DON BANG CLIPBOARD
        System.out.println("\n========== BUOC 9: LAY MA DON TU /orders/ ==========");
        OrderListPage orderListPage = new OrderListPage(driver);
        Assert.assertTrue(orderListPage.waitForRedirectToOrderList(), "FAIL B9: Khong redirect /orders/");
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("p.css-1ii1xcr")));

        String maDon = layMaDonQiaClipboard();
        System.out.println(">>> Ma don vua tao: " + maDon);

        // BUOC 10: LOGOUT USER -> LOGIN ADMIN
        System.out.println("\n========== BUOC 10: LOGOUT USER / LOGIN ADMIN ==========");
        dangXuat(baseUrl);
        new HomePage(driver).clickDangKyDangNhap();
        new LoginPage(driver).dangNhap(ConfigReader.get("admin.username"), ConfigReader.get("admin.password"));
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(ExpectedConditions.urlContains("/admin/"));

        // BUOC 11: ADMIN - SEARCH MA DON -> VAO CHI TIET
        System.out.println("\n========== BUOC 11: ADMIN - TIM DON THEO MA ==========");
        driver.get(baseUrl + "admin/order/list/?sortBy=createdAt&sortOrder=desc&page=1&limit=10");
        By searchInput = By.cssSelector("input.css-1gt5iw7[placeholder]");
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(ExpectedConditions.elementToBeClickable(searchInput));
        WebElement searchBox = driver.findElement(searchInput);
        searchBox.click();
        searchBox.sendKeys(maDon);

        new WebDriverWait(driver, Duration.ofSeconds(15)).until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("div.css-lz06ge")));
        String orderId = layOrderIdTuMaDon(maDon);
        if (orderId.isEmpty()) orderId = layOrderIdDauTien();

        AdminOrderDetailPage orderDetail = new AdminOrderDetailPage(driver);
        orderDetail.navigateTo(baseUrl, orderId);

        // BUOC 12: CAP NHAT NHAN VIEN MUA HANG
        System.out.println("\n========== BUOC 12: CAP NHAT NHAN VIEN ==========");
        orderDetail.clickCapNhatNhanVien();
        orderDetail.waitForToastAndClose();

        // BUOC 13: THEM MA DINGDAN
        System.out.println("\n========== BUOC 13: THEM MA DINGDAN ==========");
        orderDetail.clickThemMaDingdan().taoMaDingdan(MA_DINGDAN);
        orderDetail.waitForToastAndClose();

        // BUOC 14: GUI YEU CAU THANH TOAN
        System.out.println("\n========== BUOC 14: YEU CAU THANH TOAN ==========");
        orderDetail.navigateTo(baseUrl, orderId);
        orderDetail.guiYeuCauThanhToan(TONG_TIEN_CNY);

        // BUOC 15: KE TOAN - DUYET LENH
        System.out.println("\n========== BUOC 15: KE TOAN - DUYET LENH ==========");
        AdminAccountingPage accounting = new AdminAccountingPage(driver);
        accounting.navigateTo(baseUrl);
        accounting.duyetLenhDauTien(maDon, 0);

        // BUOC 16: THEM KIEN HANG
        System.out.println("\n========== BUOC 16: THEM KIEN HANG ==========");
        orderDetail.navigateTo(baseUrl, orderId);
        orderDetail.themKienHang(MA_VAN_DON);
        orderDetail.waitForToastAndClose();

        // BUOC 17: KHO - TAO BAO LON & QUY TRINH TRANG THAI
        System.out.println("\n========== BUOC 17: TAO BAO LON ==========");
        AdminWarehousePage warehouse = new AdminWarehousePage(driver);
        warehouse.navigateToBaoLon(baseUrl);
        warehouse.taoMoiBaoLon(MA_BAO_LON, 0);
        warehouse.nhapMaKienVaoBao(MA_VAN_DON);

        warehouse.capNhatTrangThaiBao("Đóng (Locket)");
        warehouse.capNhatTrangThaiBao("Vận chuyển Quốc tế");
        warehouse.capNhatTrangThaiBao("Kho Việt Nam");
        warehouse.kiemTraKienTaiKhoVN(MA_VAN_DON);
        warehouse.capNhatTrangThaiBao("Hoàn thành");

        // BUOC 18: KHO - THEM KIEN LEN KE
        System.out.println("\n========== BUOC 18: THEM KIEN LEN KE ==========");
        warehouse.navigateToHangChuaLenKe(baseUrl);
        warehouse.themKienVaoKe(MA_VAN_DON, "A1");

        // BUOC 19: LOGOUT ADMIN -> LOGIN USER
        System.out.println("\n========== BUOC 19: LOGOUT ADMIN / LOGIN USER ==========");
        dangXuat(baseUrl);
        new HomePage(driver).clickDangKyDangNhap();
        new LoginPage(driver).dangNhap(ConfigReader.get("user.username"), ConfigReader.get("user.password"));
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(ExpectedConditions.urlContains("/homepage/"));

        // BUOC 20: VAO MENU TAO PHIEU GIAO HANG & THANH TOAN DON
        System.out.println("\n========== BUOC 20: TAO PHIEU GIAO HANG & THANH TOAN ==========");
        UserDeliveryPage delivery = new UserDeliveryPage(driver);

        // 1. Click menu và tìm đơn
        delivery.navigateViaMenu()
                .timKiemDonHang(maDon)
                .clickThanhToanTrongBang()
                .clickThanhToanNgay();

        // 2. Nhập OTP thanh toán đơn
        PaymentPinDialog pin2 = new PaymentPinDialog(driver);
        if (pin2.waitForVisible()) {
            pin2.nhapPinVaXacNhan(PAYMENT_PIN);
            delivery.waitForToast(5);
            System.out.println(">>> Da thanh toan don thanh cong");
        }

        // 3. Tick chọn đơn và chuyển sang trang cấu hình yêu cầu giao
        delivery.tickChonDonHang()
                .clickTaoYeuCauGiaoHangStep1();

        // 4. Điền thông tin giao hàng
        delivery.chonHinhThucGiaoHang("Tiết kiệm")
                .chonKenhGiaoHang("XE TẢI")
                .chonThanhToanQuaVi()
                .clickTaoYeuCauGiaoHangStep2();

        // 5. Nhập OTP xác nhận tạo yêu cầu giao
        if (pin2.waitForVisible()) {
            pin2.nhapPinVaXacNhan(PAYMENT_PIN);
            String toastGiaoHang = delivery.waitForToast(10);
            System.out.println(">>> Toast tao yeu cau giao hang: " + toastGiaoHang);
        }
        // BUOC 21: LOGOUT USER -> LOGIN ADMIN (LAN 2)
        System.out.println("\n========== BUOC 21: LOGOUT USER / LOGIN ADMIN (XU LY GIAO HANG) ==========");
        dangXuat(baseUrl);
        new HomePage(driver).clickDangKyDangNhap();
        new LoginPage(driver).dangNhap(ConfigReader.get("admin.username"), ConfigReader.get("admin.password"));
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(ExpectedConditions.urlContains("/admin/"));

        // BUOC 22: QUAN LY GIAO HANG (ADMIN) -> TAO PHIEU XUAT -> DOI TRANG THAI
        System.out.println("\n========== BUOC 22: ADMIN GIAO HANG -> XUAT KHO -> HOAN THANH ==========");
        AdminDeliveryPage adminDelivery = new AdminDeliveryPage(driver);

        adminDelivery.navigateViaMenu(baseUrl)
                .timKiemVaVaoChiTiet(maDon)
                .taoPhieuXuatKho()
                .capNhatTrangThai("in_progress", "Đang giao hàng")
                .capNhatTrangThai("shipped", "Đã nhận");


        System.out.println("\n========== TC_E2E_001 FULL FLOW PASSED! ==========");
    }

    // ================================================================
    // HELPER METHODS
    // ================================================================
    private String layMaDonQiaClipboard() {
        try {
            java.awt.datatransfer.StringSelection ss = new java.awt.datatransfer.StringSelection("");
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(ss, null);

            By copyIcon = By.cssSelector("p.css-1ii1xcr img[alt='copy']");
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.presenceOfElementLocated(copyIcon));
            List<WebElement> icons = driver.findElements(copyIcon);
            if (!icons.isEmpty()) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click()", icons.get(0));
                Thread.sleep(800);
            }

            String clipboard = (String) Toolkit.getDefaultToolkit().getSystemClipboard().getData(DataFlavor.stringFlavor);
            if (clipboard != null && !clipboard.isEmpty()) {
                return clipboard.trim().startsWith("#") ? clipboard.trim().substring(1) : clipboard.trim();
            }
        } catch (Exception e) {
            System.err.println(">>> WARN clipboard: " + e.getMessage());
        }

        try {
            WebElement el = driver.findElement(By.cssSelector("p.css-1ii1xcr"));
            String raw = el.getText().trim();
            return raw.startsWith("#") ? raw.substring(1) : raw;
        } catch (Exception e) {
            return "";
        }
    }

    private String layOrderIdTuMaDon(String maDon) {
        try {
            if (maDon == null || maDon.isEmpty()) return "";
            String withHash = "#" + maDon;
            List<WebElement> cards = driver.findElements(By.cssSelector("div.css-lz06ge"));
            for (WebElement card : cards) {
                String text = card.getText();
                if (text.contains(maDon) || text.contains(withHash)) {
                    List<WebElement> links = card.findElements(By.cssSelector("button.css-1irlwd3 a[href*='/admin/order/list/']"));
                    if (!links.isEmpty()) {
                        return extractIdFromHref(links.get(0).getAttribute("href"));
                    }
                }
            }
        } catch (Exception e) {
            System.err.println(">>> WARN layOrderIdTuMaDon: " + e.getMessage());
        }
        return "";
    }

    private String layOrderIdDauTien() {
        try {
            By link = By.cssSelector("button.css-1irlwd3 a[href*='/admin/order/list/']");
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.presenceOfAllElementsLocatedBy(link));
            List<WebElement> links = driver.findElements(link);
            if (!links.isEmpty()) return extractIdFromHref(links.get(0).getAttribute("href"));
        } catch (Exception e) {
            System.err.println(">>> WARN layOrderIdDauTien: " + e.getMessage());
        }
        return "";
    }

    private String extractIdFromHref(String href) {
        if (href == null || href.isEmpty()) return "";
        String[] parts = href.split("/");
        for (int i = parts.length - 1; i >= 0; i--) {
            String p = parts[i].trim();
            if (!p.isEmpty() && !p.equals("list") && !p.equals("order") && !p.equals("admin") && !p.contains("?")) {
                return p;
            }
        }
        return "";
    }

    private void dangXuat(String baseUrl) {
        WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(10));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        try {
            // 1. Dùng JS để ép click vào Avatar, tránh lỗi bị che khuất (Intercepted)
            WebElement avatar = w.until(ExpectedConditions.presenceOfElementLocated(AVATAR));
            js.executeScript("arguments[0].click();", avatar);
            System.out.println(">>> Click Avatar bang JS");
            Thread.sleep(1000); // Đợi menu bung ra

            // 2. Dùng JS để click nút Đăng xuất
            WebElement menuLogout = w.until(ExpectedConditions.presenceOfElementLocated(MENU_LOGOUT));
            js.executeScript("arguments[0].click();", menuLogout);
            System.out.println(">>> Click Dang xuat bang JS");
            Thread.sleep(1500); // Đợi API xử lý đăng xuất

        } catch (Exception e) {
            System.err.println(">>> WARN Logout: " + e.getMessage());
        }

        // 3. Điều hướng về trang chủ
        driver.get(baseUrl);
    }

    private void chonVanChuyen() {
        try {
            WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(10));
            w.until(ExpectedConditions.elementToBeClickable(By.id("demo-simple-select"))).click();
            w.until(ExpectedConditions.elementToBeClickable(By.cssSelector("li[data-value='68748fafc1e304aae66d42e6']"))).click();
            w.until(ExpectedConditions.attributeToBe(By.id("demo-simple-select"), "aria-expanded", "false"));
        } catch (Exception e) {
            System.err.println(">>> WARN van chuyen: " + e.getMessage());
        }
    }

    private void clickDatHangNgayPanelShop() {
        WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(10));
        try {
            w.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button.css-17pcrp8"))).click();
            return;
        } catch (Exception ignored) {}
        try {
            List<WebElement> btns = driver.findElements(By.xpath("//button[normalize-space(.)='\u0110\u1eb7t h\u00e0ng ngay']"));
            if (!btns.isEmpty()) {
                btns.get(0).click();
                return;
            }
        } catch (Exception ignored) {}
        w.until(ExpectedConditions.elementToBeClickable(By.cssSelector("div.MuiPaper-root.css-nj2de6 button.css-1r7ziji"))).click();
    }
}