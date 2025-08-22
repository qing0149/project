package com.xx.pan.server.modules.user.mapper;

import com.xx.pan.server.modules.user.entity.RPanUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @author 30627
* @description 针对表【r_pan_user(用户信息表)】的数据库操作Mapper
* @createDate 2025-08-12 22:55:31
* @Entity com.xx.pan.server.modules.user.entity.RPanUser
*/
public interface RPanUserMapper extends BaseMapper<RPanUser> {
   String testSlowSQl (Integer id);

}




