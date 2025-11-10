package com.volunbridge.aidlink.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.stream.Collectors;

@Getter
@AllArgsConstructor
public enum DriverLicense {

    CLASS_C(1, "普通小型車"),

    MOTORCYCLE_REGULAR(2, "普通重型機車"),

    MOTORCYCLE_LARGE(3, "大型重型機車"),

    CLASS_B(4, "普通大貨車"),

    CLASS_A(5, "普通大客車"),

    CLASS_A_TRAILER(6, "職業聯結車");

    private final int code;
    private final String name;

    /**
     * 根據代碼 (code) 查找對應的駕駛執照名稱 (name)。
     * * @param code 要查找的執照代碼。
     * @return 對應執照類別的中文名稱。
     * @throws IllegalArgumentException 如果代碼不存在於任何枚舉常量中。
     */
    public static String getNameByCode(int code) {
        for (DriverLicense license : DriverLicense.values()) {
            if (license.code == code) {
                return license.name;
            }
        }
        throw new IllegalArgumentException("無效的駕駛執照代碼: " + code);
    }

    public static int getCodeByName(String name) {
        for (DriverLicense license : DriverLicense.values()) {
            if (license.name.equals(name)) {
                return license.code;
            }
        }
        throw new IllegalArgumentException("無效的駕駛執照名稱: " + name);
    }

    /**
     * 根據逗號分隔的代碼字串 (例如 "1,2,3")，查找對應的所有駕駛執照名稱，
     * 並以逗號分隔的字串形式返回 (例如 "普通小型車, 普通重型機車, 大型重型機車")。
     * * @param codesString 包含逗號分隔代碼的字串。
     * @return 逗號分隔的執照名稱字串。如果輸入為 null 或空字串，返回空字串。
     * @throws IllegalArgumentException 如果代碼字串中包含任何無效的代碼或格式錯誤。
     */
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
