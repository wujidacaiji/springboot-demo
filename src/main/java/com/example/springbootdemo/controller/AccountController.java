package com.example.springbootdemo.controller;


import com.example.springbootdemo.entity.Account;
import com.example.springbootdemo.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/Account")
public class AccountController
{
    @Autowired
    private AccountService accountService;

    @PostMapping("/add")//新增
    public String addAccount(@RequestBody Account account)
    {
        try
        {
            accountService.AddAccount(account);
            return "添加成功！";
        } catch (Exception e) {
            return "添加失败！"+e.getMessage();
        }
    }
    @DeleteMapping("/delete/{account_id}")//删
    public String deleteAccount(@PathVariable Integer account_id)
    {
        try
        {
            accountService.DeleteAccount(account_id);
            return "删除成功！";
        } catch (Exception e) {
            return "删除失败！"+e.getMessage();
        }
    }
    @PutMapping("/update")//改
    public String updateAccount(@RequestBody Account account)
    {
        try
        {
            accountService.UpdateAccount(account);
            return "修改成功！";
        } catch (Exception e) {
            return "修改失败！"+e.getMessage();
        }
    }
    @GetMapping("/list/{user_id}")//查
    public List<Account> selectAccount(@PathVariable Integer user_id)//查找，返回数据
    {
        return accountService.selectByUserID(user_id);
    }
}
