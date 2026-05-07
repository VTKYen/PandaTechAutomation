package com.pandatech.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Class ConfigReader: Doc thong tin tu file config.properties
 * Muc dich: Tach URL, tai khoan ra khoi code de de thay doi
 */
public class ConfigReader {

    // Bien luu tru noi dung file config
    private static Properties properties;

    // Duong dan file config (tinh tu goc project)
    private static final String CONFIG_PATH = "src/test/resources/config.properties";

    /**
     * Ham khoi tao: Doc file config.properties va nap vao bien properties
     * Goi 1 lan duy nhat khi class duoc su dung lan dau
     *
     * Dung try-with-resources: Java tu dong dong file du co loi hay khong
     */
    static {
        try (FileInputStream file = new FileInputStream(CONFIG_PATH)) {
            properties = new Properties();
            properties.load(file);
        } catch (IOException e) {
            System.out.println("LOI: Khong doc duoc file config tai: " + CONFIG_PATH);
            e.printStackTrace();
        }
    }

    /**
     * Ham lay gia tri theo key
     * @param key Ten key trong file config (vd: "base.url")
     * @return Gia tri tuong ung (vd: "https://nhaphang-dev...")
     */
    public static String get(String key) {
        return properties.getProperty(key);
    }
}