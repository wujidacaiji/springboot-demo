package com.example.springbootdemo.config;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import java.util.Arrays;

@Aspect
@Component
public class Aoplog
{
    //切割controller接口
    @Pointcut("execution(* com.example.springbootdemo.controller..*.*(..))")
    public  void aoplog(){}

    //接口执行前打印
    @Before("aoplog()")
    public void before(JoinPoint jp)
    {
        System.out.println(("\n"));
        System.out.println("接口名称：" + jp.getSignature().getName());
        System.out.println("传入参数：" + Arrays.toString(jp.getArgs()));
    }
    //接口执行后打印
    public void after(Object oj)
    {
        System.out.println("返回结果："+oj);
        System.out.println(("\n"));
    }
}
