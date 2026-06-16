package com.example.springbootdemo.entity;

public class User_Info
{
    private Integer user_id;
    private String user_name;
    private String user_key;

    public Integer getUser_id() //返回用户ID
    {
        return user_id;
    }

    public String getUser_name() //返回用户姓名
    {
        return user_name;
    }

    public String getUser_key() //返回用户密码
    {
        return user_key;
    }

    public void setUser_id(Integer user_id) //设置用户id
    {
        this.user_id = user_id;
    }

    public void setUser_name(String user_name)
    {
        this.user_name = user_name;
    }

    public void setUser_key(String user_key)
    {
        this.user_key = user_key;
    }
}
