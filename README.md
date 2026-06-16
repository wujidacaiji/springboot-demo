基于 SpringBoot 开发的简易记账管理后台，主要实现三个功能：
1、用户管理：新增、查询、修改、删除用户
2、分类管理：收支分类增删改查
3、账单管理：绑定用户与分类，记录消费账单，实现增、删、改、按照用户ID查找账单

主要技术栈有：SpringBoot，MyBatis，SQLServer，Redis，RocketMQ

项目内提供 `test.http` 文件，可在IDEA中测试接口：
1. 用户模块：新增、根据ID查询、修改、删除用户
2. 分类模块：新增、查询、修改、删除收支分类
3. 账单模块：新增账单、按用户ID查询账单列表、修改账单、删除账单

现存在的问题：
1、数据库主键自增，删除数据后 ID 不会自动回收
2、rocketMQTemplate.convertAndSend(BILL_TOPIC, msg)，即使本地正常启动 mqnamesrv、mqbroker，直接放开该行代码仍会出现服务 500 报错，临时调试方案：注释该发送代码，可正常实现业务功能           
