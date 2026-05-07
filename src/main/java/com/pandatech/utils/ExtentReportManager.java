package com.pandatech.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Class ExtentReportManager: Quan ly viec tao bao cao HTML
 * Moi lan chay test se sinh 1 file HTML moi voi timestamp
 */
public class ExtentReportManager {

    // Doi tuong report chinh (1 report chung cho ca bo test)
    private static ExtentReports extentReports;

    // Doi tuong test hien tai (moi test case la 1 ExtentTest)
    // Dung ThreadLocal de chay song song an toan
    private static ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

    /**
     * Ham khoi tao report - goi 1 lan khi bat dau bo test
     */
    public static void initReport() {
        if (extentReports == null) {
            // Ten file report co timestamp: PandaTech_Report_yyyyMMdd_HHmmss.html
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String reportPath = System.getProperty("user.dir") + "/reports/PandaTech_Report_" + timestamp + ".html";

            // Cau hinh giao dien report
            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
            sparkReporter.config().setTheme(Theme.DARK);           // Giao dien toi (nhin dep)
            sparkReporter.config().setDocumentTitle("PandaTech Automation Report");
            sparkReporter.config().setReportName("Bao cao kiem thu tu dong - PandaTech");
            sparkReporter.config().setTimeStampFormat("dd/MM/yyyy HH:mm:ss");

            // Tao report
            extentReports = new ExtentReports();
            extentReports.attachReporter(sparkReporter);

            // Thong tin he thong (hien o dau report)
            extentReports.setSystemInfo("Du an", "PandaTech Automation Testing");
            extentReports.setSystemInfo("Moi truong", "Dev");
            extentReports.setSystemInfo("URL", "https://nhaphang-dev.pandatech.hilab.cloud/");
            extentReports.setSystemInfo("Trinh duyet", "Chrome 147");
            extentReports.setSystemInfo("He dieu hanh", System.getProperty("os.name"));
            extentReports.setSystemInfo("Nguoi thuc hien", "Tester Automation");

            System.out.println(">>> Da khoi tao bao cao: " + reportPath);
        }
    }

    /**
     * Tao 1 entry test moi trong report
     * @param testName Ten test case
     * @param description Mo ta test
     */
    public static ExtentTest createTest(String testName, String description) {
        ExtentTest test = extentReports.createTest(testName, description);
        extentTest.set(test);
        return test;
    }

    /**
     * Lay test hien tai de log
     */
    public static ExtentTest getTest() {
        return extentTest.get();
    }

    /**
     * Ghi report ra file HTML (goi khi ket thuc bo test)
     */
    public static void flushReport() {
        if (extentReports != null) {
            extentReports.flush();
            System.out.println(">>> Bao cao da duoc luu thanh cong");
        }
    }
}