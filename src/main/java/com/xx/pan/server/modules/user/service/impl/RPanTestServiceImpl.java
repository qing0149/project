package com.xx.pan.server.modules.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xx.core.exception.model.ServiceException;
import com.xx.pan.server.modules.user.entity.RPanTest;
import com.xx.pan.server.modules.user.service.RPanTestService;
import com.xx.pan.server.modules.user.mapper.RPanTestMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author 30627
 * @description 针对表【r_pan_test】的数据库操作Service实现
 * @createDate 2025-08-24 02:23:24
 */
@Service
public class RPanTestServiceImpl extends ServiceImpl<RPanTestMapper, RPanTest>
        implements RPanTestService {

    @Override
    public void createTestUser(RPanTest rPanTest) {
        this.save(rPanTest);
    }

    @Override
    public void reduceMoney(RPanTest rPanTest, int count) {
        List<RPanTest> rPanTests = baseMapper.selectList(null);
        LambdaUpdateWrapper<RPanTest> qw = new LambdaUpdateWrapper<>();
        qw.eq(RPanTest::getId, rPanTest.getId());
        qw.setSql("money = money - " + count);
        boolean updateResult = this.update(qw);;
    }

    @Override
    public void addMoney(RPanTest rPanTest, int count) {
        LambdaUpdateWrapper<RPanTest> qw = new LambdaUpdateWrapper<>();
        qw.eq(RPanTest::getId, rPanTest.getId());
        qw.setSql("amount_spent = amount_spent - " + count);
        boolean updateResult = this.update(qw);
//        throw new ServiceException("我要报错");
    }
}




