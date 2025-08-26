package com.xx.pan.server.common.aspect;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import com.xx.pan.server.common.annotation.SqlCollector;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 对mybatis的日志输出格式修改，只能识别以mapper结尾文件名称
 * 原来日志文件:
 * ==>  Preparing: INSERT INTO tableName ( column_1,column_1) VALUES ( ?, ?, ?, ?, ?, ?, ?, ?, ?, ? )
 * ==>  Parameters: value_1(Long), value_2(String)
 * <==    Updates: 1
 * <==      Total: 1
 * 修改后日志文件:
 * SQL: INSERT INTO tableName ( column_1,column_2 ) values(value_1,value_2) | time: 3ms | total: 1
 * 存在内存泄漏问题，threadLocal,需要解决标识，
 */


@Component
@Slf4j
public class MybatisSqlLogFilter extends Filter<ILoggingEvent> {
    //    private Level level;
//
//    public void setLevel(Level level) {
//        this.level = level;
//    }
    private static final Logger SQL_LOGGER = LoggerFactory.getLogger("SQL_LOGGER");
    private static final Pattern PREPARE_PATTERN = Pattern.compile("==>\\s+Preparing:\\s+(.+)");
    private static final Pattern PARAMS_PATTERN = Pattern.compile("==>\\s+Parameters:\\s+(.+)");
    private static final Pattern UPDATE_PATTERN = Pattern.compile("<==\\s+Updates:\\s+(\\d+)");
    private static final Pattern TOTAL_PATTERN = Pattern.compile("<==\\s+Total:\\s+(\\d+)");
    //每个web请求都会有一个一个单独的线程，如果使用静态变量会导致线程紊乱
    private static final ThreadLocal<Map<String, Object>> SQL_CONTEXT = ThreadLocal.withInitial(HashMap::new);
    private static final ThreadLocal r=new ThreadLocal<>();
    private static Integer count = 0;
    @Autowired(required = false)
    private SqlCollector sqlCollector;

    /**
     * @param event
     * @return FilterReply 枚举三个参数accept直接输出，neutral 传递下一个 deny 打印直接舍弃
     */
/*    @Override
    public FilterReply decide(ILoggingEvent event) {
        SQL_LOGGER.info("==SQL_LOGGER-decide测试调用==");
        String message = event.getFormattedMessage();
        String loggerName = event.getLoggerName();
        if (!loggerName.contains("mapper") && !loggerName.contains("Mapper")) {
            return FilterReply.NEUTRAL;
        }
        // 只处理 MyBatis/MyBatis-Plus Mapper 执行 SQL 的日志
        // MyBatis-Plus 会用 Mapper 接口全限定名作为 loggerName
        long timestamp = event.getTimeStamp();
        Map<String, Object> context = SQL_CONTEXT.get();
        Matcher prepareMatcher = PREPARE_PATTERN.matcher(message);
        if (prepareMatcher.find()) {
            context.put("method", loggerName);
            context.put("sql", prepareMatcher.group(1));
            context.put("startTime", timestamp);
            return FilterReply.DENY;
        }
        Matcher paramsMatcher = PARAMS_PATTERN.matcher(message);
        if (paramsMatcher.find()) {
            context.put("params", paramsMatcher.group(1));
            return FilterReply.DENY;
        }
        // 处理更新操作
        Matcher updateMatcher = UPDATE_PATTERN.matcher(message);
        if (updateMatcher.find()) {
            processSqlResult(context, timestamp, updateMatcher.group(1), "UPDATE");
            return FilterReply.DENY;
        }
        // 处理查询操作（新增Total模式匹配）
        Matcher totalMatcher = TOTAL_PATTERN.matcher(message);
        if (totalMatcher.find()) {
            processSqlResult(context, timestamp, totalMatcher.group(1), "QUERY");
            return FilterReply.DENY;
        }
        // 添加防御性清理：如果检测到可能的内存泄漏迹象（上下文过大）
        if (context.size() > 10) {
//            log.warn("检测到可能的内存泄漏，清理SQL上下文: {}", context);
            SQL_LOGGER.warn("检测到可能的内存泄漏，清理SQL上下文: {}", context);
            context.clear();
        }
        return FilterReply.NEUTRAL;
    }*/
    @Override
    public FilterReply decide(ILoggingEvent event) {
        String message = event.getFormattedMessage();
        String loggerName = event.getLoggerName();

        // 只处理 MyBatis-Plus Mapper 接口的日志
        // 根据你的项目结构调整包名
        if (!loggerName.contains("mapper") && !loggerName.contains("Mapper")) {
            return FilterReply.NEUTRAL;
        }

        long timestamp = event.getTimeStamp();
        Map<String, Object> context = SQL_CONTEXT.get();

        Matcher prepareMatcher = PREPARE_PATTERN.matcher(message);
        if (prepareMatcher.find()) {
            context.put("method", loggerName);
            context.put("sql", prepareMatcher.group(1));
            context.put("startTime", timestamp);
            return FilterReply.DENY;
        }

        Matcher paramsMatcher = PARAMS_PATTERN.matcher(message);
        if (paramsMatcher.find()) {
            context.put("params", paramsMatcher.group(1));
            return FilterReply.DENY;
        }

        Matcher updateMatcher = UPDATE_PATTERN.matcher(message);
        if (updateMatcher.find()) {
            processSqlResult(context, timestamp, updateMatcher.group(1), "UPDATE");
            return FilterReply.DENY;
        }

        Matcher totalMatcher = TOTAL_PATTERN.matcher(message);
        if (totalMatcher.find()) {
            processSqlResult(context, timestamp, totalMatcher.group(1), "QUERY");
            return FilterReply.DENY;
        }

        return FilterReply.NEUTRAL;
    }
    /**
     * 处理SQL执行结果
     */
    private void processSqlResult(Map<String, Object> context, long timestamp, String resultLine, String operationType) {
        String sql = (String) context.get("sql");
        String params = (String) context.get("params");
        Long startTime = (Long) context.get("startTime");
        String method = (String) context.get("method");
        if (sql != null && startTime != null) {
            String formattedSql = formatSqlWithParams(sql, params);
            long duration = timestamp - startTime;
            SQL_LOGGER.info("===processSqlResult输出结果====");
            SQL_LOGGER.info("{} |\n  ===>method:{}\n  ===>OPERATION:{}\n  ===>SQL:{} \n  ===>RESULT : TIME:{}ms | TOTAL:{}\n",
                    formatTimestamp(timestamp), method, operationType, formattedSql,
                    duration, resultLine);
            if (sqlCollector != null) {
                sqlCollector.addSql(formattedSql);
            }
        }
        context.clear();
    }

    /**
     * 组装sql
     *
     * @param sql
     * @param params
     * @return
     */
    private String formatSqlWithParams(String sql, String params) {
        if (params == null) return sql;
        try {
            // 改进参数解析，处理各种数据类型
            String[] paramArray = params.split(",\\s*");
            String resultSql = sql;
            for (String param : paramArray) {
                // 清理参数，移除类型信息
                String cleanParam = param.replaceAll("\\([a-zA-Z]+\\)", "").trim();
                // 处理特殊字符转义
                if (cleanParam.contains("'")) {
                    cleanParam = cleanParam.replace("'", "''");
                }
                // 替换SQL中的占位符
                resultSql = resultSql.replaceFirst("\\?", "'" + cleanParam + "'");
            }
            return resultSql;
        } catch (Exception e) {
//            log.warn("SQL参数格式化失败: {}", e.getMessage());
            SQL_LOGGER.warn("SQL参数格式化失败: {}", e.getMessage());
            return sql + " | Params: " + params;
        }
    }

    /**
     * 执行时间
     *
     * @param timestamp
     * @return
     */
    private String formatTimestamp(long timestamp) {
        return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                .format(new java.util.Date(timestamp));
    }

    @Override
    public void start() {
        super.start();
        log.info("✅{}启动成功", "SqlLogFilter");
    }

    @Override
    public void stop() {
        super.stop();
        // 关闭清理调度器
        // 清理ThreadLocal
        SQL_CONTEXT.remove();
//        log.info("✅{}已关闭", "SqlLogFilter");
    }

    public static void main(String[] args) {
        // 测试代码保持不变
        String str1 = "Preparing: SELECT user_id,username,password,salt,question,answer,create_time,update_time FROM r_pan_user WHERE (username = ?)";
        Matcher matcher = PREPARE_PATTERN.matcher(str1);
        if (matcher.find()) {
            String group0 = matcher.group(0);
            System.out.println("group0:" + group0);
            String group1 = matcher.group(1);
            System.out.println(group1);
        }

        // 测试Total模式
        String totalStr = "<==      Total: 1";
        Matcher totalMatcher = TOTAL_PATTERN.matcher(totalStr);
        if (totalMatcher.find()) {
            String group = totalMatcher.group(1);
            System.out.println("Total: " + group);
        }
    }
}