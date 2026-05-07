package com.pandatech.pages.auth;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Class LoginPage: Dai dien cho popup dang nhap
 * Chua cac element va hanh dong trong popup
 */
public class LoginPage {

    private WebDriver driver;
    private WebDriverWait wait;

    // ======================================================
    // LOCATOR - Dinh nghia cac element trong popup
    // ======================================================

    // O nhap Ten dang nhap/SDT/Email
    // Dung name="username" thay vi id vi id MUI la dong (":r45:" thay doi moi lan load)
    private final By txtUsername = By.name("username");

    // O nhap mat khau
    private final By txtPassword = By.name("password");

    // Icon con mat de hien/an mat khau
    // Khi password dang AN  -> hien icon 'VisibilityIcon'    (con mat mo)
    // Khi password dang HIEN -> hien icon 'VisibilityOffIcon' (con mat co gach)
    // Dung 1 locator bat ca 2 trang thai, khong can split rieng
    private final By iconTogglePassword = By.cssSelector(
            "[data-testid='VisibilityIcon'], [data-testid='VisibilityOffIcon']"
    );

    // Nut "Dang nhap ngay"
    private final By btnDangNhapNgay = By.xpath("//button[@type='submit' and contains(text(),'Đăng nhập ngay')]");

    // Warning text khi bo trong username
    private final By warningUsernameEmpty = By.xpath("//p[contains(text(),'Tên đăng nhập/Số điện thoại/Email không được để trống')]");

    // Warning text khi bo trong password
    private final By warningPasswordEmpty = By.xpath("//p[contains(text(),'Mật khẩu không được để trống')]");

    // Warning text khi sai dinh dang email
    private final By warningEmailInvalid = By.xpath("//p[contains(text(),'Email không đúng định dạng')]");

    // Text loi khi sai mat khau
    private final By errorSaiMatKhau = By.xpath("//h6[contains(text(),'Mật khẩu không khớp')]");

    // Text loi khi username khong ton tai
    private final By errorKhongTimThayNguoiDung = By.xpath("//h6[contains(text(),'Không tìm thấy người dùng')]");

    /**
     * Constructor
     */
    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ======================================================
    // ACTIONS - Cac hanh dong trong popup
    // ======================================================

    /**
     * Nhap ten dang nhap vao o Username
     * @param username Gia tri can nhap
     */
    public void nhapUsername(String username) {
        // Cho o Username hien ra roi moi nhap
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(txtUsername));
        input.clear();          // Xoa gia tri cu (neu co)
        input.sendKeys(username); // Go gia tri moi
        System.out.println(">>> Da nhap username: " + username);
    }

    /**
     * Nhap mat khau vao o Password
     */
    public void nhapPassword(String password) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(txtPassword));
        input.clear();
        input.sendKeys(password);
        System.out.println(">>> Da nhap password: " + password);
    }

    /**
     * Click nut "Dang nhap ngay"
     */
    public void clickDangNhapNgay() {
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(btnDangNhapNgay));
        button.click();
        System.out.println(">>> Da click nut Dang nhap ngay");
    }

    /**
     * Ham tien loi: thuc hien 1 luot dang nhap hoan chinh
     * Nhap username + password + click dang nhap
     */
    public void dangNhap(String username, String password) {
        nhapUsername(username);
        nhapPassword(password);
        clickDangNhapNgay();
    }

    /**
     * Click icon con mat de hien/an mat khau
     * Su dung wait.until() dam bao icon da hien truoc khi click
     */
    public void clickIconTogglePassword() {
        // Cho icon hien va co the click duoc (bat ca 2 trang thai: mo/tat)
        WebElement icon = wait.until(ExpectedConditions.elementToBeClickable(iconTogglePassword));
        icon.click();
        System.out.println(">>> Da click icon toggle password");
    }

    /**
     * Lay gia tri thuoc tinh "type" cua o password
     * Ket qua: "password" = dang an (***), "text" = dang hien chu ro
     */
    public String getPasswordInputType() {
        // Cho element ton tai truoc khi lay attribute
        return wait.until(ExpectedConditions.visibilityOfElementLocated(txtPassword))
                   .getAttribute("type");
    }

    // ======================================================
    // VERIFY - Cac ham kiem tra dieu kien
    // ======================================================

    /**
     * Kiem tra warning "username trong" co hien khong
     */
    public boolean isWarningUsernameEmptyDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(warningUsernameEmpty)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Kiem tra warning "password trong" co hien khong
     */
    public boolean isWarningPasswordEmptyDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(warningPasswordEmpty)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Kiem tra warning "email sai dinh dang" co hien khong
     */
    public boolean isWarningEmailInvalidDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(warningEmailInvalid)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Kiem tra loi "Mat khau khong khop" co hien khong
     */
    public boolean isErrorSaiMatKhauDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(errorSaiMatKhau)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Kiem tra loi "Khong tim thay nguoi dung" co hien khong
     */
    public boolean isErrorKhongTimThayNguoiDungDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(errorKhongTimThayNguoiDung)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Kiem tra popup dang nhap co hien khong (bang cach check o username ton tai)
     */
    public boolean isPopupDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(txtUsername)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}