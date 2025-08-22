package com.xx.pan.server.modules.file.service;

import com.xx.core.exception.model.ServiceException;
import com.xx.pan.server.modules.file.context.CreateFolderContext;
import com.xx.pan.server.modules.file.entity.RPanUserFile;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @author 30627
 * @description 针对表【r_pan_user_file(用户文件信息表)】的数据库操作Service
 * @createDate 2025-08-12 22:58:02
 */
public interface IUserFileService extends IService<RPanUserFile> {
    Long createFolder(CreateFolderContext createFolderContext) throws ServiceException;
}
