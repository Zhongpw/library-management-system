package com.example.library.controller;

import com.example.library.annotation.RequireAdmin;
import com.example.library.common.PageResult;
import com.example.library.common.Result;
import com.example.library.dto.BorrowRequest;
import com.example.library.entity.SysUser;
import com.example.library.interceptor.AuthInterceptor;
import com.example.library.service.BorrowRecordService;
import com.example.library.vo.BorrowRecordVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 借阅记录接口：管理员办理借阅/归还，登录用户按权限查询借阅记录
 */
@RestController
@RequestMapping("/api/borrow-records")
public class BorrowRecordController {

    private final BorrowRecordService borrowRecordService;

    public BorrowRecordController(BorrowRecordService borrowRecordService) {
        this.borrowRecordService = borrowRecordService;
    }

    @GetMapping
    public Result<PageResult<BorrowRecordVO>> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String readerName,
            @RequestParam(required = false) String bookName,
            @RequestParam(required = false) String status,
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ATTRIBUTE) SysUser currentUser) {
        return Result.success(borrowRecordService.pageBorrowRecords(page, size, readerName, bookName, status, currentUser));
    }

    @PostMapping
    @RequireAdmin
    public Result<BorrowRecordVO> borrow(@Valid @RequestBody BorrowRequest request) {
        return Result.success(borrowRecordService.borrowBook(request));
    }

    @PostMapping("/{id}/return")
    @RequireAdmin
    public Result<BorrowRecordVO> returnBook(@PathVariable Long id) {
        return Result.success(borrowRecordService.returnBook(id));
    }
}
