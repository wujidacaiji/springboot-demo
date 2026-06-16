package com.example.springbootdemo.controller;

import com.example.springbootdemo.entity.Category;
import com.example.springbootdemo.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/Category")
public class CategoryController
{
    @Autowired
    private CategoryService categoryService;

    @PostMapping("/add")//增
    public String addCategory(@RequestBody Category category)
    {
        try
        {
            categoryService.AddCategory(category);
            return "添加成功！";
        } catch (Exception e) {
            return "添加失败！"+e.getMessage();
        }
    }

    @DeleteMapping("/delete/{category_id}")//删
    public String deleteCategory(@PathVariable Integer category_id)
    {
        try
        {
            categoryService.DeleteCategory(category_id);
            return "删除成功！";
        } catch (Exception e) {
            return "删除失败！"+e.getMessage();
        }
    }

    @PutMapping("/update")
    public String updateCategory(@RequestBody Category category)
    {
        try
        {
            categoryService.UpdateCategory(category);
            return "修改成功！";
        } catch (Exception e) {
            return "修改失败！"+e.getMessage();
        }
    }
    @GetMapping("/get/{category_id}")//查出来是单个信息用get不用list
    public Category selectCategory(@PathVariable Integer category_id)
    {
           return categoryService.selectByCategoryID(category_id);
    }
}
