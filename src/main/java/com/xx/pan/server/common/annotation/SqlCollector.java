package com.xx.pan.server.common.annotation;

import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
public class SqlCollector {
    private static final ThreadLocal<List<String>> SQLCollector = ThreadLocal.withInitial(ArrayList::new);
    public void start() {
        SQLCollector.get().clear();
    }
    public void addSql(String sql) {
        SQLCollector.get().add(sql);
    }
    public List<String> stop() {
        List<String> sqlList = new ArrayList<>(SQLCollector.get());
        SQLCollector.remove();
        return sqlList;
    }
}
