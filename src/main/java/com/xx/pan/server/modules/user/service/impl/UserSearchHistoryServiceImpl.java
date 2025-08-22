package com.xx.pan.server.modules.user.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xx.pan.server.modules.user.entity.RPanUserSearchHistory;
import com.xx.pan.server.modules.user.service.IUserSearchHistoryService;
import com.xx.pan.server.modules.user.mapper.RPanUserSearchHistoryMapper;
import org.springframework.stereotype.Service;

/**
* @description 针对表【r_pan_user_search_history(用户搜索历史表)】的数据库操作Service实现
*/
@Service(value = "UserSearchHistoryService")
public class UserSearchHistoryServiceImpl extends ServiceImpl<RPanUserSearchHistoryMapper, RPanUserSearchHistory> implements IUserSearchHistoryService {

}




