package com.example.springbootdemo.Mapper;
import com.example.springbootdemo.entity.Account;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface AccountMapper
{
    int insert(Account account);//增

    int deleteByAccountId(Integer account_id);//删

    int updateByAccountId(Account account);//改

    List<Account> selectByUserIdWithDetail(Integer user_id);//根据用户id查找账单

    Account selectByAccountIdWithDetail(Integer account_id);
}
