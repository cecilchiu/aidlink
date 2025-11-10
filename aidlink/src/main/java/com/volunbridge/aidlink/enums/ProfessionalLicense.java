package com.volunbridge.aidlink.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.stream.Collectors;

@Getter
@AllArgsConstructor
public enum ProfessionalLicense {

    /** 醫療與健康執照，如醫師、護士等。*/
    MEDICAL(1, "醫療與健康"),

    /** 法律執照，如律師、公證人等。*/
    LEGAL(2, "法律服務"),

    /** 金融與會計執照，如 CPA、CFA 等。*/
    FINANCIAL(3, "金融與會計"),

    /** 工程與建築執照，如工程師、建築師。*/
    ENGINEERING(4, "工程與建築"),

    /** 資訊技術與軟體執照，如 CISSP、PMP 等。*/
    IT_SOFTWARE(5, "資訊技術與軟體"),

    /** 教育領域執照，如教師資格證。*/
    EDUCATION(6, "教育領域"),

    /** 房地產領域執照，如經紀人、估價師。*/
    REAL_ESTATE(7, "房地產"),

    /** 技術行業/熟練工種執照。*/
    TRADE_SKILL(8, "技術行業"),

    /** 交通運輸執照，如 CDL、飛行員執照。*/
    TRANSPORTATION(9, "交通運輸"),

    /** 公共安全執照，如警察、消防員。*/
    PUBLIC_SAFETY(10, "公共安全");

    /** 執照類別的唯一整數代碼。*/
    private  int code;

    /** 執照類別的中文名稱。*/
    private  String name;

    /**
     * 根據代碼 (code) 查找對應的專業執照名稱 (name)。
     * * @param code 要查找的執照代碼。
     * @return 對應執照類別的中文名稱。
     * @throws IllegalArgumentException 如果代碼不存在於任何枚舉常量中。
     */
    public static String getNameByCode(int code) {
        for (ProfessionalLicense license : ProfessionalLicense.values()) {
            if (license.code == code) {
                return license.name;
            }
        }
        throw new IllegalArgumentException("無效的專業執照代碼: " + code);
    }

    public static int getCodeByName(String name) {
        for (ProfessionalLicense license : ProfessionalLicense.values()) {
            if (license.name.equals(name)) {
                return license.code;
            }
        }
        throw new IllegalArgumentException("無效的專業執照名稱: " + name);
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
