package com.xx.pan.server.modules.user.service;

import com.xx.core.exception.model.ServiceException;
import com.xx.pan.server.modules.user.context.UserLoginContext;
import com.xx.pan.server.modules.user.context.UserRegisterContext;
import com.xx.pan.server.modules.user.entity.RPanUser;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author 30627
* @description 针对表【r_pan_user(用户信息表)】的数据库操作Service
* @createDate 2025-08-12 22:55:31
*/
public interface IUserService extends IService<RPanUser> {
    /**
     * 用户注册业务
     * @param userRegisterContext
     * @return
     */

    Long register(UserRegisterContext userRegisterContext) throws ServiceException;

    /**
     * 用户登录页实现方法
     * @param userLoginContext
     * @return
     */
    String login(UserLoginContext userLoginContext);

    /**
     * 推出登录
     * @return
     */
    void exit(Long userId);
}
