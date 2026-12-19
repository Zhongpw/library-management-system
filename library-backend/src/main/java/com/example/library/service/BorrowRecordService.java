package com.example.library.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.library.common.PageResult;
import com.example.library.dto.BorrowRequest;
import com.example.library.entity.BorrowRecord;
import com.example.library.entity.SysUser;
import com.example.library.vo.BorrowRecordVO;

public interface BorrowRecordService extends IService<BorrowRecord> {

    String STATUS_BORROWED = "BORROWED";
    String STATUS_RETURNED = "RETURNED";

    long countUnreturnedByBookId(Long bookId);

    long countByBookId(Long bookId);

    long countUnreturnedByReaderId(Long readerId);

    long countByReaderId(Long readerId);

    BorrowRecordVO borrowBook(BorrowRequest request);

    BorrowRecordVO returnBook(Long id);

    PageResult<BorrowRecordVO> pageBorrowRecords(long page, long size, String readerName, String bookName,
                                                 String status, SysUser currentUser);
}
