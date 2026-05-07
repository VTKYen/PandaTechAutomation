package com.pandatech.pages.delivery;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object cho module Tao phieu giao hang (user side).
 * Xu ly ca 2 trang: /delivery/ va /delivery/request/
 */
public class UserDeliveryPage {

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final JavascriptExecutor js;

    // ===================== LOCATOR - MENU =====================
    private static final By MENU_QL_GIAO_HANG = By.xpath("//*[contains(text(), 'Quản lý giao hàng')]");
    private static final By SUB_MENU_TAO_PHIEU = By.xpath("//*[contains(text(), 'Tạo phiếu giao hàng')]");

    // ===================== LOCATOR - TRANG DANH SACH (/delivery/) =====================
    private static final By INPUT_SEARCH_DON = By.cssSelector("input.css-1iohxmk[type='text']");
    private static final By BTN_THANH_TOAN_TRONG_BANG = By.xpath("//tbody//button[contains(., 'Thanh toán')]");
    private static final By BTN_THANH_TOAN_NGAY = By.xpath("//button[normalize-space()='Thanh toán ngay']");
    private static final By CHECKBOX_DON = By.xpath("//tbody//input[@type='checkbox']");
    private static final By BTN_TAO_YEU_CAU_BUOC_1 = By.xpath("//button[contains(., 'Tạo yêu cầu giao hàng (')]");

    // ===================== LOCATOR - TRANG TAO YEU CAU (/delivery/request/) =====================
    private static final By DDL_HINH_THUC = By.xpath("//fieldset[legend[span[contains(., 'Hình thức giao hàng')]]]/preceding-sibling::div[@role='combobox'] | (//div[@role='combobox'])[1]");
    private static final By DDL_KENH_GIAO = By.xpath("//fieldset[legend[span[contains(., 'Kênh giao hàng')]]]/preceding-sibling::div[@role='combobox'] | (//div[@role='combobox'])[2]");
    private static final By RADIO_THANH_TOAN_VI = By.cssSelector("input[type='radio'][value='wallet']");
    private static final By BTN_TAO_YEU_CAU_BUOC_2 = By.xpath("//button[normalize-space()='Tạo yêu cầu giao hàng']");
    private static final By TOAST = By.cssSelector("#_rht_toaster div[role='status']");

    // ===================== CONSTRUCTOR =====================
    public UserDeliveryPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.js = (JavascriptExecutor) driver;
    }

    // ===================== ACTIONS =====================

    public UserDeliveryPage navigateViaMenu() {
        try {
            // 1. Dùng JS click menu cha
            WebElement menu = wait.until(ExpectedConditions.presenceOfElementLocated(MENU_QL_GIAO_HANG));
            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", menu);
            sleep(500);
            js.executeScript("arguments[0].click();", menu);
            sleep(1500); // Chờ hiệu ứng dropdown của MUI

            // 2. Dùng JS click menu con
            WebElement subMenu = wait.until(ExpectedConditions.presenceOfElementLocated(SUB_MENU_TAO_PHIEU));
            js.executeScript("arguments[0].click();", subMenu);
            sleep(2000); // Chờ load trang
            System.out.println(">>> Da click menu vao trang Tao phieu giao hang");

        } catch (Exception e) {
            System.err.println(">>> WARN navigateViaMenu: Khong click duoc menu. Dang dung Fallback...");
            // Fallback: Tự động điều hướng URL nếu UI bị kẹt
            String currentUrl = driver.getCurrentUrl();
            String baseUrl = currentUrl.substring(0, currentUrl.indexOf("/", 8) + 1);
            driver.get(baseUrl + "delivery/");
            sleep(2000);
            System.out.println(">>> Da dung Fallback: Bắn URL truc tiep den " + baseUrl + "delivery/");
        }
        return this;
    }

    public UserDeliveryPage timKiemDonHang(String maDon) {
        try {
            WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(INPUT_SEARCH_DON));
            input.clear();
            input.sendKeys(maDon);
            sleep(1500);
            System.out.println(">>> Da nhap ma don de loc: " + maDon);
        } catch (Exception e) {
            System.err.println(">>> WARN timKiemDonHang: " + e.getMessage());
        }
        return this;
    }

    public UserDeliveryPage clickThanhToanTrongBang() {
        try {
            WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(BTN_THANH_TOAN_TRONG_BANG));
            js.executeScript("arguments[0].click();", btn);
            System.out.println(">>> Da click nut 'Thanh toan' cua don hang");
        } catch (Exception e) {
            System.err.println(">>> WARN clickThanhToanTrongBang: " + e.getMessage());
        }
        return this;
    }

    public UserDeliveryPage clickThanhToanNgay() {
        try {
            WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(BTN_THANH_TOAN_NGAY));
            js.executeScript("arguments[0].click();", btn);
            sleep(800);
            System.out.println(">>> Da click 'Thanh toan ngay'");
        } catch (Exception e) {
            System.err.println(">>> WARN clickThanhToanNgay: " + e.getMessage());
        }
        return this;
    }

    public UserDeliveryPage tickChonDonHang() {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(CHECKBOX_DON));
            List<WebElement> cbs = driver.findElements(CHECKBOX_DON);
            if (!cbs.isEmpty()) {
                js.executeScript("arguments[0].click();", cbs.get(0));
                sleep(500);
                System.out.println(">>> Da tick chon don hang");
            }
        } catch (Exception e) {
            System.err.println(">>> WARN tickChonDonHang: " + e.getMessage());
        }
        return this;
    }

    public UserDeliveryPage clickTaoYeuCauGiaoHangStep1() {
        try {
            WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(BTN_TAO_YEU_CAU_BUOC_1));
            js.executeScript("arguments[0].click();", btn);
            sleep(2000);
            System.out.println(">>> Da click 'Tao yeu cau giao hang (1)' -> Sang trang dien thong tin");
        } catch (Exception e) {
            System.err.println(">>> WARN clickTaoYeuCauGiaoHangStep1: " + e.getMessage());
        }
        return this;
    }

    public UserDeliveryPage chonHinhThucGiaoHang(String tenHinhThuc) {
        try {
            WebElement dropdown = wait.until(ExpectedConditions.presenceOfElementLocated(DDL_HINH_THUC));
            js.executeScript("arguments[0].click();", dropdown);
            sleep(500);
            By option = By.xpath("//li[@role='option' and contains(., '" + tenHinhThuc + "')]");
            WebElement optElement = wait.until(ExpectedConditions.presenceOfElementLocated(option));
            js.executeScript("arguments[0].click();", optElement);
            sleep(500);
            System.out.println(">>> Da chon Hinh thuc giao hang: " + tenHinhThuc);
        } catch (Exception e) {
            System.err.println(">>> WARN chonHinhThucGiaoHang: " + e.getMessage());
        }
        return this;
    }

    public UserDeliveryPage chonKenhGiaoHang(String tenKenh) {
        try {
            WebElement dropdown = wait.until(ExpectedConditions.presenceOfElementLocated(DDL_KENH_GIAO));
            js.executeScript("arguments[0].click();", dropdown);
            sleep(500);
            By option = By.xpath("//li[@role='option' and contains(., '" + tenKenh + "')]");
            WebElement optElement = wait.until(ExpectedConditions.presenceOfElementLocated(option));
            js.executeScript("arguments[0].click();", optElement);
            sleep(500);
            System.out.println(">>> Da chon Kenh giao hang: " + tenKenh);
        } catch (Exception e) {
            System.err.println(">>> WARN chonKenhGiaoHang: " + e.getMessage());
        }
        return this;
    }

    public UserDeliveryPage chonThanhToanQuaVi() {
        try {
            WebElement radioVi = wait.until(ExpectedConditions.presenceOfElementLocated(RADIO_THANH_TOAN_VI));
            js.executeScript("arguments[0].click();", radioVi);
            sleep(500);
            System.out.println(">>> Da chon Thanh toan qua Vi");
        } catch (Exception e) {
            System.err.println(">>> WARN chonThanhToanQuaVi: " + e.getMessage());
        }
        return this;
    }

    public UserDeliveryPage clickTaoYeuCauGiaoHangStep2() {
        try {
            WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(BTN_TAO_YEU_CAU_BUOC_2));
            js.executeScript("arguments[0].click();", btn);
            sleep(1000);
            System.out.println(">>> Da click nut 'Tao yeu cau giao hang' cuoi cung");
        } catch (Exception e) {
            System.err.println(">>> WARN clickTaoYeuCauGiaoHangStep2: " + e.getMessage());
        }
        return this;
    }

    public String waitForToast(int timeoutSec) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(timeoutSec))
                    .until(ExpectedConditions.visibilityOfElementLocated(TOAST)).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}