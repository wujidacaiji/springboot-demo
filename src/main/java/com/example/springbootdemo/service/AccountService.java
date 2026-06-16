package com.example.springbootdemo.service;
import com.example.springbootdemo.entity.Account;
import org.springframework.cache.annotation.Cacheable;

import java.util.List;

public interface AccountService
{
    @Cacheable(value = "account", key = "#account_id")
    List<Account> select(Integer category_id);

    int AddAccount(Account account);
    int DeleteAccount(Integer account_id);
    int UpdateAccount(Account account);
    List<Account> selectByUserID(Integer user_id);
}
