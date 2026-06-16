package com.example.springbootdemo.Mapper;
import com.example.springbootdemo.entity.Category;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CategoryMapper
{
    int insert(Category category);//增
    int delete(Integer category_id);//删
    int update(Category category);//改
    Category selectByCategoryID(Integer category_id);//根据category_id查找账单类别信息
}
