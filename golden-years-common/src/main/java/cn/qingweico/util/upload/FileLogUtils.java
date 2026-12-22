package cn.qingweico.util.upload;

import java.util.regex.Pattern;

/** 避免文件名或路径中的控制字符将一条上传日志拆成多行  */
public final class FileLogUtils {
    private static final Pattern CONTROL_CHARS = Pattern.compile("[\\p{Cc}\\p{Zl}\\p{Zp}]");

    private FileLogUtils() {
    }

    public static String singleLine(String value) {
        return value == null ? "-" : CONTROL_CHARS.matcher(value).replaceAll(" ");
    }
}
