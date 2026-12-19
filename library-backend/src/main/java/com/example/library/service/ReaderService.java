package com.example.library.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.library.dto.ReaderRequest;
import com.example.library.entity.Reader;

import java.util.List;

public interface ReaderService extends IService<Reader> {

    List<Reader> listAll();

    Reader createReader(ReaderRequest request);

    Reader updateReader(Long id, ReaderRequest request);

    void deleteReader(Long id);
}
