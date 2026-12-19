package com.example.library.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.library.common.BusinessException;
import com.example.library.dto.ReaderRequest;
import com.example.library.entity.Reader;
import com.example.library.mapper.ReaderMapper;
import com.example.library.service.BorrowRecordService;
import com.example.library.service.ReaderService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReaderServiceImpl extends ServiceImpl<ReaderMapper, Reader> implements ReaderService {

    private final BorrowRecordService borrowRecordService;

    public ReaderServiceImpl(BorrowRecordService borrowRecordService) {
        this.borrowRecordService = borrowRecordService;
    }

    @Override
    public List<Reader> listAll() {
        return list(Wrappers.<Reader>lambdaQuery().orderByAsc(Reader::getId));
    }

    @Override
    public Reader createReader(ReaderRequest request) {
        String readerNo = request.getReaderNo().trim();
        if (count(Wrappers.<Reader>lambdaQuery().eq(Reader::getReaderNo, readerNo)) > 0) {
            throw new BusinessException(409, "读者编号已存在");
        }

        Reader reader = new Reader();
        reader.setReaderNo(readerNo);
        reader.setReaderName(request.getReaderName().trim());
        reader.setGender(request.getGender());
        reader.setPhone(request.getPhone().trim());
        reader.setEmail(request.getEmail());
        save(reader);
        return getById(reader.getId());
    }

    @Override
    public Reader updateReader(Long id, ReaderRequest request) {
        if (getById(id) == null) {
            throw new BusinessException(404, "读者不存在");
        }

        String readerNo = request.getReaderNo().trim();
        if (count(Wrappers.<Reader>lambdaQuery()
                .eq(Reader::getReaderNo, readerNo)
                .ne(Reader::getId, id)) > 0) {
            throw new BusinessException(409, "读者编号已存在");
        }

        boolean updated = lambdaUpdate()
                .eq(Reader::getId, id)
                .set(Reader::getReaderNo, readerNo)
                .set(Reader::getReaderName, request.getReaderName().trim())
                .set(Reader::getGender, request.getGender())
                .set(Reader::getPhone, request.getPhone().trim())
                .set(Reader::getEmail, request.getEmail())
                .update();
        if (!updated) {
            throw new BusinessException(404, "读者不存在");
        }
        return getById(id);
    }

    @Override
    public void deleteReader(Long id) {
        if (getById(id) == null) {
            throw new BusinessException(404, "读者不存在");
        }
        if (borrowRecordService.countUnreturnedByReaderId(id) > 0) {
            throw new BusinessException(409, "该读者存在未归还的借阅记录，无法删除");
        }
        if (borrowRecordService.countByReaderId(id) > 0) {
            throw new BusinessException(409, "该读者存在借阅历史记录，无法删除");
        }
        removeById(id);
    }
}
