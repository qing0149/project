package com.xx.pan.server.modules.user.controller;

import com.xx.core.enums.ExcelDataEnum;
import com.xx.core.utils.excel.annotation.ExcelExport;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {
    @ExcelExport("name")
    private String name;

    @ExcelExport("age")
    private Integer age;

    @ExcelExport(value = "birthday", type = ExcelDataEnum.DATE, dateFormat = "yyyy-MM-dd")
    private Date birthday;

    @ExcelExport("salary")
    private Double salary;

    @ExcelExport("isActive")
    private Boolean isActive;
    @ExcelExport("inMess")
    private String inMess;

    // 构造方法、getter、setter省略
    // 实际使用时请添加 Lombok 注解或手动生成
}