package com.xx.pan.server.modules.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import lombok.Data;

/**
 * 
 * @TableName r_pan_test
 */
@TableName(value ="r_pan_test")
@Data
public class RPanTest implements Serializable {
    /**
     * 
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 钱
     */
    @TableField(value = "money")
    private Long money;

    /**
     * 消费金额
     */
    @TableField(value = "amount_spent")
    private Long amount_spent;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}