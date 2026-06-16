package com.example.springbootdemo.service;
import com.example.springbootdemo.entity.Category;
import com.example.springbootdemo.entity.User_Info;
import org.springframework.cache.annotation.Cacheable;

public interface CategoryService
{
    Category select(Integer user_id);
    int AddCategory(Category category);
    int DeleteCategory(Integer category_id);
    int UpdateCategory(Category category);
    Category selectByCategoryID(Integer category_id);
}
