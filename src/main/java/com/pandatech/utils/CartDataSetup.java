package com.pandatech.utils;

import com.pandatech.base.BaseTestWithLogin;
import com.pandatech.pages.cart.CreateOrderManualPage;
import com.pandatech.pages.cart.ShoppingCartPage;
import org.testng.Assert;

/**
 * Script setup du lieu gio hang truoc khi chay ShoppingCartTests.
 *
 * Muc dich:
 *   Tao san truoc 5 SP mau (theo CartDataProvider) vao gio hang cua user
 *   huongdansudung de cac test case co du lieu de test.
 *
 * Cach hoat dong (Option B - @BeforeClass tu dong):
 *   1. Login bang cookie (ke thua BaseTestWithLogin)
 *   2. Kiem tra gio co sach khong (xoa neu con SP cu)
 *   3. Vao trang Tao don -> them tung SP vao gio
 *   4. Verify gio co du 5 SP / 3 shop
 *
 * Goi tu ShoppingCartTests:
 *   @BeforeClass(alwaysRun = true)
 *   public void setupCartData() throws Exception {
 *       CartDataSetup.setup(driver);
 *   }
 *
 * Luu y quan trong:
 *   - Script nay su dung lai CreateOrderManualPage da co san
 *   - Khong tao them SP neu gio da co du data (tranh duplicate)
 *   - Su dung BaseTestWithLogin nen cookie phai con hieu luc
 */
public class CartDataSetup {

    /**
     * Setup du lieu gio hang.
     * Goi method nay tu @BeforeClass cua ShoppingCartTests.
     *
     * @param driver WebDriver dang su dung (da login bang cookie)
     */
    public static void setup(org.openqa.selenium.WebDriver driver) {
        System.out.println("=== [CartDataSetup] Bat dau setup du lieu gio hang ===");

        ShoppingCartPage cartPage = new ShoppingCartPage(driver);
        ConfirmDialogHelper confirmHelper = new ConfirmDialogHelper(driver);

        // ---- BUOC 1: Kiem tra va xoa het gio cu ----
        System.out.println("[CartDataSetup] Buoc 1: Kiem tra gio hien tai...");
        cartPage.navigateDirect();

        if (cartPage.hasItems()) {
            System.out.println("[CartDataSetup] Gio co hang cu -> Xoa het de tao moi sach...");
            cartPage.clearAllCart(confirmHelper);
            System.out.println("[CartDataSetup] Da xoa het gio.");
        } else {
            System.out.println("[CartDataSetup] Gio trong -> Skip xoa.");
        }

        // ---- BUOC 2: Tao 5 SP mau ----
        System.out.println("[CartDataSetup] Buoc 2: Tao 5 SP mau vao gio...");
        Object[][] items = CartDataProvider.getSetupItems();

        for (int i = 0; i < items.length; i++) {
            Object[] item = items[i];
            System.out.printf(
                    "[CartDataSetup] Dang tao SP %d/%d: %s - Shop: %s%n",
                    i + 1, items.length,
                    item[CartDataProvider.IDX_PRODUCT_NAME],
                    item[CartDataProvider.IDX_SHOP_NAME]
            );
            createOneItem(driver, item);
        }

        // ---- BUOC 3: Verify gio co du data ----
        System.out.println("[CartDataSetup] Buoc 3: Verify du lieu gio hang...");
        cartPage.navigateDirect();

        int actualShops = cartPage.getShopCount();
        int actualItems = cartPage.getTotalItemCount();

        System.out.printf("[CartDataSetup] Ket qua: %d shop / %d SP (mong doi: %d shop / %d SP)%n",
                actualShops, actualItems,
                CartDataProvider.EXPECTED_SHOP_COUNT,
                CartDataProvider.EXPECTED_ITEM_COUNT
        );

        Assert.assertEquals(actualShops, CartDataProvider.EXPECTED_SHOP_COUNT,
                "[CartDataSetup] So shop khong dung! Gio hang co the bi loi khi them SP.");
        Assert.assertEquals(actualItems, CartDataProvider.EXPECTED_ITEM_COUNT,
                "[CartDataSetup] So SP khong dung! Gio hang co the bi loi khi them SP.");

        System.out.println("=== [CartDataSetup] Setup thanh cong! ===");
    }

    /**
     * Tao 1 SP vao gio hang bang cach dien form Tao don thu cong.
     * Tai su dung luon CreateOrderManualPage da co san.
     *
     * @param driver WebDriver dang su dung
     * @param item   Mang data theo dinh nghia CartDataProvider
     */
    private static void createOneItem(org.openqa.selenium.WebDriver driver, Object[] item) {
        try {
            CreateOrderManualPage createPage = new CreateOrderManualPage(driver);
            createPage.navigateTo();

            // Chon san (bat buoc - phai chon truoc khi dien cac truong khac)
            createPage.chonSan((String) item[CartDataProvider.IDX_SAN]);

            // Dien thong tin shop va san pham (thu tu theo form tren UI)
            createPage.nhapTenShop((String) item[CartDataProvider.IDX_SHOP_NAME]);
            createPage.nhapLinkShop((String) item[CartDataProvider.IDX_SHOP_LINK]);
            createPage.nhapTenSanPham((String) item[CartDataProvider.IDX_PRODUCT_NAME]);
            createPage.nhapLinkHinhAnh((String) item[CartDataProvider.IDX_IMAGE_LINK]); // bat buoc
            createPage.nhapLinkSanPham((String) item[CartDataProvider.IDX_PRODUCT_LINK]);
            createPage.nhapSoLuongSP(String.valueOf((Integer) item[CartDataProvider.IDX_QTY]));
            createPage.nhapGiaSanPham((String) item[CartDataProvider.IDX_PRICE]);

            // Cac truong khong bat buoc
            String color = (String) item[CartDataProvider.IDX_COLOR];
            String size  = (String) item[CartDataProvider.IDX_SIZE];
            String note  = (String) item[CartDataProvider.IDX_NOTE];

            if (color != null && !color.isEmpty()) createPage.nhapMauSac(color);
            if (size  != null && !size.isEmpty())  createPage.nhapKichThuoc(size);
            if (note  != null && !note.isEmpty())  createPage.nhapGhiChu(note);

            // Submit
            createPage.clickThemVaoGioHang();
            String toast = createPage.getToastText();

            if (toast == null || toast.isEmpty()) {
                System.out.println("[CartDataSetup] CANH BAO: Khong nhan duoc toast sau khi them SP.");
            } else if (!toast.contains("thành công")) {
                throw new RuntimeException("Toast khong phai thanh cong: " + toast);
            }

            Thread.sleep(500);

        } catch (Exception e) {
            System.err.println("[CartDataSetup] LOI khi tao SP: " + e.getMessage());
            throw new RuntimeException("CartDataSetup that bai khi tao SP: " + e.getMessage(), e);
        }
    }
}
