package com.example.springbootdemo.service;
import com.example.springbootdemo.entity.User_Info;
import org.springframework.cache.annotation.Cacheable;

import java.util.List;

public interface User_InfoService
{
    User_Info select(Integer user_id);
    int AddUserInfo(User_Info user_info);
    int DeleteUserInfo(Integer user_id);
    int UpdateUserInfo(User_Info user_info);
    User_Info selectByUserID(Integer user_id);
}

