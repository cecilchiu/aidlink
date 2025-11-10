
package com.volunbridge.aidlink.dto;

// 內部 DTO: 對應 claims 陣列中的物件
public record ClaimDto(
    String ename,
    String cname,
    String value
) {}
