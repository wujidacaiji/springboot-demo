package com.example.springbootdemo.entity;

import java.time.LocalDateTime;
import java.util.Date;

public class Account
{
    private Integer account_id;
    private Integer user_id;
    private Integer category_id;
    private double money;
    private Integer account_type;//0是入账，1是支出
    private String mark;//备注
    private LocalDateTime create_time;

    private User_Info user_info;//2个关联表
    private Category category;

    public Integer getAccount_id()
    {
        return account_id;
    }
    public void setAccount_id(Integer account_id)
    {
        this.account_id = account_id;
    }

    public Integer getUser_id()
    {
        return user_id;
    }
    public void setUser_id(Integer user_id)
    {
        this.user_id = user_id;
    }

    public Integer getCategory_id()
    {
        return category_id;
    }
    public void setCategory_id(Integer category_id)
    {
        this.category_id = category_id;
    }

    public Integer getAccount_type()
    {
        return account_type;
    }
    public void setAccount_type(Integer account_type)
    {
        this.account_type = account_type;
    }

    public String getMark()
    {
        return mark;
    }
    public void setMark(String mark)
    {
        this.mark = mark;
    }

    public double getMoney()
    {
        return money;
    }
    public void setMoney(double money)
    {
        this.money = money;
    }

    public LocalDateTime getCreate_time() {return create_time;}
    public void setCreate_time(LocalDateTime create_time)
    {
        this.create_time = create_time;
    }

    public User_Info getUserInfo() { return user_info; }
    public void setUserInfo(User_Info user_info) { this.user_info = user_info; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
}
