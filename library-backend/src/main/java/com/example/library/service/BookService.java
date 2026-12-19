package com.example.library.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.library.common.PageResult;
import com.example.library.dto.BookRequest;
import com.example.library.entity.Book;

public interface BookService extends IService<Book> {

    PageResult<Book> pageBooks(long page, long size, String bookName, String author, String category, String keyword);

    Book getBookDetail(Long id);

    Book createBook(BookRequest request);

    Book updateBook(Long id, BookRequest request);

    void deleteBook(Long id);
}
