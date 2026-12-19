package com.example.library.controller;

import com.example.library.common.Result;
import com.example.library.service.BookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 系统接口：提供环境健康检查，确认后端与数据库连接正常
 */
@RestController
@RequestMapping("/api")
public class SystemController {

    private static final Logger log = LoggerFactory.getLogger(SystemController.class);
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final BookService bookService;

    public SystemController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("service", "library-backend");
        data.put("time", LocalDateTime.now().format(TIME_FORMATTER));
        try {
            data.put("database", "UP");
            data.put("bookCount", bookService.count());
            data.put("status", "UP");
        } catch (Exception e) {
            log.warn("数据库连接检查失败：{}", e.getMessage());
            data.put("database", "DOWN");
            data.put("bookCount", 0);
            data.put("status", "DEGRADED");
        }
        return Result.success(data);
    }
}
