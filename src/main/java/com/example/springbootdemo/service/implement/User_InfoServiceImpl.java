package com.example.springbootdemo.service.implement;

import com.example.springbootdemo.Mapper.User_InfoMapper;
import com.example.springbootdemo.entity.User_Info;
import com.example.springbootdemo.service.User_InfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.support.MessageBuilder;

import java.util.concurrent.TimeUnit;

@Service
public class User_InfoServiceImpl implements User_InfoService
{
    @Autowired
    private User_InfoMapper user_infoMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private RocketMQTemplate rocketMQTemplate;
    private static final String BILL_TOPIC = "bill_topic";

    //从redis缓存中查询用户
    @Cacheable(value="user_info", key="#user_id")
    @Override
    public User_Info select(Integer user_id)
    {
        System.out.println("从数据库查询用户:" + user_id);
        return user_infoMapper.selectByUserID(user_id);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override//增
    @CacheEvict(value = "user_info",key = "#user_info.user_id")
    public int AddUserInfo(User_Info user_info)
    {
        int result = user_infoMapper.insert(user_info);

        //rocket发送消息
        if(result > 0)
        {
            String msg = "新增了一名用户信息，id为【" + user_info.getUser_id() +"】用户名为为" + user_info.getUser_name();
            //rocketMQTemplate.convertAndSend(BILL_TOPIC, msg);
            System.out.println("消息发送成功,内容：" + msg);
        }
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override//删
    @CacheEvict(value = "user_info",key = "#user_id")
    public int DeleteUserInfo(Integer user_id)
    {
        String lockKey = "lock:user_info:" + user_id;
        boolean getLock = false;

        try
        {
            getLock=redisTemplate.opsForValue().setIfAbsent(lockKey, "lock", 10, TimeUnit.SECONDS);
            if (!getLock)
            {
                System.out.println("当前用户正在被操作，删除失败");
                return 0;
            }
            User_Info user_info = (User_Info) user_infoMapper.selectByUserID(user_id);
            if(user_info==null)
            {
                throw new RuntimeException("该用户不存在，无法删除！\n");
            }
            int result = user_infoMapper.delete(user_id);

            //rocketmq发送消息
            if (result > 0)
            {
                String msg = "用户【" + user_id +"】已被删除";
                //rocketMQTemplate.convertAndSend(BILL_TOPIC, msg);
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
    @CacheEvict(value = "user_info",key = "#user_info.user_id")
    public int UpdateUserInfo(User_Info user_info)
    {
        String lockKey = "lock:user_info:" + user_info.getUser_id();
        boolean getLock = false;

        try
        {
            getLock = redisTemplate.opsForValue().setIfAbsent(lockKey, "lock", 10, TimeUnit.SECONDS);
            if (!getLock)
            {
                System.out.println("当前用户正在被操作，修改失败");
                return 0;
            }
            User_Info olderUser = (User_Info) user_infoMapper.selectByUserID(user_info.getUser_id());
            if (olderUser == null)
            {
                throw new RuntimeException("该用户不存在，无法修改！\n");
            }
            int result = user_infoMapper.update(user_info);

            //rocketmq发送消息
            if(result > 0)
            {
                String msg = "用户【" + olderUser.getUser_id()+"】被修改";
               // rocketMQTemplate.convertAndSend(BILL_TOPIC, msg);
                System.out.println("消息发送成功，内容：" + msg);
            }
            return result;
        }
        finally
        {
            if (getLock)
                redisTemplate.delete(lockKey);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override//查
    public User_Info selectByUserID(Integer user_id)
    {
        User_Info user_info2 = select(user_id);
        if (user_info2 == null)
        {
            throw new RuntimeException("该用户不存在！\n");
        }
        return user_info2;
    }
}
