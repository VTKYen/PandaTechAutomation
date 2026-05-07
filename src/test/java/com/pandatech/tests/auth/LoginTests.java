package com.pandatech.tests.auth;

import com.pandatech.base.BaseTest;
import com.pandatech.config.ConfigReader;
import com.pandatech.pages.common.HomePage;
import com.pandatech.pages.auth.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Class LoginTests: Chua cac test case cho module Dang nhap
 * Extends BaseTest: tu dong mo/dong browser truoc/sau moi test
 */
public class LoginTests extends BaseTest {

    /**
     * TC_LOGIN_001: Dang nhap thanh cong voi role User
     * Mong doi: URL sau khi dang nhap la /homepage/
     */
    @Test(priority = 1, description = "TC_LOGIN_001 - Dang nhap thanh cong voi role User")
    public void TC_LOGIN_001_DangNhapThanhCong_User() {
        // Lay du lieu tu file config
        String username = ConfigReader.get("user.username");
        String password = ConfigReader.get("user.password");
        String expectedUrl = ConfigReader.get("user.homepage.url");

        // Buoc 1: Mo trang chu (da duoc mo tu BaseTest)
        HomePage homePage = new HomePage(driver);

        // Buoc 2: Click nut DANG KY/DANG NHAP
        homePage.clickDangKyDangNhap();

        // Buoc 3: Nhap thong tin dang nhap
        LoginPage loginPage = new LoginPage(driver);
        loginPage.dangNhap(username, password);

        // Cho browser chuyen huong sang trang dung (khong dung Thread.sleep)
        waitForUrl(expectedUrl);

        // Verify: URL hien tai phai la URL homepage cua User
        String actualUrl = driver.getCurrentUrl();
        System.out.println(">>> URL sau dang nhap: " + actualUrl);
        Assert.assertEquals(actualUrl, expectedUrl, "URL sau dang nhap khong dung!");
    }

    /**
     * TC_LOGIN_002: Dang nhap thanh cong voi role Admin
     * Mong doi: URL sau khi dang nhap la /admin/welcome/
     */
    @Test(priority = 2, description = "TC_LOGIN_002 - Dang nhap thanh cong voi role Admin")
    public void TC_LOGIN_002_DangNhapThanhCong_Admin() {
        String username = ConfigReader.get("admin.username");
        String password = ConfigReader.get("admin.password");
        String expectedUrl = ConfigReader.get("admin.homepage.url");

        HomePage homePage = new HomePage(driver);
        homePage.clickDangKyDangNhap();

        LoginPage loginPage = new LoginPage(driver);
        loginPage.dangNhap(username, password);

        // Cho browser chuyen huong sang trang admin (khong dung Thread.sleep)
        waitForUrl(expectedUrl);

        String actualUrl = driver.getCurrentUrl();
        System.out.println(">>> URL sau dang nhap admin: " + actualUrl);
        Assert.assertEquals(actualUrl, expectedUrl, "URL admin sau dang nhap khong dung!");
    }

    /**
     * TC_LOGIN_003: Dang nhap that bai - sai mat khau
     * Mong doi: Hien thi "Mat khau khong khop."
     */
    @Test(priority = 3, description = "TC_LOGIN_003 - Dang nhap that bai - sai mat khau")
    public void TC_LOGIN_003_SaiMatKhau() {
        HomePage homePage = new HomePage(driver);
        homePage.clickDangKyDangNhap();

        LoginPage loginPage = new LoginPage(driver);
        // Nhap username dung nhung password SAI
        loginPage.dangNhap("huongdansudung", "SaiMatKhau123");

        // Verify: Loi "Mat khau khong khop" phai hien thi
        Assert.assertTrue(loginPage.isErrorSaiMatKhauDisplayed(),
                "Khong thay thong bao loi 'Mat khau khong khop.'");
    }

    /**
     * TC_LOGIN_004: Dang nhap that bai - username khong ton tai
     * Mong doi: Hien thi "Khong tim thay nguoi dung."
     */
    @Test(priority = 4, description = "TC_LOGIN_004 - Username khong ton tai")
    public void TC_LOGIN_004_UsernameKhongTonTai() {
        HomePage homePage = new HomePage(driver);
        homePage.clickDangKyDangNhap();

        LoginPage loginPage = new LoginPage(driver);
        loginPage.dangNhap("username_khongtontai_99999", "Password123@@");

        Assert.assertTrue(loginPage.isErrorKhongTimThayNguoiDungDisplayed(),
                "Khong thay thong bao loi 'Khong tim thay nguoi dung.'");
    }

    /**
     * TC_LOGIN_005: Bo trong username
     * Mong doi: Hien thi warning "Ten dang nhap/So dien thoai/Email khong duoc de trong"
     */
    @Test(priority = 5, description = "TC_LOGIN_005 - Bo trong username")
    public void TC_LOGIN_005_BoTrongUsername() {
        HomePage homePage = new HomePage(driver);
        homePage.clickDangKyDangNhap();

        LoginPage loginPage = new LoginPage(driver);
        // Chi nhap password, bo trong username
        loginPage.nhapPassword("Yen123@@");
        loginPage.clickDangNhapNgay();

        Assert.assertTrue(loginPage.isWarningUsernameEmptyDisplayed(),
                "Khong thay warning username trong!");
    }

    /**
     * TC_LOGIN_006: Bo trong password
     * Mong doi: Hien thi warning "Mat khau khong duoc de trong"
     */
    @Test(priority = 6, description = "TC_LOGIN_006 - Bo trong password")
    public void TC_LOGIN_006_BoTrongPassword() {
        HomePage homePage = new HomePage(driver);
        homePage.clickDangKyDangNhap();

        LoginPage loginPage = new LoginPage(driver);
        // Chi nhap username, bo trong password
        loginPage.nhapUsername("huongdansudung");
        loginPage.clickDangNhapNgay();

        Assert.assertTrue(loginPage.isWarningPasswordEmptyDisplayed(),
                "Khong thay warning password trong!");
    }

    /**
     * TC_LOGIN_007: Bo trong ca 2 truong
     * Mong doi: Hien thi ca 2 warning
     */
    @Test(priority = 7, description = "TC_LOGIN_007 - Bo trong ca 2 truong")
    public void TC_LOGIN_007_BoTrongCaHai() {
        HomePage homePage = new HomePage(driver);
        homePage.clickDangKyDangNhap();

        LoginPage loginPage = new LoginPage(driver);
        // Khong nhap gi, click luon
        loginPage.clickDangNhapNgay();

        // Verify ca 2 warning
        Assert.assertTrue(loginPage.isWarningUsernameEmptyDisplayed(),
                "Khong thay warning username!");
        Assert.assertTrue(loginPage.isWarningPasswordEmptyDisplayed(),
                "Khong thay warning password!");
    }

    /**
     * TC_LOGIN_008: Nhap sai dinh dang email
     * Mong doi: Hien thi warning "Email khong dung dinh dang"
     * LUU Y: Test nay co the fail neu he thong chap nhan username co @
     */
    @Test(priority = 8, description = "TC_LOGIN_008 - Email sai dinh dang")
    public void TC_LOGIN_008_EmailSaiDinhDang() {
        HomePage homePage = new HomePage(driver);
        homePage.clickDangKyDangNhap();

        LoginPage loginPage = new LoginPage(driver);
        // Nhap email co dau @ nhung sai dinh dang
        loginPage.nhapUsername("abc@@gmail");
        loginPage.nhapPassword("Yen123@@");
        loginPage.clickDangNhapNgay();

        Assert.assertTrue(loginPage.isWarningEmailInvalidDisplayed(),
                "Khong thay warning email sai dinh dang!");
    }

    /**
     * TC_LOGIN_009: Toggle hien/an mat khau
     * Mong doi: Mac dinh type="password", sau khi click icon thanh type="text"
     */
    @Test(priority = 9, description = "TC_LOGIN_009 - Toggle hien/an mat khau")
    public void TC_LOGIN_009_ToggleHienAnPassword() {
        HomePage homePage = new HomePage(driver);
        homePage.clickDangKyDangNhap();

        LoginPage loginPage = new LoginPage(driver);
        loginPage.nhapPassword("Yen123@@");

        // Ban dau password phai duoc an (type="password")
        String typeBefore = loginPage.getPasswordInputType();
        Assert.assertEquals(typeBefore, "password", "Password khong duoc an mac dinh!");

        // Click icon toggle
        loginPage.clickIconTogglePassword();

        // Sau khi click, password phai hien (type="text")
        String typeAfter = loginPage.getPasswordInputType();
        Assert.assertEquals(typeAfter, "text", "Password khong duoc hien sau khi click icon!");
    }

    /**
     * TC_LOGIN_010: Popup dang nhap hien thi khi click nut
     * Mong doi: Popup voi o username/password hien thi
     */
    @Test(priority = 10, description = "TC_LOGIN_010 - Popup dang nhap hien thi")
    public void TC_LOGIN_010_PopupHienThi() {
        HomePage homePage = new HomePage(driver);

        // Truoc khi click, popup khong hien
        // Sau khi click, popup phai hien
        homePage.clickDangKyDangNhap();

        LoginPage loginPage = new LoginPage(driver);
        Assert.assertTrue(loginPage.isPopupDisplayed(), "Popup dang nhap khong hien thi!");
    }
}