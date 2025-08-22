package com.xx.pan.server.modules.file.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xx.pan.server.modules.file.context.CreateFolderContext;
import com.xx.pan.server.modules.file.entity.RPanFile;
import com.xx.pan.server.modules.file.entity.RPanUserFile;
import com.xx.pan.server.modules.file.enums.FolderFlagEnum;
import com.xx.pan.server.modules.file.service.IFileService;
import com.xx.pan.server.modules.file.mapper.RPanFileMapper;
import org.springframework.stereotype.Service;

/**
 * @author 30627
 * @description 针对表【r_pan_file(物理文件信息表)】的数据库操作Service实现
 * @createDate 2025-08-12 22:58:02
 */
@Service(value = "FileService")
public class FileServiceImpl extends ServiceImpl<RPanFileMapper, RPanFile>
        implements IFileService {



}




