package com.volunbridge.aidlink.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 專門處理 StockException 的例外。
     * 當應用程式中任何地方拋出 StockException 時，這個方法會被觸發。
     * @param ex 捕捉到的 StockException
     * @param request 原始的 Web 請求
     * @return 一個包含錯誤訊息的 ResponseEntity，HTTP 狀態碼為 400 (Bad Request)
     */
    @ExceptionHandler(StockException.class)
    public ResponseEntity<Map<String, String>> handleStockException(StockException ex, WebRequest request) {
        // 建立一個包含錯誤訊息的 Map，格式為 {"error": "您的錯誤訊息"}
        Map<String, String> body = Map.of("error", ex.getMessage());
        
        // 回傳 400 Bad Request 狀態碼和錯誤訊息
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    // 您未來可以在這裡新增更多針對不同例外的 @ExceptionHandler
}
