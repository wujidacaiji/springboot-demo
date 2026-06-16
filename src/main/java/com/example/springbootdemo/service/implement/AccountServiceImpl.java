package com.example.springbootdemo.service.implement;
import com.example.springbootdemo.Mapper.User_InfoMapper;
import com.example.springbootdemo.entity.Account;
import com.example.springbootdemo.Mapper.AccountMapper;
import com.example.springbootdemo.entity.User_Info;
import com.example.springbootdemo.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.redis.core.RedisTemplate;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.support.MessageBuilder;


import java.util.List;

@Service
public class AccountServiceImpl implements AccountService
{
    @Autowired//注入Mapper
    private AccountMapper accountMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private User_InfoMapper userMapper;

    @Autowired
    private RocketMQTemplate rocketMQTemplate;
    private static final String BILL_TOPIC = "bill_topic";

    //@Cacheable(value = "accountlist", key = "#user_id")
    @Override
    public List<Account> selectByUserID(Integer user_id)
    {
        User_Info user=(User_Info) userMapper.selectByUserID(user_id);
        if(user==null)
        {
            throw new RuntimeException("该用户不存在！\n");
        }
        return accountMapper.selectByUserIdWithDetail(user_id);
    }
    @Override
    public List<Account> select(Integer user_id)
    {
        return selectByUserID(user_id);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override//增
    @CacheEvict(value = "accountlist", key = "#account.user_id")//缓存清除
    public int AddAccount(Account account)
    {
        if(account.getMoney()<=0)
        {
            throw new RuntimeException("金额不能为0或为负数！\n");
        }

        account.setCreate_time(LocalDateTime.now());
        int result = accountMapper.insert(account);

        //rocketMQ发送消息
        if(result>0)
        {
            String msg = "用户【"+account.getUser_id()+"】新增了一笔账单，金额为"+account.getMoney();
            //rocketMQTemplate.convertAndSend(BILL_TOPIC, msg);
            System.out.println("消息发送成功，内容：" + msg);
        }
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override//删
    @CacheEvict(value = "accountlist", allEntries = true)//缓存清除
    public int DeleteAccount(Integer account_id)
    {
        String lockKey = "lock:account:" + account_id;
        boolean getLock = false;

        try
        {
            getLock=redisTemplate.opsForValue().setIfAbsent(lockKey, "lock", 10, TimeUnit.SECONDS);
            if (!getLock)
            {
                System.out.println("当前账单正在被操作，删除失败");
                return 0;
            }
            Account account= (Account) accountMapper.selectByAccountIdWithDetail(account_id);
            if(account==null)
            {
                throw new RuntimeException("该账单不存在，无法删除！\n");
            }

            int result = accountMapper.deleteByAccountId(account_id);

            //rocketMQ发送消息
            if(result>0)
            {
                String msg = "用户删除了【"+ account_id + "】账单";
                //ocketMQTemplate.convertAndSend(BILL_TOPIC, msg);
                System.out.println("消息发送成功，内容：" + msg);
            }
            return result;
        }
        finally
        {
            if (getLock)
            {
                redisTemplate.delete(lockKey);
            }
        }

    }

    @Transactional(rollbackFor = Exception.class)
    @Override//改
    @CacheEvict(value = "accountlist",key = "#account.user_id")
    public int UpdateAccount(Account account)
    {
        String lockKey = "lock:account:" + account.getAccount_id();//定义锁的key
        boolean getLock = false;

        try
        {
            getLock=redisTemplate.opsForValue().setIfAbsent(lockKey, "lock", 10, TimeUnit.SECONDS);

            //判断是否抢到锁
            if(!getLock)
            {
                System.out.println("该账单正在被操作，请勿重复提交");
                return 0;
            }
            Account account1 = (Account) accountMapper.selectByAccountIdWithDetail(account.getAccount_id());
            if (account1 == null)
            {
                throw new RuntimeException("该账单不存在，无法修改！\n");
            }
            int result = accountMapper.updateByAccountId(account);

            //rocketMQ发送信息
            if(result>0)
            {
                String msg = "用户【" + account.getUser_id() +"】修改了【" + account.getAccount_id() +"】账单";
                //rocketMQTemplate.convertAndSend(BILL_TOPIC, msg);
                System.out.println("消息发送成功，内容：" + msg);
            }
            return result;
        }
        finally
        {
            //释放锁
            if (getLock)
            {
                redisTemplate.delete(lockKey);
            }
        }
    }
}


