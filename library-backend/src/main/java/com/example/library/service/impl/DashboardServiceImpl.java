package com.example.library.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.library.entity.BorrowRecord;
import com.example.library.mapper.BookMapper;
import com.example.library.mapper.BorrowRecordMapper;
import com.example.library.mapper.ReaderMapper;
import com.example.library.service.BorrowRecordService;
import com.example.library.service.DashboardService;
import com.example.library.vo.CategoryStatVO;
import com.example.library.vo.DashboardStatsVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final BookMapper bookMapper;
    private final ReaderMapper readerMapper;
    private final BorrowRecordMapper borrowRecordMapper;

    public DashboardServiceImpl(BookMapper bookMapper, ReaderMapper readerMapper, BorrowRecordMapper borrowRecordMapper) {
        this.bookMapper = bookMapper;
        this.readerMapper = readerMapper;
        this.borrowRecordMapper = borrowRecordMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardStatsVO getStats() {
        DashboardStatsVO stats = new DashboardStatsVO();
        stats.setTotalBookCount(zeroIfNull(bookMapper.sumTotalStock()));
        stats.setAvailableBookCount(zeroIfNull(bookMapper.sumAvailableStock()));
        stats.setBookTypeCount(zeroIfNull(bookMapper.selectCount(null)));
        stats.setReaderCount(zeroIfNull(readerMapper.selectCount(null)));
        stats.setBorrowedCount(zeroIfNull(borrowRecordMapper.selectCount(
                Wrappers.<BorrowRecord>lambdaQuery().eq(BorrowRecord::getStatus, BorrowRecordService.STATUS_BORROWED))));
        stats.setReturnedCount(zeroIfNull(borrowRecordMapper.selectCount(
                Wrappers.<BorrowRecord>lambdaQuery().eq(BorrowRecord::getStatus, BorrowRecordService.STATUS_RETURNED))));

        List<CategoryStatVO> categoryStats = bookMapper.selectCategoryStats();
        stats.setCategoryStats(categoryStats == null ? Collections.emptyList() : categoryStats);
        return stats;
    }

    private long zeroIfNull(Long value) {
        return value == null ? 0L : value;
    }
}
