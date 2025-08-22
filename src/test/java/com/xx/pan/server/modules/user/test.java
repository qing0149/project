package com.xx.pan.server.modules.user;

import com.xx.core.utils.excel.ExcelUtils;
import com.xx.core.utils.excel.config.ExcelExportConfig;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @Description
 * @Date 2025/8/21 14:42
 */
public class test {
    public static void main(String[] args) throws Exception {
        List<Object> users = new ArrayList<>();
        users.add(new User("张三", 25, new Date(), 10000.50, true, "1"));
        users.add(new User("李四", 30, new Date(), 15000.75, false, "2"));
        users.add(new User("王五", 30, new Date(), 15800.75, false, "3"));
        users.add(new User("赵6", 30, new Date(), 150880.75, false, "4"));
        ExcelExportConfig config = new ExcelExportConfig();
        config.setTemplatePath("C:\\Users\\30627\\Desktop\\code\\project\\r-pan\\src\\test\\java\\com\\xx\\pan\\server\\modules\\user\\worker.xlsx"); // Excel模板文件
        config.setOutputPath("output.xlsx");
        config.setDataList(users);
        ExcelUtils.exportExcel(config);
    }
}
