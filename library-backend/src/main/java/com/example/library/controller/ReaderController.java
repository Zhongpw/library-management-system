package com.example.library.controller;

import com.example.library.annotation.RequireAdmin;
import com.example.library.common.Result;
import com.example.library.dto.ReaderRequest;
import com.example.library.entity.Reader;
import com.example.library.service.ReaderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 读者接口：仅管理员可访问
 */
@RestController
@RequestMapping("/api/readers")
@RequireAdmin
public class ReaderController {

    private final ReaderService readerService;

    public ReaderController(ReaderService readerService) {
        this.readerService = readerService;
    }

    @GetMapping
    public Result<List<Reader>> list() {
        return Result.success(readerService.listAll());
    }

    @PostMapping
    public Result<Reader> create(@Valid @RequestBody ReaderRequest request) {
        return Result.success(readerService.createReader(request));
    }

    @PutMapping("/{id}")
    public Result<Reader> update(@PathVariable Long id, @Valid @RequestBody ReaderRequest request) {
        return Result.success(readerService.updateReader(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        readerService.deleteReader(id);
        return Result.success();
    }
}
