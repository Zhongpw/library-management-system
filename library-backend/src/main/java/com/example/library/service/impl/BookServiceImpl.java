package com.example.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.library.common.BusinessException;
import com.example.library.common.PageResult;
import com.example.library.dto.BookRequest;
import com.example.library.entity.Book;
import com.example.library.mapper.BookMapper;
import com.example.library.service.BookService;
import com.example.library.service.BorrowRecordService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class BookServiceImpl extends ServiceImpl<BookMapper, Book> implements BookService {

    private final BorrowRecordService borrowRecordService;

    public BookServiceImpl(BorrowRecordService borrowRecordService) {
        this.borrowRecordService = borrowRecordService;
    }

    @Override
    public PageResult<Book> pageBooks(long page, long size, String bookName, String author, String category, String keyword) {
        if (page < 1) {
            throw new BusinessException(400, "页码必须大于等于1");
        }
        if (size < 1 || size > 100) {
            throw new BusinessException(400, "每页数量必须在1到100之间");
        }

        LambdaQueryWrapper<Book> wrapper = Wrappers.lambdaQuery();
        if (StringUtils.hasText(bookName)) {
            wrapper.like(Book::getBookName, bookName.trim());
        }
        if (StringUtils.hasText(author)) {
            wrapper.like(Book::getAuthor, author.trim());
        }
        if (StringUtils.hasText(category)) {
            wrapper.eq(Book::getCategory, category.trim());
        }
        if (StringUtils.hasText(keyword)) {
            String value = keyword.trim();
            wrapper.and(w -> w.like(Book::getBookName, value).or().like(Book::getAuthor, value));
        }
        wrapper.orderByAsc(Book::getId);

        Page<Book> result = page(new Page<>(page, size), wrapper);
        return PageResult.of(result);
    }

    @Override
    public Book getBookDetail(Long id) {
        Book book = getById(id);
        if (book == null) {
            throw new BusinessException(404, "图书不存在");
        }
        return book;
    }

    @Override
    public Book createBook(BookRequest request) {
        validateStock(request);
        String isbn = request.getIsbn().trim();
        if (count(Wrappers.<Book>lambdaQuery().eq(Book::getIsbn, isbn)) > 0) {
            throw new BusinessException(409, "ISBN已存在");
        }

        Book book = new Book();
        book.setIsbn(isbn);
        book.setBookName(request.getBookName().trim());
        book.setAuthor(request.getAuthor().trim());
        book.setPublisher(trimToNull(request.getPublisher()));
        book.setCategory(trimToNull(request.getCategory()));
        book.setPrice(request.getPrice());
        book.setTotalStock(request.getTotalStock());
        book.setAvailableStock(request.getAvailableStock());
        book.setDescription(trimToNull(request.getDescription()));
        save(book);
        return getById(book.getId());
    }

    @Override
    public Book updateBook(Long id, BookRequest request) {
        if (getById(id) == null) {
            throw new BusinessException(404, "图书不存在");
        }
        validateStock(request);
        String isbn = request.getIsbn().trim();
        if (count(Wrappers.<Book>lambdaQuery()
                .eq(Book::getIsbn, isbn)
                .ne(Book::getId, id)) > 0) {
            throw new BusinessException(409, "ISBN已存在");
        }

        boolean updated = lambdaUpdate()
                .eq(Book::getId, id)
                .set(Book::getIsbn, isbn)
                .set(Book::getBookName, request.getBookName().trim())
                .set(Book::getAuthor, request.getAuthor().trim())
                .set(Book::getPublisher, trimToNull(request.getPublisher()))
                .set(Book::getCategory, trimToNull(request.getCategory()))
                .set(Book::getPrice, request.getPrice())
                .set(Book::getTotalStock, request.getTotalStock())
                .set(Book::getAvailableStock, request.getAvailableStock())
                .set(Book::getDescription, trimToNull(request.getDescription()))
                .update();
        if (!updated) {
            throw new BusinessException(404, "图书不存在");
        }
        return getById(id);
    }

    @Override
    public void deleteBook(Long id) {
        if (getById(id) == null) {
            throw new BusinessException(404, "图书不存在");
        }
        if (borrowRecordService.countUnreturnedByBookId(id) > 0) {
            throw new BusinessException(409, "该图书存在未归还的借阅记录，无法删除");
        }
        if (borrowRecordService.countByBookId(id) > 0) {
            throw new BusinessException(409, "该图书存在借阅历史记录，无法删除");
        }
        removeById(id);
    }

    private void validateStock(BookRequest request) {
        if (request.getAvailableStock() > request.getTotalStock()) {
            throw new BusinessException(400, "可借数量不能大于馆藏总数");
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
