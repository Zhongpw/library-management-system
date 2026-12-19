package com.example.library.vo;

import com.example.library.entity.Book;
import com.example.library.entity.BorrowRecord;
import com.example.library.entity.Reader;

import java.time.LocalDateTime;

/**
 * 借阅记录返回结构，包含图书名称和读者姓名
 */
public class BorrowRecordVO {

    private Long id;
    private Long bookId;
    private String bookName;
    private String isbn;
    private Long readerId;
    private String readerName;
    private String readerNo;
    private LocalDateTime borrowTime;
    private LocalDateTime returnTime;
    private String status;
    private LocalDateTime createTime;

    public static BorrowRecordVO from(BorrowRecord record, Book book, Reader reader) {
        BorrowRecordVO vo = new BorrowRecordVO();
        vo.setId(record.getId());
        vo.setBookId(record.getBookId());
        vo.setReaderId(record.getReaderId());
        vo.setBorrowTime(record.getBorrowTime());
        vo.setReturnTime(record.getReturnTime());
        vo.setStatus(record.getStatus());
        vo.setCreateTime(record.getCreateTime());
        if (book != null) {
            vo.setBookName(book.getBookName());
            vo.setIsbn(book.getIsbn());
        }
        if (reader != null) {
            vo.setReaderName(reader.getReaderName());
            vo.setReaderNo(reader.getReaderNo());
        }
        return vo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public String getBookName() {
        return bookName;
    }

    public void setBookName(String bookName) {
        this.bookName = bookName;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public Long getReaderId() {
        return readerId;
    }

    public void setReaderId(Long readerId) {
        this.readerId = readerId;
    }

    public String getReaderName() {
        return readerName;
    }

    public void setReaderName(String readerName) {
        this.readerName = readerName;
    }

    public String getReaderNo() {
        return readerNo;
    }

    public void setReaderNo(String readerNo) {
        this.readerNo = readerNo;
    }

    public LocalDateTime getBorrowTime() {
        return borrowTime;
    }

    public void setBorrowTime(LocalDateTime borrowTime) {
        this.borrowTime = borrowTime;
    }

    public LocalDateTime getReturnTime() {
        return returnTime;
    }

    public void setReturnTime(LocalDateTime returnTime) {
        this.returnTime = returnTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
