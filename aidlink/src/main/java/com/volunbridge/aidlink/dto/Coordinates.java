package com.volunbridge.aidlink.dto;

/**
 * 一個簡單的資料紀錄 (Record)，用於存放經緯度。
 * @param lat 緯度 (Latitude)
 * @param lon 經度 (Longitude)
 */
public record Coordinates(double lat, double lon) {
}
