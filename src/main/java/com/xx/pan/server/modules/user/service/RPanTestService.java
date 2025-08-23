package com.xx.pan.server.modules.user.service;

import com.xx.pan.server.modules.user.entity.RPanTest;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author 30627
* @description 针对表【r_pan_test】的数据库操作Service
* @createDate 2025-08-24 02:23:24
*/
public interface RPanTestService extends IService<RPanTest> {
    void createTestUser(RPanTest rPanTest);
    void reduceMoney(RPanTest rPanTest,int count);
    void addMoney(RPanTest rPanTest,int count);

}
