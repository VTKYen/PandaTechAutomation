package com.pandatech.utils;

/**
 * Du lieu test cho module Gio hang.
 * Cung cap:
 *   1. Du lieu setup (5 SP mau cho CartDataSetup)
 *   2. Hang so tham chieu (so SP, shop, tong qty du kien)
 *
 * Layout du lieu mau:
 *   Shop A: 2 SP khac nhau -> kiem tra 1 shop nhieu SP
 *   Shop B: 2 SP cung link nhung khac SIZE -> kiem tra tao dong moi (khong cong don)
 *   Shop C: 1 SP -> kiem tra xoa shop chi co 1 SP
 *
 * Format: {nameShop, shopLink, productName, productLink, qty, price, color, size, note, san, imageLink}
 */
public class CartDataProvider {

    /** Index mapping cho mang setup data */
    public static final int IDX_SHOP_NAME    = 0;
    public static final int IDX_SHOP_LINK    = 1;
    public static final int IDX_PRODUCT_NAME = 2;
    public static final int IDX_PRODUCT_LINK = 3;
    public static final int IDX_QTY          = 4;
    public static final int IDX_PRICE        = 5;
    public static final int IDX_COLOR        = 6;
    public static final int IDX_SIZE         = 7;
    public static final int IDX_NOTE         = 8;
    public static final int IDX_SAN          = 9;   // "taobao", "tmall", "1688", "other"
    public static final int IDX_IMAGE_LINK   = 10;  // Link hinh anh san pham (bat buoc)

    // Hang so du kien sau khi setup xong
    public static final int EXPECTED_SHOP_COUNT  = 3;   // Shop A, B, C
    public static final int EXPECTED_ITEM_COUNT  = 5;   // 5 dong SP
    public static final int EXPECTED_TOTAL_QTY   = 13;  // 3+2+1+2+5
    public static final int EXPECTED_LINK_COUNT  = 4;   // 4 link duy nhat (A1, A2, B1=B2, C1 -> 4 unique? No: B1 va B2 khac size nhung cung link -> link count = 4 rows)

    // Ten shop de test findShopByName
    public static final String SHOP_A_NAME = "Shop Test Cart A";
    public static final String SHOP_B_NAME = "Shop Test Cart B";
    public static final String SHOP_C_NAME = "Shop Test Cart C";

    // Ten SP de test findItemByName
    public static final String ITEM_A1_NAME = "Cart Test SP A1";
    public static final String ITEM_A2_NAME = "Cart Test SP A2";
    public static final String ITEM_B1_NAME = "Cart Test SP B1";
    public static final String ITEM_C1_NAME = "Cart Test SP C1";

    /**
     * Tra ve mang du lieu 5 SP mau.
     * Duoc goi boi CartDataSetup.setup() de tao du lieu trong gio.
     */
    public static Object[][] getSetupItems() {
        return new Object[][] {
                // ---- SHOP A - SP 1 ----
                {
                        SHOP_A_NAME,
                        "https://shop.taobao.com/cart-test-shop-a",
                        "Cart Test SP A1 - Ao thun nam",
                        "https://item.taobao.com/item.htm?id=682664518728",
                        3,           // qty
                        "100",       // price CNY
                        "Den",       // color
                        "M",         // size
                        "",          // note Bao Den
                        "taobao",    // san
                        "https://img.alicdn.com/imgextra/i4/0/O1CN01CartTestA1.jpg"
                },
                // ---- SHOP A - SP 2 ----
                {
                        SHOP_A_NAME,
                        "https://shop.taobao.com/cart-test-shop-a",
                        "Cart Test SP A2 - Quan jeans",
                        "https://item.taobao.com/item.htm?id=921778748682",
                        2,
                        "200",
                        "Xanh",
                        "L",
                        "",
                        "taobao",
                        "https://img.alicdn.com/imgextra/i4/0/O1CN01CartTestA2.jpg"
                },
                // ---- SHOP B - SP 1 (size 42) ----
                {
                        SHOP_B_NAME,
                        "https://shop.taobao.com/cart-test-shop-b",
                        "Cart Test SP B1 - Giay sneaker",
                        "https://detail.1688.com/offer/850856329934.html",
                        1,
                        "500",
                        "Trang",
                        "42",
                        "Goi can than",
                        "1688",
                        "https://cbu01.alicdn.com/img/ibank/O1CN01CartTestB1.jpg"
                },
                // ---- SHOP B - SP 2 (cung link voi B1 nhung size 43 -> dong moi) ----
                {
                        SHOP_B_NAME,
                        "https://shop.taobao.com/cart-test-shop-b",
                        "Cart Test SP B1 - Giay sneaker",
                        "https://detail.1688.com/offer/850856329934.html",
                        2,
                        "500",
                        "Trang",
                        "43",        // Khac size -> tao dong moi, khong cong don
                        "",
                        "1688",
                        "https://cbu01.alicdn.com/img/ibank/O1CN01CartTestB2.jpg"
                },
                // ---- SHOP C - SP 1 (1 SP duy nhat, dung test xoa shop) ----
                {
                        SHOP_C_NAME,
                        "https://shop.taobao.com/cart-test-shop-c",
                        "Cart Test SP C1 - Mu len",
                        "https://item.taobao.com/item.htm?id=682664518728",
                        5,
                        "50",
                        "Do",
                        "Free size",
                        "",
                        "taobao",
                        "https://img.alicdn.com/imgextra/i4/0/O1CN01CartTestC1.jpg"
                }
        };
    }
}
