package com.example.library.controller;

import com.example.library.annotation.RequireAdmin;
import com.example.library.common.PageResult;
import com.example.library.common.Result;
import com.example.library.dto.BookRequest;
import com.example.library.entity.Book;
import com.example.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 图书接口：分页查询、搜索筛选、详情及管理员增删改
 */
@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public Result<PageResult<Book>> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String bookName,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword) {
        return Result.success(bookService.pageBooks(page, size, bookName, author, category, keyword));
    }

    @GetMapping("/{id}")
    public Result<Book> detail(@PathVariable Long id) {
        return Result.success(bookService.getBookDetail(id));
    }

    @PostMapping
    @RequireAdmin
    public Result<Book> create(@Valid @RequestBody BookRequest request) {
        return Result.success(bookService.createBook(request));
    }

    @PutMapping("/{id}")
    @RequireAdmin
    public Result<Book> update(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
        return Result.success(bookService.updateBook(id, request));
    }

    @DeleteMapping("/{id}")
    @RequireAdmin
    public Result<Void> delete(@PathVariable Long id) {
        bookService.deleteBook(id);
        return Result.success();
    }
}
