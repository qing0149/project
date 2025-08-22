package com.xx.pan.server.common.annotation;

import com.alibaba.druid.filter.stat.StatFilter;
import com.alibaba.druid.proxy.jdbc.StatementProxy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DruidSlowSqlListener extends StatFilter {

    private final SqlCollector sqlCollector;
    @Override
    protected void handleSlowSql(StatementProxy statementProxy) {
        try {
            // 获取执行的SQL
            String sql = statementProxy.getBatchSql() != null
                    ? statementProxy.getBatchSql()
                    : statementProxy.getLastExecuteSql();

            // 获取执行耗时（ms）
            long millis = statementProxy.getLastExecuteTimeNano() / 1_000_000;
            // 添加到SQL收集器
            sqlCollector.addSql("【DRUID_SLOW_SQL】" + sql + " | 耗时: " + millis + "ms");
            // 单独输出日志
            log.warn("【慢SQL告警】耗时 {} ms, SQL: {}", millis, sql);
        } catch (Exception e) {
            log.error("处理Druid慢SQL失败", e);
        }
    }
}
