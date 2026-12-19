package com.example.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.library.common.BusinessException;
import com.example.library.common.PageResult;
import com.example.library.dto.BorrowRequest;
import com.example.library.entity.Book;
import com.example.library.entity.BorrowRecord;
import com.example.library.entity.Reader;
import com.example.library.entity.SysUser;
import com.example.library.mapper.BookMapper;
import com.example.library.mapper.BorrowRecordMapper;
import com.example.library.mapper.ReaderMapper;
import com.example.library.service.BorrowRecordService;
import com.example.library.vo.BorrowRecordVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class BorrowRecordServiceImpl extends ServiceImpl<BorrowRecordMapper, BorrowRecord> implements BorrowRecordService {

    private final BookMapper bookMapper;
    private final ReaderMapper readerMapper;

    public BorrowRecordServiceImpl(BookMapper bookMapper, ReaderMapper readerMapper) {
        this.bookMapper = bookMapper;
        this.readerMapper = readerMapper;
    }

    @Override
    public long countUnreturnedByBookId(Long bookId) {
        return count(Wrappers.<BorrowRecord>lambdaQuery()
                .eq(BorrowRecord::getBookId, bookId)
                .eq(BorrowRecord::getStatus, STATUS_BORROWED));
    }

    @Override
    public long countByBookId(Long bookId) {
        return count(Wrappers.<BorrowRecord>lambdaQuery().eq(BorrowRecord::getBookId, bookId));
    }

    @Override
    public long countUnreturnedByReaderId(Long readerId) {
        return count(Wrappers.<BorrowRecord>lambdaQuery()
                .eq(BorrowRecord::getReaderId, readerId)
                .eq(BorrowRecord::getStatus, STATUS_BORROWED));
    }

    @Override
    public long countByReaderId(Long readerId) {
        return count(Wrappers.<BorrowRecord>lambdaQuery().eq(BorrowRecord::getReaderId, readerId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BorrowRecordVO borrowBook(BorrowRequest request) {
        Long readerId = request.getReaderId();
        Long bookId = request.getBookId();

        Reader reader = readerMapper.selectById(readerId);
        if (reader == null) {
            throw new BusinessException(404, "读者不存在");
        }

        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new BusinessException(404, "图书不存在");
        }
        if (book.getAvailableStock() == null || book.getAvailableStock() <= 0) {
            throw new BusinessException(409, "图书可借库存不足，无法借阅");
        }

        // 条件更新：库存大于 0 才减 1，避免并发超借和库存出现负数
        int updated = bookMapper.update(null, Wrappers.<Book>lambdaUpdate()
                .eq(Book::getId, bookId)
                .gt(Book::getAvailableStock, 0)
                .setSql("available_stock = available_stock - 1"));
        if (updated == 0) {
            throw new BusinessException(409, "图书可借库存不足，无法借阅");
        }

        BorrowRecord record = new BorrowRecord();
        record.setBookId(bookId);
        record.setReaderId(readerId);
        record.setBorrowTime(LocalDateTime.now());
        record.setReturnTime(null);
        record.setStatus(STATUS_BORROWED);
        save(record);

        BorrowRecord saved = getById(record.getId());
        Book latestBook = bookMapper.selectById(bookId);
        return BorrowRecordVO.from(saved, latestBook, reader);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BorrowRecordVO returnBook(Long id) {
        BorrowRecord record = getById(id);
        if (record == null) {
            throw new BusinessException(404, "借阅记录不存在");
        }
        if (STATUS_RETURNED.equals(record.getStatus())) {
            throw new BusinessException(409, "该借阅记录已归还，不能重复归还");
        }

        LocalDateTime returnTime = LocalDateTime.now();
        // 条件更新：只有借阅中的记录才能归还，避免并发重复归还导致库存多加
        int updated = baseMapper.update(null, Wrappers.<BorrowRecord>lambdaUpdate()
                .eq(BorrowRecord::getId, id)
                .eq(BorrowRecord::getStatus, STATUS_BORROWED)
                .set(BorrowRecord::getStatus, STATUS_RETURNED)
                .set(BorrowRecord::getReturnTime, returnTime));
        if (updated == 0) {
            throw new BusinessException(409, "该借阅记录已归还，不能重复归还");
        }

        int stockUpdated = bookMapper.update(null, Wrappers.<Book>lambdaUpdate()
                .eq(Book::getId, record.getBookId())
                .setSql("available_stock = available_stock + 1"));
        if (stockUpdated == 0) {
            throw new BusinessException(404, "图书不存在");
        }

        BorrowRecord latest = getById(id);
        Book book = bookMapper.selectById(record.getBookId());
        Reader reader = readerMapper.selectById(record.getReaderId());
        return BorrowRecordVO.from(latest, book, reader);
    }

    @Override
    public PageResult<BorrowRecordVO> pageBorrowRecords(long page, long size, String readerName, String bookName,
                                                        String status, SysUser currentUser) {
        if (page < 1) {
            throw new BusinessException(400, "页码必须大于等于1");
        }
        if (size < 1 || size > 100) {
            throw new BusinessException(400, "每页数量必须在1到100之间");
        }

        LambdaQueryWrapper<BorrowRecord> wrapper = Wrappers.lambdaQuery();

        // 普通用户只能查看与自己账号关联的读者的借阅记录
        boolean isAdmin = "ADMIN".equals(currentUser.getRole());
        if (!isAdmin) {
            Reader ownReader = readerMapper.selectOne(Wrappers.<Reader>lambdaQuery()
                    .eq(Reader::getUserId, currentUser.getId()));
            if (ownReader == null) {
                return PageResult.empty(page, size);
            }
            wrapper.eq(BorrowRecord::getReaderId, ownReader.getId());
        }

        if (StringUtils.hasText(readerName)) {
            List<Reader> matchedReaders = readerMapper.selectList(Wrappers.<Reader>lambdaQuery()
                    .select(Reader::getId)
                    .like(Reader::getReaderName, readerName.trim()));
            if (matchedReaders.isEmpty()) {
                return PageResult.empty(page, size);
            }
            List<Long> readerIds = new ArrayList<>();
            for (Reader reader : matchedReaders) {
                readerIds.add(reader.getId());
            }
            wrapper.in(BorrowRecord::getReaderId, readerIds);
        }

        if (StringUtils.hasText(bookName)) {
            List<Book> matchedBooks = bookMapper.selectList(Wrappers.<Book>lambdaQuery()
                    .select(Book::getId)
                    .like(Book::getBookName, bookName.trim()));
            if (matchedBooks.isEmpty()) {
                return PageResult.empty(page, size);
            }
            List<Long> bookIds = new ArrayList<>();
            for (Book book : matchedBooks) {
                bookIds.add(book.getId());
            }
            wrapper.in(BorrowRecord::getBookId, bookIds);
        }

        if (StringUtils.hasText(status)) {
            String normalizedStatus = status.trim().toUpperCase();
            if (!STATUS_BORROWED.equals(normalizedStatus) && !STATUS_RETURNED.equals(normalizedStatus)) {
                throw new BusinessException(400, "借阅状态只能为 BORROWED 或 RETURNED");
            }
            wrapper.eq(BorrowRecord::getStatus, normalizedStatus);
        }

        wrapper.orderByDesc(BorrowRecord::getBorrowTime).orderByDesc(BorrowRecord::getId);

        Page<BorrowRecord> recordPage = page(new Page<>(page, size), wrapper);
        List<BorrowRecordVO> voList = toVoList(recordPage.getRecords());

        Page<BorrowRecordVO> voPage = new Page<>(recordPage.getCurrent(), recordPage.getSize(), recordPage.getTotal());
        voPage.setRecords(voList);
        return PageResult.of(voPage);
    }

    private List<BorrowRecordVO> toVoList(List<BorrowRecord> records) {
        if (records == null || records.isEmpty()) {
            return new ArrayList<>();
        }

        Set<Long> bookIds = new HashSet<>();
        Set<Long> readerIds = new HashSet<>();
        for (BorrowRecord record : records) {
            bookIds.add(record.getBookId());
            readerIds.add(record.getReaderId());
        }

        Map<Long, Book> bookMap = new HashMap<>();
        for (Book book : bookMapper.selectBatchIds(bookIds)) {
            bookMap.put(book.getId(), book);
        }

        Map<Long, Reader> readerMap = new HashMap<>();
        for (Reader reader : readerMapper.selectBatchIds(readerIds)) {
            readerMap.put(reader.getId(), reader);
        }

        List<BorrowRecordVO> result = new ArrayList<>();
        for (BorrowRecord record : records) {
            result.add(BorrowRecordVO.from(record, bookMap.get(record.getBookId()), readerMap.get(record.getReaderId())));
        }
        return result;
    }
}
