package org.example.lab.util;

import org.apache.commons.codec.digest.DigestUtils;

public class MD5Util {

    public static String md5(String str) {
        return DigestUtils.md5Hex(str);
    }

    public static String encryptPassword(String password) {
        return md5(password);
    }

    public static boolean verifyPassword(String rawPassword, String encryptedPassword) {
        return md5(rawPassword).equals(encryptedPassword);
    }
}
