package com.xx.pan.server.modules.file.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xx.core.constant.RConstants;
import com.xx.core.exception.model.ServiceException;
import com.xx.core.utils.security.IdUtil;
import com.xx.pan.server.modules.file.constants.FileConstants;
import com.xx.pan.server.modules.file.context.CreateFolderContext;
import com.xx.pan.server.modules.file.entity.RPanUserFile;
import com.xx.pan.server.modules.file.enums.DelFlagEnum;
import com.xx.pan.server.modules.file.enums.FolderFlagEnum;
import com.xx.pan.server.modules.file.mapper.RPanUserFileMapper;
import com.xx.pan.server.modules.file.service.IUserFileService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @author 30627
 * @description 针对表【r_pan_user_file(用户文件信息表)】的数据库操作Service实现
 * @createDate 2025-08-12 22:58:02
 */
@Service
public class UserFileServiceImpl extends ServiceImpl<RPanUserFileMapper, RPanUserFile>
        implements IUserFileService {
    /**
     * 创建文件夹信息
     *
     * @param createFolderContext
     * @return
     */
    @Override
    public Long createFolder(CreateFolderContext createFolderContext) throws ServiceException {
        return saveUserFile(createFolderContext.getParentId(), createFolderContext.getFolderName(),
                FolderFlagEnum.YES, null, null, createFolderContext.getUserId(), null);
    }

    private Long saveUserFile(Long parentId, String filename,
                              FolderFlagEnum folderFlagEnum, Integer fileType, Long realFileId,
                              Long userId, String fileSizeDesc) throws ServiceException {
        RPanUserFile entity = assembleRPanUserFile(parentId, userId, filename, folderFlagEnum, fileType, realFileId, fileSizeDesc);
        if (!save(entity)) {
            throw new ServiceException("保存文件信息失败");
        }
        return entity.getFileId();
    }

    /**
     * 构建并填充实体
     * 处理文件一直问题
     * a->b，b(2)
     * @param parentId
     * @param userId
     * @param filename
     * @param folderFlagEnum
     * @param fileType
     * @param realFileId
     * @param fileSizeDesc
     * @return
     */
    private RPanUserFile assembleRPanUserFile(Long parentId, Long userId, String filename, FolderFlagEnum folderFlagEnum, Integer fileType, Long realFileId, String fileSizeDesc) {
        RPanUserFile entity = new RPanUserFile();
        entity.setFileId(IdUtil.get());
        entity.setUserId(userId);
        entity.setParentId(parentId);
        entity.setRealFileId(realFileId);
        entity.setFilename(filename);
        entity.setFolderFlag(folderFlagEnum.getCode());
        entity.setFileType(fileType);
        entity.setDelFlag(DelFlagEnum.NO.getCode());
        entity.setFileSizeDesc(fileSizeDesc);
        entity.setCreateUser(userId);
        entity.setCreateTime(new Date());
        entity.setUpdateTime(new Date());
        entity.setUpdateUser(userId);
        handleDuplicationFilename(entity);
        return entity;
    }

    /**
     * @param entity
     */
    private void handleDuplicationFilename(RPanUserFile entity) {
        String filename = entity.getFilename(),
                newFilenameWithoutSuffix,
                newFilenameSuffix;
        int newFilenamePointPosition = filename.lastIndexOf(RConstants.POINT_STR);
        if (newFilenamePointPosition == RConstants.MINUS_ONE_INT) {
            newFilenameWithoutSuffix = filename;
            newFilenameSuffix = StringUtils.EMPTY;
        } else {
            newFilenameWithoutSuffix = filename.substring(RConstants.ZERO_INT, newFilenamePointPosition);
            newFilenameSuffix = filename.replace(newFilenameWithoutSuffix, StringUtils.EMPTY);
        }
        int count = getDuplicateFilename(entity, newFilenameSuffix);
        if (count == 0) {
            return;
        }
        String newFilename = assembleNewFilename(newFilenameWithoutSuffix, count, newFilenameSuffix);
        entity.setFilename(newFilename);
    }

    /**
     * 拼装新文件名称
     *
     * @param newFilenameWithoutSuffix
     * @param count
     * @param newFilenameSuffix
     * @return
     */
    private String assembleNewFilename(String newFilenameWithoutSuffix, int count, String newFilenameSuffix) {
        String newFilename = new StringBuffer(newFilenameWithoutSuffix)
                .append(FileConstants.CN_LEFT_PARENTHESES_STR).append(count).append(FileConstants.CH_RIGHT_PARENTHESES_STR)
                .append(newFilenameSuffix).toString();
        return newFilename;
    }

    /**
     * 查找通用文件夹下的同名文佳佳数量
     *
     * @param entity
     * @param newFilenameWithoutSuffix
     * @return
     */

    private int getDuplicateFilename(RPanUserFile entity, String newFilenameWithoutSuffix) {
        QueryWrapper<RPanUserFile> qw = new QueryWrapper<>();
        qw.eq("parent_id", entity.getParentId());
        qw.eq("folder_flag", entity.getFolderFlag());
        qw.eq("user_id", entity.getUserId());
        qw.eq("del_flag", DelFlagEnum.NO.getCode());
        qw.likeLeft("filename", newFilenameWithoutSuffix);
        return (int) count(qw);
    }
}




