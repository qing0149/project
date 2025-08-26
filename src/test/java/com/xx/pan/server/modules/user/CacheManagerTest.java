package com.xx.pan.server.modules.user;

/**
 * @Description
 * @Date 2025/8/23 21:15
 */

import com.xx.cache.core.CacheConstants;
import com.xx.core.exception.model.ServiceException;
import com.xx.pan.server.RPanServerLauncher;
import com.xx.pan.server.modules.user.entity.RPanTest;
import com.xx.pan.server.modules.user.service.RPanTestService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.transaction.support.DefaultTransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Date;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = RPanServerLauncher.class)
@Slf4j
public class CacheManagerTest {

    @Autowired
    CacheManager cacheManager;

    @Autowired
    private TransactionTemplate transactionTemplate;
    @Autowired
    private PlatformTransactionManager transactionManager;
    @Autowired
    private RPanTestService rPanTestService;

    // 推荐的做法：分开测试
    @Test
    @Transactional
    public void testCacheInTransaction1() {
        // 测试事务内的缓存行为（可能读取为空）
        Cache cache = cacheManager.getCache(CacheConstants.CACHE_NAME);
        cache.put("key", "value");
        System.out.println("声明式事务:" + cache.get("key", String.class));
    }

    @Test
    public void testCacheInTransaction2() {
        // 测试事务内的缓存行为（可能读取为空）
        Cache cache = cacheManager.getCache(CacheConstants.CACHE_NAME);
        cache.put("key", "value");
        System.out.println("声明式事务:" + cache.get("key", String.class));
    }

    @Test
    public void testWithTransactionTemplate() throws InterruptedException {
        String result = transactionTemplate.execute(status -> {
            try {
                Cache cache = cacheManager.getCache(CacheConstants.CACHE_NAME);
                // 在事务内操作缓存
                assert cache != null;
                cache.put("template_key", "template_value");
                // 事务内立即读取（可能为null）
                String immediateValue = cache.get("template_key", String.class);
                log.info("Immediate value in transaction: {}", immediateValue);
//                throw new ServiceException("故意处理失败");
                return "success";
            } catch (Exception e) {
                status.setRollbackOnly(); // 标记回滚
                throw e;
            }
        });
        Thread.sleep(1000);
        // 事务提交后读取
        Cache cache = cacheManager.getCache(CacheConstants.CACHE_NAME);
        String finalValue = cache.get("template_key", String.class);
        log.info("Final value after transaction: {}", finalValue);
    }

    @Autowired
    RedisTemplate redisTemplate;

    @Test
    public void testRedisTemplate() {
        redisTemplate.opsForValue().set("redisTemplateKey", "redisTemplateValue");
        Object o = redisTemplate.opsForValue().get("redisTemplateKey");
        System.out.println(o);
    }

    @Test
    public void transactionTemplateTestRedisTemplate() {
        String execute = transactionTemplate.execute(status -> {
//            redisTemplate.opsForValue().set("key1","value1");
//            Object o = redisTemplate.opsForValue().get("key1");
//            System.out.println(o);
//            Cache cache = cacheManager.getCache(CacheConstants.CACHE_NAME);
//            cache.put("key2","value2");
//            Object o1 = cache.get("key2").get();
//            System.out.println(o1);
            Object savepoint = status.createSavepoint();
            Cache cache = cacheManager.getCache(CacheConstants.CACHE_NAME);
            cache.put("key2", "value2");
            System.out.println("声明式事务:" + cache.get("key2", String.class));
//            status.isRollbackOnly();
            status.rollbackToSavepoint(savepoint);
            return "success";
        });
    }

    @Test
    public void testCacheTransaction1() {
        String execute = transactionTemplate.execute(status -> {
            try {
                Cache cache = cacheManager.getCache(CacheConstants.CACHE_NAME);
                String key = "key2" + new Date();
                // 先记录原始值（用于回滚时恢复）
                String originalValue = cache.get(key, String.class);
                // 执行缓存操作
                cache.put(key, "value2");
                String inTransactionValue = cache.get(key, String.class);
                System.out.println("事务内值: " + inTransactionValue);
                // 这里可以添加数据库操作确保事务性
                // userRepository.save(new User(...));
                // 模拟需要回滚的条件
                if (shouldRollback()) {
                    status.setRollbackOnly(); // 标记回滚
                    // 手动回滚缓存
                    if (originalValue != null) {
                        cache.put(key, originalValue);
                    } else {
                        cache.evict(key);
                    }
                    return "rolled_back";
                }
                return "success";
            } catch (Exception e) {
                status.setRollbackOnly();
                throw e;
            }
        });
        System.out.println("事务结果: " + execute);
    }

    @Test
    public void testCacheTransaction2() {
        String execute = transactionTemplate.execute(status -> {
            try {
                Cache cache = cacheManager.getCache(CacheConstants.CACHE_NAME);
                String key1 = "key1" + new Date();
                // 执行缓存操作
                cache.put(key1, "value2");
                String inTransactionValue = cache.get(key1, String.class);
                System.out.println("事务1：: " + inTransactionValue);
                // 这里可以添加数据库操作确保事务性
                // userRepository.save(new User(...));
                // 模拟需要回滚的条件
                status.setRollbackOnly();
                String key2 = "key2" + new Date();
                cache.put(key2, "value22");
                String value2 = cache.get(key2, String.class);
                System.out.println("事务2: " + inTransactionValue);
                return "success";
            } catch (Exception e) {
                status.setRollbackOnly();
                throw e;
            }
        });
        System.out.println("事务结果: " + execute);
    }

    private boolean shouldRollback() {
        // 你的回滚逻辑
        return true;
    }

    @Test
    public void testRollbackBehavior() {
        String result = transactionTemplate.execute(status -> {
            Cache cache = cacheManager.getCache(CacheConstants.CACHE_NAME);

            // 第一阶段操作（在setRollbackOnly之前）
            String key1 = "before_rollback";
            cache.put(key1, "value_before");
            System.out.println("Before rollback - Key1: " + cache.get(key1, String.class));

            // 标记回滚
            status.setRollbackOnly();
            System.out.println("Rollback marked");

            // 第二阶段操作（在setRollbackOnly之后）
            String key2 = "after_rollback";
            cache.put(key2, "value_after");
            System.out.println("After rollback - Key2: " + cache.get(key2, String.class));

            return "completed";
        });

        // 事务结束后检查
        Cache cache = cacheManager.getCache(CacheConstants.CACHE_NAME);
        String value1 = cache.get("before_rollback", String.class);
        String value2 = cache.get("after_rollback", String.class);

        System.out.println("After transaction - Key1: " + value1);  // 应该为 null（被回滚）
        System.out.println("After transaction - Key2: " + value2);  // 应该为 "value_after"（未被回滚）
        System.out.println("Result: " + result);
    }

    @Test
    public void testRedisOperations1() {
        // 1. 先测试基本的 Redis 操作是否正常
        redisTemplate.opsForValue().set("test_key", "test_value");
        Object value = redisTemplate.opsForValue().get("test_key");
        log.info("基本Redis操作: {}", value);
        // 2. 测试缓存操作
        Cache cache = cacheManager.getCache(CacheConstants.CACHE_NAME);
        cache.put("test_cache_key", "test_cache_value");
        String cacheValue = cache.get("test_cache_key", String.class);
        log.info("基本缓存操作: {}", cacheValue);
        // 3. 清理测试数据
        redisTemplate.delete("test_key");
        cache.evict("test_cache_key");
    }

    @Test
    @Transactional
    public void testRedisOperations2() {
        // 1. 先测试基本的 Redis 操作是否正常
        redisTemplate.opsForValue().set("test_key", "test_value");
        Object value = redisTemplate.opsForValue().get("test_key");
        log.info("基本Redis操作: {}", value);
        // 2. 测试缓存操作
        Cache cache = cacheManager.getCache(CacheConstants.CACHE_NAME);
        cache.put("test_cache_key", "test_cache_value");
        String cacheValue = cache.get("test_cache_key", String.class);
        log.info("基本缓存操作: {}", cacheValue);
        // 3. 清理测试数据
        redisTemplate.delete("test_key");
        cache.evict("test_cache_key");
    }

    @Test
    public void testRedisOperations3() {
        transactionTemplate.execute(status -> {
            redisTemplate.opsForValue().set("test_key", "test_value");
            Object value = redisTemplate.opsForValue().get("test_key");
            status.flush();
            log.info("基本Redis操作: {}", value);
//            status.setRollbackOnly();
//            status.isRollbackOnly();
            redisTemplate.opsForValue().set("test_key2", "test_value");
            value = redisTemplate.opsForValue().get("test_key2");
            status.flush();
            log.info("基本Redis操作: {}", value);
            return "success";
        });
    }

    @Test
    public void testRedisOperations4() {
        transactionTemplate.execute(status -> {
            Cache cache = cacheManager.getCache(CacheConstants.CACHE_NAME);
            cache.put("test_cache_key", "test_cache_value");
            String cacheValue = cache.get("test_cache_key", String.class);
            log.info("基本缓存操作: {}", cacheValue);
            status.setRollbackOnly();
            cache.put("test_cache_key2", "test_cache_value");
            cacheValue = cache.get("test_cache_key2", String.class);
            log.info("基本缓存操作: {}", cacheValue);
            return "success";
        });
    }

    @Test
//    @Transactional
    public void test3() {
        RPanTest rPanTest1 = new RPanTest();
        rPanTest1.setName("张三");
        rPanTest1.setMoney(1000L);
        rPanTest1.setAmount_spent(0L);
        rPanTestService.createTestUser(rPanTest1);
        RPanTest rPanTest2 = new RPanTest();
        rPanTest2.setName("李四");
        rPanTest1.setMoney(1000L);
        rPanTest1.setAmount_spent(0L);
        rPanTestService.createTestUser(rPanTest2);
    }

    @Test
    @Transactional
    public void test4() {
        RPanTest zhangsan = new RPanTest();
        zhangsan.setId(3L);
        rPanTestService.addMoney(zhangsan, 100);
        RPanTest lisi = new RPanTest();
        lisi.setId(4L);
        rPanTestService.reduceMoney(lisi, 100);
    }

    @Test
    public void test5() {
        String execute = transactionTemplate.execute(status -> {
            RPanTest zhangsan = new RPanTest();
            zhangsan.setId(3L);
            rPanTestService.addMoney(zhangsan, 100);
            Object savepoint = status.createSavepoint();
            RPanTest lisi = new RPanTest();
            lisi.setId(4L);
            rPanTestService.reduceMoney(lisi, 100);
            status.releaseSavepoint(savepoint);
            return "success";
        });
    }

    @Test
    public void test6() {
        String execute = transactionTemplate.execute(status -> {
            RPanTest zhangsan = new RPanTest();
            zhangsan.setId(3L);
            rPanTestService.addMoney(zhangsan, 100);
//            Object savepoint = status.createSavepoint();
            RPanTest lisi = new RPanTest();
            lisi.setId(4L);
            rPanTestService.reduceMoney(lisi, 100);
//            status.isRollbackOnly();
            status.setRollbackOnly();
            return "success";
        });
    }
    private static final Logger SQL_LOGGER = LoggerFactory.getLogger("SQL_LOGGER");
    @Test
    public void test7() {
//        SQL_LOGGER.info("==SQL_LOGGER:test7:测试调用==");
        String execute = transactionTemplate.execute(status -> {
            try {
                // 第一个操作
                RPanTest zhangsan = new RPanTest();
                zhangsan.setId(3L);
                rPanTestService.addMoney(zhangsan, 100);
                redisTemplate.opsForValue().set("test_key", "test_value");
                Object cacheValue = redisTemplate.opsForValue().get("test_key");
//                SQL_LOGGER.info("==SQL_LOGGER:test7:第一个操作==");
//                log.info("基本缓存操作: {}", cacheValue);
                // 创建保存点
                Object savepoint = status.createSavepoint(); //设置回滚节点
                try {
                    // 第二个操作
                    RPanTest lisi = new RPanTest();
                    lisi.setId(4L);
                    rPanTestService.reduceMoney(lisi, 100);
                    SQL_LOGGER.info("==SQL_LOGGER:test7:第二个操作==");
                } catch (Exception e) {
                    // 第二个操作失败，回滚到保存点
                    status.rollbackToSavepoint(savepoint); //回滚到指定节点
                    throw e; // 重新抛出异常以确保事务标记为回滚
                } finally {
                    // 释放保存点
//                    SQL_LOGGER.info("==SQL_LOGGER:test7:finally操作==");
                    status.releaseSavepoint(savepoint); //释放节点
                }
                return "success";
            } catch (Exception e) {
//                status.setRollbackOnly(); //全部回滚
                return "failed: " + e.getMessage();
            }
        });
//        SQL_LOGGER.info("==SQL_LOGGER调用:test7:结束了==");
    }

}
