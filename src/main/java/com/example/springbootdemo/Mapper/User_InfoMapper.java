package com.example.springbootdemo.Mapper;
import com.example.springbootdemo.entity.User_Info;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface User_InfoMapper
{
    int insert(User_Info user);//增
    int delete(Integer user_id);//删
    int update(User_Info user);//改
    User_Info selectByUserID(Integer user_id);//根据user_id查找用户个人信息
}
