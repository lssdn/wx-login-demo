package com.mapler.utils;

import java.util.UUID;

public class StringTools {
    //字符串的空判定
    public static Boolean isEmpty(String str) {
        if (null == str || "".equals(str.trim()) || "null".equals(str)) {
            return true;
        } else {
            return false;
        }
    }

    //获取文件后缀
    public static String getFileSuffix(String fileName) {
        int index = fileName.lastIndexOf(".");
        if (index == -1) {
            // 返回默认后缀 .jpg
            return ".jpg";
        }
        return fileName.substring(index);
    }

    //获取文件名
    public static String getFileName(String fileName) {
        return fileName.substring(0, fileName.lastIndexOf("."));
    }

    //转义HTML 防止HTML注入
    public static String escapeHtml(String content) {
        if (isEmpty(content)) {
            return content;
        }
        content = content.replace("<", "&lt;");
        content = content.replace(" ", "&nbsp;");
        content = content.replace("\n", "<br>");
        return content;
    }

    public static boolean pathIsOk(String filePath) {
        if (StringTools.isEmpty(filePath)) {
            //空路径ok
            return true;
        }
        if (filePath.contains("../") || filePath.contains("..\\")) {
            return false;//不允许越级
        }
        return true;
    }

    public static String generateRandomEmail() {
        String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 8);
        return uuid + "@wxuser.temp";
    }
}
