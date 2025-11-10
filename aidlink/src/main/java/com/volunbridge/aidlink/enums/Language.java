package com.volunbridge.aidlink.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.stream.Collectors;

@Getter
@AllArgsConstructor
public enum Language {

    MANDARIN(1, "國語"),

    TAIWANESE_HOKKIEN(2, "臺灣閩南語"),

    HAKKA(3, "客家語"),

    FORMOSAN_LANGUAGES(4, "臺灣原住民族語"),

    ENGLISH(5, "英語"),

    JAPANESE(6, "日語");

    private  int code;

    private String name;

    /**
     * 根據代碼 (code) 查找對應的語言名稱 (name)。
     * * @param code 要查找的語言代碼。
     * @return 對應語言的中文名稱。
     * @throws IllegalArgumentException 如果代碼不存在於任何枚舉常量中。
     */
    public static String getNameByCode(int code) {
        for (Language lang : Language.values()) {
            if (lang.code == code) {
                return lang.name;
            }
        }
        throw new IllegalArgumentException("無效的語言代碼: " + code);
    }

    public static int getCodeByName(String name) {
        for (Language lang : Language.values()) {
            if (lang.name.equals(name)) {
                return lang.code;
            }
        }
        throw new IllegalArgumentException("無效的語言名稱: " + name);
    }

    public static String getNamesByCodes(String codesString) {
        if (codesString == null || codesString.trim().isEmpty()) {
            return "";
        }

        return Arrays.stream(codesString.split(","))
                .map(String::trim) // 移除代碼周圍的空白字元
                .filter(codeStr -> !codeStr.isEmpty()) // 過濾掉空字串（例如 "1,,2" 的中間）
                .map(codeStr -> {
                    try {
                        int code = Integer.parseInt(codeStr);
                        return getNameByCode(code);
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("代碼格式錯誤，非數字: " + codeStr, e);
                    }
                })
                .collect(Collectors.joining(","));
    }
}
