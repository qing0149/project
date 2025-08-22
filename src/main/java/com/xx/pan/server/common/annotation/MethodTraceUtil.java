package com.xx.pan.server.common.annotation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MethodTraceUtil {
    public static List<Map<String, Object>> getStructuredTrace(long duration) {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        List<Map<String, Object>> traceList = new ArrayList<>();
        for (StackTraceElement e : stackTrace) {
            if (e.getClassName().startsWith("com.xx.pan") && !e.getClassName().contains("cglib")) {
                Map<String, Object> info = new LinkedHashMap<>();
                info.put("method", e.getClassName() + "." + e.getMethodName());
                info.put("line", e.getLineNumber());
                info.put("durationMs", duration); // 在trace里补充总耗时
                traceList.add(info);
            }
        }
        return traceList;
    }
}
