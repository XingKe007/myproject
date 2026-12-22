package com.xdj.myproject.config;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * 保存当前线程使用的数据源标识，使用栈结构支持嵌套调用时的数据源恢复。
 */
public final class DynamicDataSourceContextHolder {

    private static final ThreadLocal<Deque<String>> CONTEXT_HOLDER = ThreadLocal.withInitial(ArrayDeque::new);

    public static void push(String dataSourceKey) {
        CONTEXT_HOLDER.get().push(dataSourceKey);
    }

    public static String peek() {
        return CONTEXT_HOLDER.get().peek();
    }

    public static String poll() {
        return CONTEXT_HOLDER.get().poll();
    }

    private DynamicDataSourceContextHolder() {
    }
}
