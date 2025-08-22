package com.xx.pan.server.modules.file.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Description
 * @Date 2025/8/16 22:17
 */
@AllArgsConstructor
@Getter
public enum DelFlagEnum {
    NO(0),
    YES(1);
    private Integer code;
}
