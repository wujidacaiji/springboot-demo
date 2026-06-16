package com.example.springbootdemo.service.implement;

import com.example.springbootdemo.Mapper.CategoryMapper;
import com.example.springbootdemo.entity.Category;
import com.example.springbootdemo.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.redis.core.RedisTemplate;
import java.util.concurrent.TimeUnit;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.support.MessageBuilder;
import com.example.springbootdemo.config.RedisConfig;


@Service
public class CategoryServiceImpl implements CategoryService
{
    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private RocketMQTemplate rocketMQTemplate;
    private static final String BILL_TOPIC = "bill_topic";

    @Cacheable(value = "category", key = "#category_id")
    @Override
    public Category select(Integer category_id)
    {
        System.out.println("从数据库查询账目种类:" +category_id);
        return categoryMapper.selectByCategoryID(category_id);
    }

    @Override
    public Category selectByCategoryID(Integer category_id)
    {
        //直接调用上面带缓存的方法
        Category category = select(category_id);
        if (category == null)
        {
            throw new RuntimeException("该目录不存在！");
        }
        return category;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override//增
    @CacheEvict(value = "category", allEntries = true)
    public int AddCategory(Category category) {
        int result = categoryMapper.insert(category);

        if (result > 0)
        {
            String msg = "新增了一名账单种类信息，id为【" + category.getCategory_id() + "】种类名为" + category.getCategory_name();
            //rocketMQTemplate.convertAndSend(BILL_TOPIC, msg);
            System.out.println("消息发送成功，内容：" + msg);
        }
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override//删
    @CacheEvict(value = "category",key = "#category_id")
    public int DeleteCategory(Integer category_id)
    {
        String lockKey = "lock:category:" + category_id;
        boolean getLock = false;

        try
        {
            getLock=redisTemplate.opsForValue().setIfAbsent(lockKey, "lock", 10, TimeUnit.SECONDS);
            if (!getLock)
            {
                System.out.println("当前分类正在被操作，删除失败");
                return 0;
            }
            Category category=(Category) categoryMapper.selectByCategoryID(category_id);
            if(category==null)
            {
                throw new RuntimeException("该目录不存在，无法删除！\n");
            }
            int result = categoryMapper.delete(category_id);

            if(result > 0)
            {
                String msg = "删除了一名账单种类信息，id为【" + category.getCategory_id() + "】种类名为" + category.getCategory_name();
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
    @CacheEvict(value = "category",key = "#category.category_id")
    public int UpdateCategory(Category category)
    {
        String lockKey = "lock:category:" + category.getCategory_id();
        boolean getLock = false;

        try
        {
            getLock=redisTemplate.opsForValue().setIfAbsent(lockKey, "lock", 10, TimeUnit.SECONDS);

            //判断是否抢到锁
            if(!getLock)
            {
                System.out.println("该分类正在被操作，请勿重复提交");
                return 0;
            }
            Category oldCategory=(Category) categoryMapper.selectByCategoryID(category.getCategory_id());
            if(oldCategory==null)
            {
                throw new RuntimeException("该目录不存在，无法修改！\n");
            }
            int result = categoryMapper.update(category);

            if(result > 0)
            {
                String msg = "id为【" + oldCategory.getCategory_id() + "】被修改，修改后种类名称为" + category.getCategory_name();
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
