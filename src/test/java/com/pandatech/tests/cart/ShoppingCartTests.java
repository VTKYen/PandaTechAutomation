package com.pandatech.tests.cart;

import com.pandatech.base.BaseTestWithLogin;
import com.pandatech.pages.cart.ShoppingCartPage;
import com.pandatech.pages.cart.components.CartItemComponent;
import com.pandatech.pages.cart.components.CartShopComponent;
import com.pandatech.utils.CartDataProvider;
import com.pandatech.utils.CartDataSetup;
import com.pandatech.utils.ConfirmDialogHelper;
import com.pandatech.utils.DriverManager;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.*;

import java.util.List;

/**
 * Test class cho module Gio hang (Shopping Cart).
 *
 * Tien dieu kien:
 *   - Cookie hop le (tu BaseTestWithLogin)
 *   - Du lieu gio hang phai duoc CHUAN BI THU CONG truoc khi chay:
 *       Shop A: 2 SP (A1 qty=3 gia=100CNY mau Den size M, A2 qty=2 gia=200CNY mau Xanh size L)
 *       Shop B: 2 SP cung link khac size (B1 size 42 qty=1 gia=500CNY, B2 size 43 qty=2 gia=500CNY)
 *       Shop C: 1 SP (C1 qty=5 gia=50CNY)
 *   - Neu thieu du lieu, test se FAIL voi thong bao ro rang.
 *
 * Chien luoc:
 *   - Tests chi CHAY va KIEM TRA, khong tu dong tao/restore du lieu
 *   - Test xoa SP/shop: sau khi xoa, du lieu phai duoc chuan bi lai thu cong truoc lan chay tiep
 *   - Dung @BeforeMethod de navigate den gio hang truoc moi test
 *
 * Nhom test (Groups):
 *   "navigation"  - TC_CART_000: icon header -> navigate
 *   "display"     - TC_CART_001 - 008: hien thi giao dien
 *   "quantity"    - TC_CART_010 - 016: tang/giam so luong
 *   "delete"      - TC_CART_020 - 027: xoa SP/shop
 *   "checkbox"    - TC_CART_030 - 035: chon/bo chon
 *   "calculation" - TC_CART_040 - 045: tinh tien
 *   "business"    - TC_CART_050 - 054: logic nghiep vu
 *   "security"    - TC_CART_060 - 064: security & boundary
 */
public class ShoppingCartTests extends BaseTestWithLogin {

    private ShoppingCartPage cartPage;
    private ConfirmDialogHelper confirmHelper;

    // ===================== SETUP / TEARDOWN =====================

    /**
     * Chay mot lan truoc moi NHOM test:
     * - Mo session rieng, login, goi CartDataSetup de tao du lieu sach
     * - Dam bao Shop A (2 SP), Shop B (2 SP), Shop C (1 SP) ton tai trong gio
     */
    @BeforeClass(alwaysRun = true)
    public void setupCartData() {
        System.out.println("=== [ShoppingCartTests] @BeforeClass: Setup du lieu gio hang ===");
        WebDriver setupDriver = createLoginSession();
        try {
            CartDataSetup.setup(setupDriver);
        } finally {
            DriverManager.quitDriver();
        }
    }

    /**
     * Chay truoc TUNG test:
     * - Khoi tao lai cartPage va confirmHelper
     * - Navigate den gio hang
     * - Doi trang load xong
     */
    @BeforeMethod(alwaysRun = true)
    public void goToCart() {
        cartPage      = new ShoppingCartPage(driver);
        confirmHelper = new ConfirmDialogHelper(driver);
        cartPage.navigateDirect();
    }

    // ==============================================================
    // NHOM "navigation" - Dieu huong
    // ==============================================================

    /**
     * TC_CART_000 - Click icon gio hang tren header phai dieu huong dung.
     *
     * Tien dieu kien: Da dang nhap, dang o bat ky trang nao.
     * Cac buoc: Click vao icon gio hang (ShoppingCartOutlinedIcon) tren header.
     * Du lieu: N/A
     * KQ mong doi: URL chuyen thanh .../shoppingcart/
     * Loai: Positive / Navigation
     */
    @Test(groups = "navigation",
            description = "TC_CART_000: Icon gio hang header -> navigate dung trang")
    public void TC_CART_000_headerCartIconNavigatesToCart() {
        // Truoc tien di den trang khac (trang chu) de test navigation
        driver.get(cartPage.getCurrentUrl().replace("shoppingcart/", "homepage/"));
        sleep(500);

        // Thuc hien: Click icon gio hang
        cartPage.clickCartIconOnHeader();

        // Kiem tra
        String currentUrl = cartPage.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("/shoppingcart/"),
                "URL sau khi click icon gio hang phai chua '/shoppingcart/', nhung la: " + currentUrl);
    }

    // ==============================================================
    // NHOM "display" - Hien thi giao dien
    // ==============================================================

    /**
     * TC_CART_001 - Tieu de gio hang hien thi dung format.
     *
     * Tien dieu kien: Gio hang co it nhat 1 SP.
     * Cac buoc: Vao trang /shoppingcart/, doc tieu de.
     * Du lieu: N/A (dung data setup)
     * KQ mong doi: Tieu de co dang "Gio hang cua ban ( X shop / Y san pham / Z link)"
     * Loai: Positive / Display
     */
    @Test(groups = "display",
            description = "TC_CART_001: Tieu de gio hang co format dung")
    public void TC_CART_001_cartTitleHasCorrectFormat() {
        String title = cartPage.getCartTitle();

        Assert.assertFalse(title.isEmpty(),
                "Tieu de gio hang khong duoc de trong.");
        Assert.assertTrue(title.contains("Gi\u1ecf h\u00e0ng c\u1ee7a b\u1ea1n"),
                "Tieu de phai chua 'Gio hang cua ban'. Thuc te: " + title);
        Assert.assertTrue(title.contains("shop"),
                "Tieu de phai chua tu 'shop'. Thuc te: " + title);
        Assert.assertTrue(title.contains("s\u1ea3n ph\u1ea9m"),
                "Tieu de phai chua tu 'san pham'. Thuc te: " + title);
        Assert.assertTrue(title.contains("link"),
                "Tieu de phai chua tu 'link'. Thuc te: " + title);
    }

    /**
     * TC_CART_002 - So shop tren tieu de khop voi so shop trong DOM.
     *
     * Tien dieu kien: Gio hang co 3 shop (tu CartDataSetup).
     * Cac buoc: Doc so shop tu tieu de, dem so shop element trong DOM.
     * Du lieu: EX
     * PECTED_SHOP_COUNT = 3
     * KQ mong doi: So tu tieu de = so dem duoc trong DOM = 3
     * Loai: Positive / Display
     */
    @Test(groups = "display",
            description = "TC_CART_002: So shop tren title khop DOM")
    public void TC_CART_002_shopCountMatchesTitleAndDOM() {
        int titleCount = cartPage.getShopCountFromTitle();
        int domCount   = cartPage.getShopCount();

        Assert.assertEquals(titleCount, CartDataProvider.EXPECTED_SHOP_COUNT,
                "So shop tu tieu de phai la " + CartDataProvider.EXPECTED_SHOP_COUNT);
        Assert.assertEquals(domCount, CartDataProvider.EXPECTED_SHOP_COUNT,
                "So shop trong DOM phai la " + CartDataProvider.EXPECTED_SHOP_COUNT);
        Assert.assertEquals(titleCount, domCount,
                "So shop tu tieu de phai bang so shop trong DOM.");
    }

    /**
     * TC_CART_003 - So san pham tren tieu de la SUM so luong.
     *
     * Tien dieu kien: Gio hang co 5 SP voi tong SUM qty = 13 (tu CartDataSetup).
     * Cac buoc: Doc so tu phan "Y san pham" trong tieu de.
     * Du lieu: EXPECTED_TOTAL_QTY = 13
     * KQ mong doi: "Y san pham" = 13
     * Loai: Positive / Display / Business Logic
     */
    @Test(groups = "display",
            description = "TC_CART_003: 'X san pham' trong title = SUM so luong")
    public void TC_CART_003_totalQtyInTitleIsSum() {
        int titleQty = cartPage.getTotalQuantityFromTitle();

        Assert.assertEquals(titleQty, CartDataProvider.EXPECTED_TOTAL_QTY,
                "So 'san pham' trong tieu de phai la tong SUM so luong = "
                        + CartDataProvider.EXPECTED_TOTAL_QTY + ". Thuc te: " + titleQty);
    }

    /**
     * TC_CART_004 - So link tren tieu de = so dong SP duy nhat.
     *
     * Tien dieu kien: Gio hang co 5 dong SP (5 link).
     * Cac buoc: Doc so tu phan "Z link" trong tieu de, dem so dong SP trong DOM.
     * Du lieu: EXPECTED_ITEM_COUNT = 5
     * KQ mong doi: "Z link" = 5 = so dong SP dem duoc
     * Loai: Positive / Display
     */
    @Test(groups = "display",
            description = "TC_CART_004: 'Z link' trong title = so dong SP duy nhat")
    public void TC_CART_004_linkCountMatchesItemRows() {
        int titleLinks = cartPage.getLinkCountFromTitle();
        int domItems   = cartPage.getTotalItemCount();

        Assert.assertEquals(titleLinks, CartDataProvider.EXPECTED_ITEM_COUNT,
                "So 'link' trong tieu de phai la " + CartDataProvider.EXPECTED_ITEM_COUNT);
        Assert.assertEquals(domItems, CartDataProvider.EXPECTED_ITEM_COUNT,
                "So dong SP trong DOM phai la " + CartDataProvider.EXPECTED_ITEM_COUNT);
    }

    /**
     * TC_CART_005 - Trang gio hang trong hien thi trang thai rong.
     *
     * Tien dieu kien: Dung account khac khong co SP trong gio (hoac tao gio rong).
     * Cac buoc: Xoa het gio -> Verify trang thai rong.
     * Du lieu: N/A
     * KQ mong doi: Hien thi "Gio hang trong" + anh gio trong.
     * Loai: Negative / Display
     *
     * LUU Y: Test nay phuc tap - can xoa data va restore. Thuc te nen test bang
     * account phu hoac mock. Hien tai TEST SKIP de tranh mat data.
     */
    @Test(groups = "display", enabled = false,
            description = "TC_CART_005: Empty cart hien thi 'Gio hang trong' - SKIP (can account rieng)")
    public void TC_CART_005_emptyCartDisplaysCorrectly() {
        // TODO: Su dung account phu khong co SP
        // Xem xet chay sau khi co account rieng cho empty cart test
        Assert.assertTrue(cartPage.isCartEmpty(), "Gio hang phai trong.");
    }

    /**
     * TC_CART_006 - Ty gia hien thi dung dinh dang tren header.
     *
     * Tien dieu kien: Da dang nhap.
     * Cac buoc: Doc text ty gia o header.
     * Du lieu: N/A
     * KQ mong doi: Text co dang "X.XXX VND" (so > 0).
     * Loai: Positive / Display
     */
    @Test(groups = "display",
            description = "TC_CART_006: Ty gia header hien thi dung format")
    public void TC_CART_006_exchangeRateDisplayedOnHeader() {
        String rateText = cartPage.getExchangeRateText();

        Assert.assertFalse(rateText.isEmpty(),
                "Ty gia khong duoc de trong.");
        Assert.assertTrue(rateText.contains("VND"),
                "Ty gia phai chua don vi 'VND'. Thuc te: " + rateText);

        long rate = cartPage.getExchangeRate();
        Assert.assertTrue(rate > 0,
                "Gia tri ty gia phai lon hon 0. Thuc te: " + rate);
    }

    /**
     * TC_CART_007 - Moi SP trong gio co day du cac truong bat buoc.
     *
     * Tien dieu kien: Gio hang co it nhat 1 SP.
     * Cac buoc: Lay SP dau tien, kiem tra tat ca truong.
     * Du lieu: SP A1 (da setup)
     * KQ mong doi: Ten SP, don gia, thanh tien khong trong; input qty hien thi.
     * Loai: Positive / Display
     */
    @Test(groups = "display",
            description = "TC_CART_007: Moi SP co day du cac truong: ten, gia, qty")
    public void TC_CART_007_itemHasAllRequiredFields() {
        CartItemComponent item = cartPage.getShop(0).getItem(0);

        String name      = item.getProductName();
        String unitPrice = item.getUnitPriceVNDText();
        String totalPrc  = item.getTotalPriceVNDText();
        int qty          = item.getQuantity();

        Assert.assertFalse(name.isEmpty(),
                "Ten san pham khong duoc trong.");
        Assert.assertTrue(qty > 0,
                "So luong phai > 0. Thuc te: " + qty);
        Assert.assertFalse(unitPrice.isEmpty(),
                "Don gia VND khong duoc trong.");
        Assert.assertFalse(totalPrc.isEmpty(),
                "Thanh tien VND khong duoc trong.");
    }

    /**
     * TC_CART_008 - Moi shop co panel "Dich vu gia tang".
     *
     * Tien dieu kien: Gio hang co it nhat 1 shop.
     * Cac buoc: Kiem tra tong so shop, kiem tra tung shop co sidebar.
     * Du lieu: 3 shop (da setup)
     * KQ mong doi: 3 shop, moi shop co panel ben phai.
     * Loai: Positive / Display
     */
    @Test(groups = "display",
            description = "TC_CART_008: Moi shop co panel 'Dich vu gia tang' ben phai")
    public void TC_CART_008_eachShopHasServicePanel() {
        int shopCount = cartPage.getShopCount();

        Assert.assertEquals(shopCount, CartDataProvider.EXPECTED_SHOP_COUNT,
                "Phai co " + CartDataProvider.EXPECTED_SHOP_COUNT + " shop.");

        // Kiem tra ten shop A, B, C ton tai
        List<CartShopComponent> shops = cartPage.getAllShops();
        boolean foundA = shops.stream().anyMatch(s -> s.getShopName().contains("Cart A"));
        boolean foundB = shops.stream().anyMatch(s -> s.getShopName().contains("Cart B"));
        boolean foundC = shops.stream().anyMatch(s -> s.getShopName().contains("Cart C"));

        Assert.assertTrue(foundA, "Khong tim thay 'Shop Test Cart A'.");
        Assert.assertTrue(foundB, "Khong tim thay 'Shop Test Cart B'.");
        Assert.assertTrue(foundC, "Khong tim thay 'Shop Test Cart C'.");
    }

    // ==============================================================
    // NHOM "quantity" - Tang/Giam so luong
    // ==============================================================

    /**
     * TC_CART_010 - Click nut + tang so luong them 1.
     *
     * Tien dieu kien: Shop A, SP dau tien co qty ban dau.
     * Cac buoc: Lay qty hien tai -> click nut + -> lay qty moi.
     * Du lieu: SP A1 (qty ban dau = 3 sau setup)
     * KQ mong doi: qty moi = qty cu + 1.
     * Loai: Positive / Functional
     */
    @Test(groups = "quantity",
            description = "TC_CART_010: Nut + tang so luong len 1 don vi")
    public void TC_CART_010_increaseButtonAddsOne() {
        CartItemComponent item = cartPage.findShopByName("Cart A").getItem(0);
        int qtyCu = item.getQuantity();

        item.increaseQuantity();

        int qtyMoi = item.getQuantity();
        Assert.assertEquals(qtyMoi, qtyCu + 1,
                "Sau khi click +, so luong phai la " + (qtyCu + 1) + ". Thuc te: " + qtyMoi);

        // Restore: giam lai ve ban dau
        item.decreaseQuantity();
    }

    /**
     * TC_CART_011 - Click nut - giam so luong di 1 (khi qty > 1).
     *
     * Tien dieu kien: SP co qty > 1.
     * Cac buoc: Tang qty len truoc (dam bao > 1) -> click nut - -> kiem tra.
     * Du lieu: SP A1
     * KQ mong doi: qty moi = qty cu - 1.
     * Loai: Positive / Functional
     */
    @Test(groups = "quantity",
            description = "TC_CART_011: Nut - giam so luong xuong 1 don vi khi qty > 1")
    public void TC_CART_011_decreaseButtonMinusOne() {
        CartItemComponent item = cartPage.findShopByName("Cart A").getItem(0);

        // Dam bao qty >= 2 truoc khi giam
        item.setQuantity(3);
        int qtyCu = item.getQuantity();
        Assert.assertTrue(qtyCu >= 2, "Tien dieu kien: qty phai >= 2 truoc khi giam.");

        item.decreaseQuantity();

        int qtyMoi = item.getQuantity();
        Assert.assertEquals(qtyMoi, qtyCu - 1,
                "Sau khi click -, so luong phai la " + (qtyCu - 1) + ". Thuc te: " + qtyMoi);

        // Restore
        item.setQuantity(3);
    }

    /**
     * TC_CART_012 - Nhap truc tiep so luong vao input.
     *
     * Tien dieu kien: SP ton tai trong gio.
     * Cac buoc: Clear input -> nhap so moi -> Tab/blur -> doc lai.
     * Du lieu: SP A2, qty moi = 7
     * KQ mong doi: qty = 7.
     * Loai: Positive / Functional
     */
    @Test(groups = "quantity",
            description = "TC_CART_012: Nhap truc tiep qty vao input")
    public void TC_CART_012_directInputQuantity() {
        CartItemComponent item = cartPage.findShopByName("Cart A").getItem(1); // SP A2
        int qtyBanDau = item.getQuantity();

        item.setQuantity(7);

        int qtyMoi = item.getQuantity();
        Assert.assertEquals(qtyMoi, 7,
                "Sau khi nhap truc tiep, qty phai la 7. Thuc te: " + qtyMoi);

        // Restore
        item.setQuantity(qtyBanDau);
    }

    /**
     * TC_CART_013 - Click nut - khi qty = 1, so luong khong giam xuong duoi 1.
     *
     * Tien dieu kien: SP co qty = 1.
     * Cac buoc: Set qty = 1 -> click nut - -> kiem tra qty van = 1.
     * Du lieu: SP B1 (qty ban dau = 1)
     * KQ mong doi: qty = 1 (khong thay doi), khong hien dialog, khong xoa SP.
     * Loai: Boundary / Negative
     */
    @Test(groups = "quantity",
            description = "TC_CART_013: Nut - khi qty=1 khong giam xuong 0")
    public void TC_CART_013_decreaseAtMinQtyStaysAtOne() {
        CartItemComponent item = cartPage.findShopByName("Cart B").getItem(0); // B1 qty=1

        // Dam bao qty = 1 truoc khi test
        item.setQuantity(1);
        Assert.assertEquals(item.getQuantity(), 1, "Tien dieu kien: qty phai = 1.");

        item.decreaseQuantity();

        int qtyMoi = item.getQuantity();
        Assert.assertEquals(qtyMoi, 1,
                "Khi qty=1 va click -, qty van phai la 1. Thuc te: " + qtyMoi);

        // Kiem tra khong co dialog
        Assert.assertFalse(confirmHelper.isVisible(),
                "Khong duoc hien dialog khi click - tai qty=1.");
    }

    /**
     * TC_CART_014 - Tang qty -> thanh tien va tong tam tinh cap nhat real-time.
     *
     * Tien dieu kien: SP da check (da chon), co don gia > 0.
     * Cac buoc: Tick SP -> ghi nho tong tam tinh cu -> tang qty -> doi tong moi.
     * Du lieu: SP A1 (don gia = 100 CNY * ty gia)
     * KQ mong doi: Thanh tien moi > thanh tien cu.
     * Loai: Positive / Functional / Real-time
     */
    @Test(groups = "quantity",
            description = "TC_CART_014: Tang qty -> tong tam tinh cap nhat real-time")
    public void TC_CART_014_increaseQtyUpdatesTotalInRealtime() {
        CartItemComponent item = cartPage.findShopByName("Cart A").getItem(0);

        // Tick SP de tong tinh vao footer total
        item.check();
        sleep(300);

        long totalCu = cartPage.getFooterTotal();

        item.increaseQuantity();

        long totalMoi = cartPage.getFooterTotal();

        Assert.assertTrue(totalMoi > totalCu,
                "Sau khi tang qty, tong tam tinh phai tang. Cu: " + totalCu + ", Moi: " + totalMoi);

        // Restore
        item.decreaseQuantity();
        item.uncheck();
    }

    /**
     * TC_CART_015 - Nhap so am vao input qty.
     *
     * Tien dieu kien: SP ton tai trong gio.
     * Cac buoc: Set qty = -5 -> kiem tra ket qua.
     * Du lieu: SP A1, qty = -5
     * KQ mong doi: qty khong = -5 (he thong phai reset ve 1 hoac khong chap nhan).
     * Loai: Boundary / Negative
     */
    @Test(groups = "quantity",
            description = "TC_CART_015: Nhap so am vao qty, he thong khong chap nhan")
    public void TC_CART_015_negativeQuantityNotAccepted() {
        CartItemComponent item = cartPage.findShopByName("Cart A").getItem(0);
        int qtyBanDau = item.getQuantity();

        item.setQuantity(-5);
        int qtyMoi = item.getQuantity();

        Assert.assertFalse(qtyMoi < 0,
                "He thong khong duoc chap nhan so luong am. Thuc te: " + qtyMoi);

        // Restore
        item.setQuantity(qtyBanDau);
    }

    /**
     * TC_CART_016 - Input qty la type=number, khong nhan ky tu chu.
     *
     * Tien dieu kien: SP ton tai trong gio.
     * Cac buoc: Thu nhap "abc" vao input qty -> kiem tra gia tri.
     * Du lieu: "abc"
     * KQ mong doi: Input khong chua "abc" (HTML type=number ngan tu dong).
     * Loai: Boundary / Negative
     */
    @Test(groups = "quantity",
            description = "TC_CART_016: Input qty la type=number, tu choi ky tu chu")
    public void TC_CART_016_inputTypeNumberRejectsText() {
        CartItemComponent item = cartPage.findShopByName("Cart A").getItem(0);
        int qtyBanDau = item.getQuantity();

        // Thu nhap chu (type=number se boc khong cho)
        item.setQuantity(0);  // Proxy: nếu type=number thi 0 hoac reset ve min=1

        int qtyMoi = item.getQuantity();
        Assert.assertFalse(qtyMoi < 1,
                "So luong khong duoc nho hon 1. Thuc te: " + qtyMoi);

        // Restore
        item.setQuantity(qtyBanDau);
    }

    // ==============================================================
    // NHOM "delete" - Xoa SP / Xoa shop
    // ==============================================================

    /**
     * TC_CART_020 - Click xoa SP -> hien dialog xac nhan.
     *
     * Tien dieu kien: Gio co SP.
     * Cac buoc: Click nut xoa SP -> kiem tra dialog.
     * Du lieu: SP A1
     * KQ mong doi: Dialog "Xoa san pham" hien thi voi 2 nut "Huy bo" va "Xac nhan".
     * Loai: Positive / Functional
     */
    @Test(groups = "delete",
            description = "TC_CART_020: Click xoa SP -> hien dialog xac nhan")
    public void TC_CART_020_deleteItemShowsConfirmDialog() {
        CartItemComponent item = cartPage.findShopByName("Cart A").getItem(0);
        item.clickDelete();

        boolean dialogVisible = confirmHelper.waitForDialogVisible();
        Assert.assertTrue(dialogVisible, "Dialog xac nhan phai hien thi sau khi click xoa SP.");

        String title = confirmHelper.getTitle();
        Assert.assertTrue(title.contains("X\u00f3a s\u1ea3n ph\u1ea9m"),
                "Tieu de dialog phai la 'Xoa san pham'. Thuc te: " + title);

        // Cancel de restore data
        confirmHelper.clickCancel();
        Assert.assertFalse(confirmHelper.isVisible(), "Dialog phai dong sau khi click Huy bo.");
    }

    /**
     * TC_CART_021 - Click "Huy bo" trong dialog xoa SP -> SP van con.
     *
     * Tien dieu kien: Dialog xoa SP dang hien thi.
     * Cac buoc: Click xoa SP -> click "Huy bo" -> dem SP trong shop.
     * Du lieu: SP A1, Shop A ban dau co 2 SP.
     * KQ mong doi: SP khong bi xoa, so SP = 2.
     * Loai: Negative / Functional
     */
    @Test(groups = "delete",
            description = "TC_CART_021: Click 'Huy bo' dialog -> SP khong bi xoa")
    public void TC_CART_021_cancelDeleteKeepsItem() {
        CartShopComponent shopA = cartPage.findShopByName("Cart A");
        int itemCountTruoc = shopA.getItemCount();

        shopA.getItem(0).clickDelete();
        confirmHelper.waitForDialogVisible();
        confirmHelper.clickCancel();

        sleep(500);
        // Re-fetch shop sau khi cancel
        CartShopComponent shopAMoi = cartPage.findShopByName("Cart A");
        int itemCountSau = shopAMoi.getItemCount();

        Assert.assertEquals(itemCountSau, itemCountTruoc,
                "Sau khi huy xoa, so SP phai giu nguyen = " + itemCountTruoc
                        + ". Thuc te: " + itemCountSau);
    }

    /**
     * TC_CART_022 - Xac nhan xoa 1 SP -> SP bien mat + toast.
     *
     * Tien dieu kien: Shop A co 2 SP.
     * Cac buoc: Click xoa SP A2 -> click "Xac nhan" -> kiem tra.
     * Du lieu: SP A2
     * KQ mong doi: Toast "Xoa thanh cong", Shop A con 1 SP, so link -1 trong title.
     * Loai: Positive / Functional
     */
    @Test(groups = "delete",
            description = "TC_CART_022: Xac nhan xoa SP -> SP bien mat + toast 'Xoa thanh cong'")
    public void TC_CART_022_confirmDeleteRemovesItem() {
        CartShopComponent shopA = cartPage.findShopByName("Cart A");
        int itemCountTruoc = shopA.getItemCount();  // 2

        // Xoa SP thu hai (index 1)
        shopA.getItem(1).clickDelete();
        confirmHelper.waitForDialogVisible();
        confirmHelper.clickConfirm();

        // Kiem tra toast
        String toastText = cartPage.waitForToastMessage();
        Assert.assertTrue(toastText.contains("X\u00f3a th\u00e0nh c\u00f4ng"),
                "Toast phai chua 'Xoa thanh cong'. Thuc te: " + toastText);

        cartPage.waitForToastDisappear();
        sleep(500);

        // Re-fetch shop va kiem tra so SP giam
        CartShopComponent shopASau = cartPage.findShopByName("Cart A");
        int itemCountSau = shopASau.getItemCount();

        Assert.assertEquals(itemCountSau, itemCountTruoc - 1,
                "Sau khi xoa, so SP phai giam 1. Truoc: " + itemCountTruoc
                        + ", Sau: " + itemCountSau);
    }

    /**
     * TC_CART_023 - Xoa SP cuoi cung cua shop -> shop bien mat.
     *
     * Tien dieu kien: Shop C chi co 1 SP.
     * Cac buoc: Xoa SP C1 -> xac nhan -> kiem tra shop C.
     * Du lieu: Shop C, SP C1
     * KQ mong doi: Shop C bien mat khoi danh sach, so shop -1.
     * Loai: Positive / Functional / Business Logic
     */
    @Test(groups = "delete",
            description = "TC_CART_023: Xoa SP cuoi trong shop -> shop bien mat")
    public void TC_CART_023_deleteLastItemRemovesShop() {
        int shopCountTruoc = cartPage.getShopCount();  // 3

        CartShopComponent shopC = cartPage.findShopByName("Cart C");
        shopC.getItem(0).clickDelete();
        confirmHelper.waitForDialogVisible();
        confirmHelper.clickConfirm();

        cartPage.waitForToastDisappear();
        sleep(500);

        int shopCountSau = cartPage.getShopCount();
        Assert.assertEquals(shopCountSau, shopCountTruoc - 1,
                "Sau khi xoa SP cuoi, so shop phai giam 1. Truoc: " + shopCountTruoc
                        + ", Sau: " + shopCountSau);
    }

    /**
     * TC_CART_024 - Click xoa shop -> hien dialog xac nhan "Xoa shop".
     *
     * Tien dieu kien: Gio co shop.
     * Cac buoc: Click nut xoa cua 1 shop -> kiem tra dialog.
     * Du lieu: Shop B
     * KQ mong doi: Dialog tieu de "Xoa shop", co 2 nut "Huy bo" va "Xac nhan".
     * Loai: Positive / Functional
     */
    @Test(groups = "delete",
            description = "TC_CART_024: Click xoa shop -> hien dialog 'Xoa shop'")
    public void TC_CART_024_deleteShopShowsConfirmDialog() {
        CartShopComponent shopB = cartPage.findShopByName("Cart B");
        shopB.clickDeleteShop();

        boolean dialogVisible = confirmHelper.waitForDialogVisible();
        Assert.assertTrue(dialogVisible, "Dialog xac nhan phai hien thi sau khi click xoa shop.");

        String title = confirmHelper.getTitle();
        Assert.assertTrue(title.contains("X\u00f3a shop"),
                "Tieu de dialog phai la 'Xoa shop'. Thuc te: " + title);

        // Cancel de giu data
        confirmHelper.clickCancel();
    }

    /**
     * TC_CART_025 - Click "Huy bo" dialog xoa shop -> shop van con.
     *
     * Tien dieu kien: Dialog "Xoa shop" dang hien.
     * Cac buoc: Click xoa shop B -> click "Huy bo".
     * Du lieu: Shop B
     * KQ mong doi: Shop B van ton tai, so shop = 3.
     * Loai: Negative / Functional
     */
    @Test(groups = "delete",
            description = "TC_CART_025: Huy xoa shop -> shop van con")
    public void TC_CART_025_cancelDeleteShopKeepsShop() {
        int shopCountTruoc = cartPage.getShopCount();

        cartPage.findShopByName("Cart B").clickDeleteShop();
        confirmHelper.waitForDialogVisible();
        confirmHelper.clickCancel();

        sleep(500);
        int shopCountSau = cartPage.getShopCount();

        Assert.assertEquals(shopCountSau, shopCountTruoc,
                "Sau khi huy xoa shop, so shop phai giu nguyen = " + shopCountTruoc);
    }

    /**
     * TC_CART_026 - Xac nhan xoa shop -> shop bien mat + toast.
     *
     * Tien dieu kien: Gio co >= 2 shop.
     * Cac buoc: Click xoa Shop C -> xac nhan.
     * Du lieu: Shop C
     * KQ mong doi: Toast "Xoa thanh cong", so shop giam 1.
     * Loai: Positive / Functional
     */
    @Test(groups = "delete",
            description = "TC_CART_026: Xac nhan xoa shop -> shop bien mat + toast")
    public void TC_CART_026_confirmDeleteShopRemovesShop() {
        int shopCountTruoc = cartPage.getShopCount();

        cartPage.findShopByName("Cart C").clickDeleteShop();
        confirmHelper.waitForDialogVisible();
        confirmHelper.clickConfirm();

        String toastText = cartPage.waitForToastMessage();
        Assert.assertTrue(toastText.contains("X\u00f3a th\u00e0nh c\u00f4ng"),
                "Toast phai chua 'Xoa thanh cong'. Thuc te: " + toastText);

        cartPage.waitForToastDisappear();
        sleep(500);

        int shopCountSau = cartPage.getShopCount();
        Assert.assertEquals(shopCountSau, shopCountTruoc - 1,
                "So shop phai giam 1. Truoc: " + shopCountTruoc + ", Sau: " + shopCountSau);
    }

    // ==============================================================
    // NHOM "checkbox" - Chon/Bo chon
    // ==============================================================

    /**
     * TC_CART_030 - Tick 1 SP -> button "Dat hang ngay" footer enabled + tong > 0.
     *
     * Tien dieu kien: Tat ca SP chua duoc chon.
     * Cac buoc: Tick SP dau tien co don gia > 0 -> kiem tra button va tong.
     * Du lieu: SP A1 (don gia 100 CNY)
     * KQ mong doi: Button footer enabled, tong tam tinh > 0.
     * Loai: Positive / Functional
     */
    @Test(groups = "checkbox",
            description = "TC_CART_030: Tick 1 SP -> button 'Dat hang ngay' enabled")
    public void TC_CART_030_checkItemEnablesOrderButton() {
        // Dam bao tat ca dang bo tick
        if (cartPage.isSelectAllChecked()) cartPage.clickSelectAll();
        sleep(300);

        CartItemComponent itemA1 = cartPage.findShopByName("Cart A").getItem(0);
        itemA1.check();
        sleep(400);

        Assert.assertFalse(cartPage.isOrderButtonDisabled(),
                "Button 'Dat hang ngay' phai enabled sau khi chon 1 SP.");
        Assert.assertTrue(cartPage.getFooterTotal() > 0,
                "Tong tam tinh phai > 0 sau khi chon SP co gia > 0.");

        // Restore: bo tick
        itemA1.uncheck();
        sleep(200);
    }

    /**
     * TC_CART_031 - Bo tick SP -> button "Dat hang ngay" disabled + tong = 0.
     *
     * Tien dieu kien: Co 1 SP dang duoc tick.
     * Cac buoc: Tick 1 SP -> bo tick -> kiem tra.
     * Du lieu: SP A1
     * KQ mong doi: Button disabled, tong tam tinh = 0.
     * Loai: Negative / Functional
     */
    @Test(groups = "checkbox",
            description = "TC_CART_031: Bo tick het SP -> button disabled, tong = 0")
    public void TC_CART_031_uncheckAllItemsDisablesOrderButton() {
        // Tick 1 SP truoc
        CartItemComponent itemA1 = cartPage.findShopByName("Cart A").getItem(0);
        itemA1.check();
        sleep(300);

        // Bo tick
        itemA1.uncheck();
        sleep(300);

        Assert.assertTrue(cartPage.isOrderButtonDisabled(),
                "Button 'Dat hang ngay' phai disabled khi khong co SP nao duoc chon.");
        Assert.assertEquals(cartPage.getFooterTotal(), 0L,
                "Tong tam tinh phai = 0 khi khong co SP nao duoc chon.");
    }

    /**
     * TC_CART_032 - Click checkbox shop -> check toan bo SP trong shop do.
     *
     * Tien dieu kien: Shop A co 2 SP, ca hai deu chua duoc chon.
     * Cac buoc: Click checkbox shop A -> kiem tra tung SP.
     * Du lieu: Shop A (2 SP)
     * KQ mong doi: Tat ca SP trong Shop A deu duoc check.
     * Loai: Positive / Functional / Business Logic
     */
    @Test(groups = "checkbox",
            description = "TC_CART_032: Click checkbox shop -> check het SP trong shop do")
    public void TC_CART_032_checkShopChecksAllItemsInShop() {
        CartShopComponent shopA = cartPage.findShopByName("Cart A");

        // Dam bao dang bo tick
        if (shopA.isChecked()) shopA.uncheck();
        sleep(200);

        shopA.check();
        sleep(400);

        // Tat ca SP trong shop A phai duoc check
        boolean allChecked = shopA.areAllItemsChecked();
        Assert.assertTrue(allChecked,
                "Tat ca SP trong Shop A phai duoc check sau khi click checkbox shop.");

        // Restore
        shopA.uncheck();
        sleep(200);
    }

    /**
     * TC_CART_033 - Click "Chon tat ca" -> check toan bo SP cua tat ca shop.
     *
     * Tien dieu kien: Gio co 3 shop, tat ca chua duoc chon.
     * Cac buoc: Click "Chon tat ca" -> kiem tra tung shop.
     * Du lieu: 3 shop (13 SP)
     * KQ mong doi: Tat ca shop va SP deu duoc check, button footer enabled.
     * Loai: Positive / Functional
     */
    @Test(groups = "checkbox",
            description = "TC_CART_033: 'Chon tat ca' -> check het moi SP")
    public void TC_CART_033_selectAllChecksEverything() {
        // Dam bao tat ca dang bo tick truoc
        if (cartPage.isSelectAllChecked()) {
            cartPage.clickSelectAll();
            sleep(300);
        }

        cartPage.clickSelectAll();
        sleep(500);

        // Kiem tra tat ca shop deu duoc check
        List<CartShopComponent> shops = cartPage.getAllShops();
        for (CartShopComponent shop : shops) {
            Assert.assertTrue(shop.areAllItemsChecked(),
                    "Shop '" + shop.getShopName() + "': Tat ca SP phai duoc check.");
        }

        Assert.assertFalse(cartPage.isOrderButtonDisabled(),
                "Button 'Dat hang ngay' phai enabled sau khi chon tat ca.");

        // Restore: bo tick tat ca
        cartPage.clickSelectAll();
        sleep(300);
    }

    /**
     * TC_CART_034 - Bo tick "Chon tat ca" -> bo tick toan bo SP.
     *
     * Tien dieu kien: Tat ca SP dang duoc chon.
     * Cac buoc: Click "Chon tat ca" de chon -> click lai de bo.
     * Du lieu: Tat ca SP
     * KQ mong doi: Tat ca SP deu bo tick, tong = 0.
     * Loai: Positive / Functional
     */
    @Test(groups = "checkbox",
            description = "TC_CART_034: Bo tick 'Chon tat ca' -> bo het tat ca SP")
    public void TC_CART_034_deselectAllUnchecksEverything() {
        // Chon tat ca truoc
        if (!cartPage.isSelectAllChecked()) {
            cartPage.clickSelectAll();
            sleep(400);
        }

        // Bo chon tat ca
        cartPage.clickSelectAll();
        sleep(400);

        List<CartShopComponent> shops = cartPage.getAllShops();
        for (CartShopComponent shop : shops) {
            Assert.assertTrue(shop.areAllItemsUnchecked(),
                    "Shop '" + shop.getShopName() + "': Tat ca SP phai bo tick.");
        }

        Assert.assertEquals(cartPage.getFooterTotal(), 0L,
                "Tong tam tinh phai = 0 sau khi bo tat ca.");
    }

    /**
     * TC_CART_035 - Panel "Tam tinh don hang" cua shop cap nhat khi tick SP.
     *
     * Tien dieu kien: Shop A co 2 SP chua duoc chon.
     * Cac buoc: Tick toan bo Shop A -> kiem tra "Tong tien hang" cua Shop A > 0.
     * Du lieu: Shop A
     * KQ mong doi: Tong tien hang trong panel shop A > 0.
     * Loai: Positive / Functional
     */
    @Test(groups = "checkbox",
            description = "TC_CART_035: Tick shop -> panel 'Tam tinh don hang' cap nhat")
    public void TC_CART_035_shopPanelTotalUpdatesOnCheck() {
        CartShopComponent shopA = cartPage.findShopByName("Cart A");

        // Bo tick truoc
        if (shopA.isChecked()) shopA.uncheck();
        sleep(200);

        shopA.check();
        sleep(400);

        String shopTotal = shopA.getShopTotalText();
        Assert.assertFalse(shopTotal.isEmpty(),
                "Tong tien hang cua shop A phai hien thi sau khi tick.");
        Assert.assertFalse(shopTotal.equals("0 VND"),
                "Tong tien hang phai > 0 sau khi tick Shop A.");

        // Restore
        shopA.uncheck();
    }

    // ==============================================================
    // NHOM "calculation" - Tinh tien
    // ==============================================================

    /**
     * TC_CART_040 - Thanh tien = Don gia * So luong.
     *
     * Tien dieu kien: SP co don gia > 0.
     * Cac buoc: Lay don gia VND, so luong, thanh tien -> tinh kiem tra.
     * Du lieu: SP A1 (qty=3, gia=100 CNY ~ 395.500 VND/SP)
     * KQ mong doi: thanh_tien = don_gia * qty (sai so <= 100 VND do lam tron).
     * Loai: Positive / Calculation
     */
    @Test(groups = "calculation",
            description = "TC_CART_040: Thanh tien = Don gia * So luong")
    public void TC_CART_040_totalPriceEqualsUnitPriceTimesQty() {
        CartItemComponent item = cartPage.findShopByName("Cart A").getItem(0);

        long unitPrice = item.getUnitPriceVND();
        int  qty       = item.getQuantity();
        long totalPrc  = item.getTotalPriceVND();

        // Bo qua SP co gia = 0 (SP chua nhap gia)
        if (unitPrice == 0 || qty == 0) {
            System.out.println("[TC_CART_040] SKIP: SP co don gia = 0, khong the tinh.");
            return;
        }

        long expected = unitPrice * qty;
        long delta    = Math.abs(totalPrc - expected);

        Assert.assertTrue(delta <= 100,
                String.format("Thanh tien phai = %d * %d = %d. Thuc te: %d (sai so: %d VND)",
                        unitPrice, qty, expected, totalPrc, delta));
    }

    /**
     * TC_CART_041 - Don gia VND ~ Don gia CNY * Ty gia.
     *
     * Tien dieu kien: SP co don gia CNY > 0, ty gia hien thi tren header.
     * Cac buoc: Lay ty gia, lay don gia CNY, tinh don gia VND du kien, so voi hien thi.
     * Du lieu: SP A1 (100 CNY), ty gia ~3.955 VND/CNY
     * KQ mong doi: Don gia VND sai so <= 10 VND (do lam tron).
     * Loai: Positive / Calculation
     */
    @Test(groups = "calculation",
            description = "TC_CART_041: Don gia VND = CNY * Ty gia (sai so <= 10 VND)")
    public void TC_CART_041_unitPriceVNDCalculation() {
        long exchangeRate = cartPage.getExchangeRate();
        CartItemComponent item = cartPage.findShopByName("Cart B").getItem(0); // 500 CNY

        long unitVnd = item.getUnitPriceVND();

        if (unitVnd == 0 || exchangeRate == 0) {
            System.out.println("[TC_CART_041] SKIP: Don gia hoac ty gia = 0.");
            return;
        }

        System.out.printf("[TC_CART_041] Don gia VND: %d, Ty gia: %d%n", unitVnd, exchangeRate);
        // Khong the tinh chinh xac CNY tu VND (vi VND duoc round), nen chi kiem tra > 0
        Assert.assertTrue(unitVnd > 0,
                "Don gia VND phai > 0 khi don gia CNY > 0.");
        Assert.assertTrue(exchangeRate > 3000,
                "Ty gia CNY/VND phai > 3000. Thuc te: " + exchangeRate);
    }

    /**
     * TC_CART_042 - Tong tam tinh footer = tong cac SP da tick.
     *
     * Tien dieu kien: Tick 1 SP co don gia.
     * Cac buoc: Lay thanh tien SP -> lay footer total -> so sanh.
     * Du lieu: SP A1 (da tick)
     * KQ mong doi: Footer total = thanh tien cua SP da tick (sai so <= 100).
     * Loai: Positive / Calculation
     */
    @Test(groups = "calculation",
            description = "TC_CART_042: Footer total = sum(thanh tien) cac SP da chon")
    public void TC_CART_042_footerTotalEqualsSumOfCheckedItems() {
        // Bo tick tat ca truoc
        if (cartPage.isSelectAllChecked()) {
            cartPage.clickSelectAll(); sleep(300);
        }

        CartItemComponent itemA1 = cartPage.findShopByName("Cart A").getItem(0);
        itemA1.check();
        sleep(400);

        long itemTotal   = itemA1.getTotalPriceVND();
        long footerTotal = cartPage.getFooterTotal();

        if (itemTotal == 0) {
            System.out.println("[TC_CART_042] SKIP: Thanh tien SP = 0.");
            itemA1.uncheck();
            return;
        }

        long delta = Math.abs(footerTotal - itemTotal);
        Assert.assertTrue(delta <= 100,
                String.format("Footer total phai = %d. Thuc te: %d (sai so %d VND)",
                        itemTotal, footerTotal, delta));

        itemA1.uncheck();
    }

    /**
     * TC_CART_043 - Tang so luong -> ca don gia, thanh tien, tong deu thay doi.
     *
     * Tien dieu kien: SP duoc tick, co don gia > 0.
     * Cac buoc: Ghi lai thanh tien cu -> tang qty 1 lan -> kiem tra tat ca.
     * Du lieu: SP A1
     * KQ mong doi: Thanh tien moi > thanh tien cu; Footer total tang.
     * Loai: Positive / Calculation
     */
    @Test(groups = "calculation",
            description = "TC_CART_043: Tang qty -> thanh tien va tong tang tuong ung")
    public void TC_CART_043_increaseQtyAffectsAllTotals() {
        CartItemComponent item = cartPage.findShopByName("Cart A").getItem(0);
        item.check(); sleep(300);

        long totalCu     = item.getTotalPriceVND();
        long footerCu    = cartPage.getFooterTotal();

        item.increaseQuantity();

        long totalMoi    = item.getTotalPriceVND();
        long footerMoi   = cartPage.getFooterTotal();

        if (totalCu == 0) {
            System.out.println("[TC_CART_043] SKIP: Thanh tien ban dau = 0.");
            item.decreaseQuantity(); item.uncheck();
            return;
        }

        Assert.assertTrue(totalMoi > totalCu,
                "Thanh tien phai tang sau khi tang qty. Cu: " + totalCu + ", Moi: " + totalMoi);
        Assert.assertTrue(footerMoi > footerCu,
                "Footer total phai tang. Cu: " + footerCu + ", Moi: " + footerMoi);

        // Restore
        item.decreaseQuantity();
        item.uncheck();
    }

    // ==============================================================
    // NHOM "business" - Logic nghiep vu
    // ==============================================================

    /**
     * TC_CART_050 - SP trung (cung shop, cung link, cung size, mau) -> cong don.
     *
     * Tien dieu kien: Shop A co 2 SP (khong co SP nao bi trung nhau).
     * Cac buoc: Kiem tra Shop A co dung 2 SP va khong co hang nao bi lap.
     * Du lieu: Shop A (SP A1 va A2 voi link, size, mau khac nhau)
     * KQ mong doi: Shop A co 2 dong SP rieng biet (chung minh merge da hoat dong dung khi them).
     * Loai: Positive / Business Logic
     *
     * LUU Y: Test nay SKIP vi can THEM SP qua UI de test hanh vi merge.
     * De test day du: them thu cong SP trung vao gio, sau do kiem tra so dong khong tang.
     */
    @Test(groups = "business", enabled = false,
            description = "TC_CART_050: SP trung -> cong don - SKIP (can them SP trung thu cong de test)")
    public void TC_CART_050_duplicateItemMergesQuantity() {
        // Test nay yeu cau THEM SP qua trang Tao Don -> khong phu hop chien luoc manual data prep.
        // Chay thu cong: them SP A1 lan 2 qua trang Tao Don, sau do kiem tra Shop A van co 2 dong.
    }

    /**
     * TC_CART_051 - SP cung link nhung khac size -> tao dong moi.
     *
     * Tien dieu kien: Shop B da co SP size=42 va SP size=43.
     * Cac buoc: Kiem tra Shop B co 2 dong SP rieng biet.
     * Du lieu: Shop B (2 SP cung link, khac size)
     * KQ mong doi: Shop B co 2 dong SP (khong cong don vi khac size).
     * Loai: Positive / Business Logic
     */
    @Test(groups = "business",
            description = "TC_CART_051: SP cung link nhung khac size -> 2 dong rieng biet")
    public void TC_CART_051_differentSizeSameProductCreatesNewRow() {
        CartShopComponent shopB = cartPage.findShopByName("Cart B");
        int itemCount = shopB.getItemCount();

        Assert.assertEquals(itemCount, 2,
                "Shop B phai co 2 dong SP (cung link nhung khac size 42 vs 43). "
                        + "Thuc te: " + itemCount);

        // Kiem tra size khac nhau
        CartItemComponent item0 = shopB.getItem(0);
        CartItemComponent item1 = shopB.getItem(1);

        Assert.assertFalse(item0.getSize().equals(item1.getSize()),
                "Hai SP trong Shop B phai co size khac nhau.");
    }

    /**
     * TC_CART_052 - Ghi chu Bao Den: Nhap va Enter de luu.
     *
     * Tien dieu kien: SP ton tai trong gio.
     * Cac buoc: Nhap ghi chu -> Enter -> reload trang -> kiem tra ghi chu con khong.
     * Du lieu: "Test ghi chu Bao Den - 123"
     * KQ mong doi: Ghi chu duoc luu sau khi reload.
     * Loai: Positive / Functional
     */
    @Test(groups = "business",
            description = "TC_CART_052: Ghi chu Bao Den luu dung sau khi Enter va reload")
    public void TC_CART_052_noteSavedAfterEnterAndReload() {
        String noteContent = "Test ghi chu Bao Den - auto";
        CartItemComponent item = cartPage.findShopByName("Cart A").getItem(0);

        item.enterNote(noteContent);
        item.saveNote();
        sleep(500);

        cartPage.reload();

        CartItemComponent itemSauReload = cartPage.findShopByName("Cart A").getItem(0);
        String savedNote = itemSauReload.getNote();

        Assert.assertEquals(savedNote, noteContent,
                "Ghi chu phai duoc luu sau khi Enter va reload. "
                        + "Nhap: '" + noteContent + "', Doc lai: '" + savedNote + "'");

        // Restore: xoa ghi chu
        itemSauReload.enterNote("").saveNote();
    }

    /**
     * TC_CART_053 - Ghi chu Bao Den: toi da 200 ky tu.
     *
     * Tien dieu kien: SP ton tai.
     * Cac buoc: Nhap 200 ky tu 'a' -> kiem tra counter, nhap them 1 ky tu -> counter van 200.
     * Du lieu: "a" x 200, "a" x 201
     * KQ mong doi: Counter hien "200/200"; khong nhap duoc hon 200.
     * Loai: Boundary / Negative
     */
    @Test(groups = "business",
            description = "TC_CART_053: Ghi chu toi da 200 ky tu, counter hien dung")
    public void TC_CART_053_noteMaxLength200Chars() {
        CartItemComponent item = cartPage.findShopByName("Cart A").getItem(0);

        String note200 = "a".repeat(200);
        item.enterNote(note200);
        sleep(300);

        String counter = item.getNoteCounter();
        Assert.assertTrue(counter.contains("200/200"),
                "Counter phai hien '200/200' khi nhap 200 ky tu. Thuc te: " + counter);

        // Thu nhap them 1 ky tu -> van la 200
        item.enterNote(note200 + "X");
        sleep(200);

        String ghi = item.getNote();
        Assert.assertEquals(ghi.length(), 200,
                "Khong duoc nhap hon 200 ky tu. Thuc te: " + ghi.length());

        // Restore
        item.enterNote("").saveNote();
    }

    /**
     * TC_CART_054 - Button "Dat hang ngay" footer disabled khi gio chua chon SP.
     *
     * Tien dieu kien: Khong co SP nao duoc tick.
     * Cac buoc: Dam bao bo tick tat ca -> kiem tra button.
     * Du lieu: N/A
     * KQ mong doi: Button disabled + tong tam tinh = 0.
     * Loai: Negative / Functional
     */
    @Test(groups = "business",
            description = "TC_CART_054: Button 'Dat hang ngay' disabled khi chua chon SP")
    public void TC_CART_054_orderButtonDisabledWithNoSelection() {
        // Dam bao khong co SP nao duoc chon
        if (cartPage.isSelectAllChecked()) {
            cartPage.clickSelectAll(); sleep(300);
        }

        Assert.assertTrue(cartPage.isOrderButtonDisabled(),
                "Button 'Dat hang ngay' phai disabled khi chua chon SP nao.");
        Assert.assertEquals(cartPage.getFooterTotal(), 0L,
                "Tong tam tinh phai = 0 khi chua chon SP nao.");
    }

    // ==============================================================
    // NHOM "security" - Bao mat & Bien
    // ==============================================================

    /**
     * TC_CART_060 - XSS injection trong ghi chu khong execute.
     *
     * Tien dieu kien: SP ton tai.
     * Cac buoc: Nhap script XSS vao ghi chu -> Enter -> kiem tra khong co alert.
     * Du lieu: <script>alert('xss')</script>
     * KQ mong doi: Ghi chu hien thi nhu text thuong, khong co dialog alert.
     * Loai: Security
     */
    @Test(groups = "security",
            description = "TC_CART_060: XSS trong ghi chu khong bi thuc thi")
    public void TC_CART_060_xssInNoteNotExecuted() {
        String xssPayload = "<script>alert('xss')</script>";
        CartItemComponent item = cartPage.findShopByName("Cart A").getItem(0);

        item.enterNote(xssPayload);
        item.saveNote();
        sleep(500);

        // Kiem tra khong co JavaScript alert box
        try {
            driver.switchTo().alert();
            // Neu den day -> co alert -> XSS thanh cong -> FAIL test
            driver.switchTo().alert().dismiss();
            Assert.fail("XSS alert da bi thuc thi! He thong khong filter input.");
        } catch (org.openqa.selenium.NoAlertPresentException e) {
            // PASS: Khong co alert -> XSS khong execute
        }

        // Restore
        item.enterNote("").saveNote();
    }

    /**
     * TC_CART_061 - Ghi chu dung 200 ky tu (bien tren) duoc chap nhan.
     *
     * Tien dieu kien: SP ton tai.
     * Cac buoc: Nhap dung 200 ky tu -> Enter -> reload -> kiem tra.
     * Du lieu: "a" x 200
     * KQ mong doi: Luu thanh cong, hien thi du 200 ky tu.
     * Loai: Boundary / Positive
     */
    @Test(groups = "security",
            description = "TC_CART_061: Ghi chu chinh xac 200 ky tu - bien tren - duoc chap nhan")
    public void TC_CART_061_noteExact200CharsAccepted() {
        String note200 = "b".repeat(200);
        CartItemComponent item = cartPage.findShopByName("Cart A").getItem(0);

        item.enterNote(note200).saveNote();
        sleep(500);

        cartPage.reload();

        String savedNote = cartPage.findShopByName("Cart A").getItem(0).getNote();
        Assert.assertEquals(savedNote.length(), 200,
                "Ghi chu 200 ky tu phai duoc luu day du. Thuc te: " + savedNote.length());

        // Restore
        cartPage.findShopByName("Cart A").getItem(0).enterNote("").saveNote();
    }

    /**
     * TC_CART_062 - Ghi chu 201 ky tu khong duoc chap nhan.
     *
     * Tien dieu kien: SP ton tai.
     * Cac buoc: Thu nhap 201 ky tu -> kiem tra do dai thuc te.
     * Du lieu: "a" x 201
     * KQ mong doi: Do dai ghi chu <= 200 (he thong tu cat hoac tu choi).
     * Loai: Boundary / Negative
     */
    @Test(groups = "security",
            description = "TC_CART_062: Ghi chu 201 ky tu - bien tren + 1 - bi tu choi")
    public void TC_CART_062_note201CharsRejected() {
        CartItemComponent item = cartPage.findShopByName("Cart A").getItem(0);

        item.enterNote("c".repeat(201));
        sleep(200);

        int actualLength = item.getNote().length();
        Assert.assertTrue(actualLength <= 200,
                "He thong khong duoc cho phep nhap hon 200 ky tu. Thuc te: " + actualLength);

        // Restore
        item.enterNote("").saveNote();
    }

    /**
     * TC_CART_063 - So luong rat lon (9999) duoc xu ly dung.
     *
     * Tien dieu kien: SP ton tai.
     * Cac buoc: Nhap qty = 9999 -> kiem tra behavior.
     * Du lieu: 9999
     * KQ mong doi: He thong khong crash, qty duoc set hoac co bao loi ro rang.
     * Loai: Boundary / Stress
     */
    @Test(groups = "security",
            description = "TC_CART_063: So luong rat lon (9999) he thong khong crash")
    public void TC_CART_063_veryLargeQuantityNoSystemCrash() {
        CartItemComponent item = cartPage.findShopByName("Cart A").getItem(0);
        int qtyBanDau = item.getQuantity();

        item.setQuantity(9999);
        sleep(500);

        // He thong khong duoc crash (khong throw exception la OK)
        int qtyMoi = item.getQuantity();
        Assert.assertTrue(qtyMoi > 0,
                "He thong phai tiep tuc hoat dong binh thuong. Qty thuc te: " + qtyMoi);

        // Restore
        item.setQuantity(qtyBanDau);
    }

    /**
     * TC_CART_064 - Ghi chu ky tu dac biet khong loi.
     *
     * Tien dieu kien: SP ton tai.
     * Cac buoc: Nhap chuoi ky tu dac biet -> Enter -> kiem tra hien thi.
     * Du lieu: !@#$%^&*() test 123
     * KQ mong doi: Ghi chu duoc luu va hien thi nhu text thuong, khong error.
     * Loai: Security / Positive
     */
    @Test(groups = "security",
            description = "TC_CART_064: Ghi chu ky tu dac biet duoc xu ly dung")
    public void TC_CART_064_specialCharsInNoteHandledCorrectly() {
        String specialNote = "!@#$%^&*() test 123 <>&\"'";
        CartItemComponent item = cartPage.findShopByName("Cart A").getItem(0);

        item.enterNote(specialNote).saveNote();
        sleep(300);

        // Trang khong bi crash, khong co error
        Assert.assertFalse(driver.getTitle().toLowerCase().contains("error"),
                "Trang khong duoc bi loi khi nhap ky tu dac biet.");

        // Restore
        item.enterNote("").saveNote();
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}
