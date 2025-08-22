package com.xx.pan.server.common.aspect;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import com.xx.pan.server.common.annotation.SqlCollector;
import lombok.extern.slf4j.Slf4j;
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
 * 修改后日志文件:
 * SQL: INSERT INTO tableName ( column_1,column_2 ) values(value_1,value_2) | time: 3ms | total: 1
 */

@Slf4j
@Component
public class MybatisSqlLogFilter extends Filter<ILoggingEvent> {
    private static final org.slf4j.Logger SQL_LOGGER = org.slf4j.LoggerFactory.getLogger("SQL_LOGGER");
    private static final Pattern PREPARE_PATTERN = Pattern.compile("==>\\s+Preparing:\\s+(.+)");
    private static final Pattern PARAMS_PATTERN = Pattern.compile("==>\\s+Parameters:\\s+(.+)");
    private static final Pattern UPDATE_PATTERN = Pattern.compile("<==\\s+Updates:\\s+(\\d+)");
    private static final ThreadLocal<Map<String, Object>> SQL_CONTEXT = ThreadLocal.withInitial(HashMap::new);
    @Autowired(required = false)
    private SqlCollector sqlCollector;

    /**
     * @param event
     * @return FilterReply 枚举三个参数accept直接输出，neutral 传递下一个 deny 打印直接舍弃
     */
    @Override
    public FilterReply decide(ILoggingEvent event) {
        String message = event.getFormattedMessage();
        String loggerName = event.getLoggerName();
        if (loggerName != null && loggerName.contains(".mapper.")) {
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
                String sql = (String) context.get("sql");
                String params = (String) context.get("params");
                Long startTime = (Long) context.get("startTime");
                String method = (String) context.get("method");
                String line = updateMatcher.group(1);
                if (sql != null) {
                    String formattedSql = formatSqlWithParams(sql, params);
                    long duration = timestamp - startTime;
                    SQL_LOGGER.info("{} |\n===>method:{}\n===>SQL:{} \n===>RESULT : TIME:{}ms | TOTAL:{}\n",
                            formatTimestamp(timestamp), method, formattedSql,
                            duration, line);
                    System.out.println(String.format("%s | \n===>SQL: %s \n===>RESULT : TIME: %s ms | TOTAL: %s\n",
                            formatTimestamp(timestamp), formattedSql,
                            duration, line));
                    if (sqlCollector != null) {
                        sqlCollector.addSql(formattedSql);
                    }
                }
                context.clear();
                return FilterReply.DENY;
            }
        }
        return FilterReply.NEUTRAL;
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
            String[] paramArray = params.split("\\([a-zA-Z]*\\),?");
            String resultSql = sql;
            for (String param : paramArray) {
                String cleanParam = param.trim();
                resultSql = resultSql.replaceFirst("\\?", "'" + cleanParam + "'");
            }
            return resultSql;
        } catch (Exception e) {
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
        log.info("✅{}已关闭", "SqlLogFilter");
    }

    public static void main(String[] args) {
        String str1 = "==>  Preparing: INSERT INTO r_pan_user ( user_id, username, password, salt, question, answer, create_time, update_time ) VALUES ( ?, ?, ?, ?, ?, ?, ?, ? )";
        Matcher matcher = PREPARE_PATTERN.matcher(str1);
        if (matcher.find()) {
            //group(0):整个匹配  group(1):第一个匹配
            String group0 = matcher.group(0);
            System.out.println("group0:" + group0);
            String group1 = matcher.group(1);
            System.out.println(group1);
        }
        String str2 = "==>  Parameters: 1958146828404985856(Long), 1958146827775840256(Long), 0(Long), 全部文件(String), 1(Integer), 0(Integer), 1958146827775840256(Long), 2025-08-20 20:39:19.157(Timestamp), 1958146827775840256(Long), 2025-08-20 20:39:19.157(Timestamp)";
        Matcher matcher1 = PARAMS_PATTERN.matcher(str2);
        if (matcher1.find()) {
            String group = matcher1.group(1);
            System.out.println(group);
        }
        String str3 = "<==    Updates: 1";
        Matcher matcher2 = UPDATE_PATTERN.matcher(str3);
        if (matcher2.find()) {
            String group = matcher2.group(1);
            System.out.println(group);
        }
    }
}