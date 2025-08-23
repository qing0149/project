package com.xx.pan.server.modules.user.converter;

import com.xx.pan.server.modules.user.context.UserLoginContext;
import com.xx.pan.server.modules.user.context.UserRegisterContext;
import com.xx.pan.server.modules.user.entity.RPanUser;
import com.xx.pan.server.modules.user.po.UserLoginPo;
import com.xx.pan.server.modules.user.po.UserRegisterPo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * @Description 用户模块时机转化工具
 * @Date 2025/8/14 12:21
 */
@Mapper(componentModel = "spring")
public interface UserConverter {
    /**
     * UserRegister之间换成Contest
     *
     * @param userRegisterPo
     * @return
     */
//    @Mapping(target = "username",source = "username")
    UserRegisterContext UserRegisterPo2Context(UserRegisterPo userRegisterPo);

    @Mapping(target = "password", ignore = true)
    RPanUser userRegisterContext2RPanUser(UserRegisterContext context);

    UserLoginContext userLoginPo2UserLoginContext(UserLoginPo userLoginPo);
}









