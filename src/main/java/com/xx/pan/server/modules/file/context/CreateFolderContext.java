package com.xx.pan.server.modules.file.context;

import lombok.Data;

import java.io.Serializable;

/**
 * @Description
 * @Date 2025/8/15 16:29
 */
@Data
public class CreateFolderContext implements Serializable {
    public static final long serialVersionUID = 1L;
    /**
     * 父文件夹
     */
    private Long parentId;
    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 文件夹名称
     */
    private String folderName;

}
