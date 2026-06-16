package com.example.springbootdemo.controller;

import com.example.springbootdemo.entity.User_Info;
import com.example.springbootdemo.service.User_InfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/User_Info")
public class User_InfoController
{
    @Autowired
    private User_InfoService user_infoService;

    @PostMapping("/add")
    public String addUser_Info(@RequestBody User_Info user_info)
    {
        try
        {
            user_infoService.AddUserInfo(user_info);
            return "添加成功！";
        } catch (Exception e) {
            return "添加失败！"+e.getMessage();
        }
    }
    @DeleteMapping("/delete/{user_id}")
    public String deleteUser_Info(@PathVariable Integer user_id)
    {
        try
        {
            user_infoService.DeleteUserInfo(user_id);
            return "删除成功！";
        } catch (Exception e) {
            return "删除失败！"+e.getMessage();
        }
    }
    @PutMapping("/update")
    public String updateUser_info(@RequestBody User_Info user_info)
    {
        try
        {
            user_infoService.UpdateUserInfo(user_info);
            return "修改成功！";
        } catch (Exception e) {
            return "修改失败！"+e.getMessage();
        }
    }
    @GetMapping("/get/{user_id}")
    public User_Info getUser_Info(@PathVariable Integer user_id)
    {
        return user_infoService.selectByUserID(user_id);
    }
}
