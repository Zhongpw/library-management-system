package com.example.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.library.entity.Book;
import com.example.library.vo.CategoryStatVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface BookMapper extends BaseMapper<Book> {

    @Select("SELECT COALESCE(SUM(total_stock), 0) FROM book")
    Long sumTotalStock();

    @Select("SELECT COALESCE(SUM(available_stock), 0) FROM book")
    Long sumAvailableStock();

    @Select("SELECT COALESCE(NULLIF(TRIM(category), ''), '未分类') AS category, COUNT(*) AS `count` "
            + "FROM book "
            + "GROUP BY COALESCE(NULLIF(TRIM(category), ''), '未分类') "
            + "ORDER BY `count` DESC, category ASC")
    List<CategoryStatVO> selectCategoryStats();
}
