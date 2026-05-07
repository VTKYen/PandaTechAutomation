package com.pandatech.pages.cart.components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Component dai dien 1 SHOP trong gio hang.
 * Moi shop chua nhieu CartItemComponent.
 *
 * UI structure (theo HTML thuc te):
 *   <div class="MuiPaper-root css-1me71jb">         <- rootElement
 *     <div class="css-o2tt00">                       <- Header shop
 *       checkbox + ten shop + nut xoa
 *     </div>
 *     <div class="MuiStack-root css-18zsr3k">
 *       <div class="css-1dtnjt5"> ... </div>        <- CartItemComponent x N
 *     </div>
 *   </div>
 *
 * Su dung:
 *   CartShopComponent shop = cart.getShop(0);
 *   shop.check();                          // Tick ca shop -> tick het SP
 *   shop.getItem(0).increaseQuantity();    // Thao tac tren SP cu the
 */
public class CartShopComponent {

    private final WebDriver driver;
    private final WebElement root;  // div.css-1me71jb

    private static final By SHOP_CHECKBOX   = By.cssSelector("div.css-o2tt00 input[type='checkbox']");
    private static final By SHOP_NAME       = By.cssSelector("div.css-o2tt00 span.css-1d16gja");
    private static final By BTN_DELETE_SHOP = By.cssSelector("div.css-o2tt00 button.css-mfslm7");
    // Text "(X link san pham)" nam trong span ben canh icon xoa
    private static final By LINK_COUNT_SPAN = By.cssSelector("div.css-o2tt00 button span[style]");

    // Tat ca cac dong SP con
    private static final By ITEM_ROWS       = By.cssSelector("div.css-1dtnjt5");

    // Panel ben phai: Tam tinh + Dat hang ngay
    private static final By SHOP_TOTAL_TEXT = By.cssSelector("p.css-14v7rqe");
    private static final By BTN_ORDER_NOW   = By.xpath(
            ".//button[contains(@class,'MuiButton-contained') and not(contains(@class,'css-1r7ziji'))]"
                    + "[.//text()='Đặt hàng ngay']"
    );

    public CartShopComponent(WebDriver driver, WebElement root) {
        this.driver = driver;
        this.root   = root;
    }

    // ===================== GET DU LIEU =====================

    /** Lay ten shop (vi du: "Shop Test Cart A"). */
    public String getShopName() {
        try { return root.findElement(SHOP_NAME).getText().trim(); }
        catch (Exception e) { return ""; }
    }

    /**
     * Lay so link SP hien thi tren header shop.
     * Vi du: "(2 link san pham)" -> 2
     */
    public int getDisplayedLinkCount() {
        try {
            String text = root.findElement(LINK_COUNT_SPAN).getText().trim();
            // "(2 link san pham)" -> lay so dau tien
            return Integer.parseInt(text.replaceAll("[^0-9]", "").trim());
        } catch (Exception e) { return 0; }
    }

    /** Kiem tra checkbox shop co dang duoc check. */
    public boolean isChecked() {
        return root.findElement(SHOP_CHECKBOX).isSelected();
    }

    /** Kiem tra TAT CA SP cua shop co duoc check. */
    public boolean areAllItemsChecked() {
        return getAllItems().stream().allMatch(CartItemComponent::isChecked);
    }

    /** Kiem tra KHONG CO SP nao duoc check. */
    public boolean areAllItemsUnchecked() {
        return getAllItems().stream().noneMatch(CartItemComponent::isChecked);
    }

    /** Lay so luong dong SP hien tai trong shop. */
    public int getItemCount() {
        return root.findElements(ITEM_ROWS).size();
    }

    /** Lay tat ca CartItemComponent trong shop. */
    public List<CartItemComponent> getAllItems() {
        return root.findElements(ITEM_ROWS).stream()
                .map(el -> new CartItemComponent(driver, el))
                .collect(Collectors.toList());
    }

    /** Lay SP theo index (0-based). */
    public CartItemComponent getItem(int index) {
        List<CartItemComponent> items = getAllItems();
        if (index < 0 || index >= items.size()) {
            throw new IndexOutOfBoundsException(
                    "Index " + index + " vuot qua tong so SP: " + items.size()
            );
        }
        return items.get(index);
    }

    /** Tim SP theo ten (contains, khong phan biet hoa thuong). */
    public CartItemComponent findItemByName(String keyword) {
        return getAllItems().stream()
                .filter(item -> item.getProductName().toLowerCase()
                        .contains(keyword.toLowerCase()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException(
                        "Khong tim thay SP ten '" + keyword + "' trong shop: " + getShopName()
                ));
    }

    /** Lay tong tien theo shop (panel phai). */
    public String getShopTotalText() {
        try { return root.findElement(SHOP_TOTAL_TEXT).getText().trim(); }
        catch (Exception e) { return ""; }
    }

    // ===================== HANH DONG =====================

    /** Tick checkbox shop (neu chua tick). */
    public CartShopComponent check() {
        if (!isChecked()) {
            root.findElement(SHOP_CHECKBOX).click();
            sleep(300);
        }
        return this;
    }

    /** Bo tick checkbox shop (neu dang tick). */
    public CartShopComponent uncheck() {
        if (isChecked()) {
            root.findElement(SHOP_CHECKBOX).click();
            sleep(300);
        }
        return this;
    }

    /**
     * Click nut xoa shop. KHONG tu dong confirm.
     * Test phai goi ConfirmDialogHelper.clickConfirm() rieng.
     */
    public CartShopComponent clickDeleteShop() {
        root.findElement(BTN_DELETE_SHOP).click();
        sleep(300);
        return this;
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }

    public WebElement getRootElement() { return root; }
}
