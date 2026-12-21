package com.xdj.myproject.enums;

/**
 * 敏感数据类型及统一的脱敏规则
 */
public enum SensitiveType {

    /**
     * 手机号：保留前 3 位和后 4 位
     */
    PHONE {
        @Override
        public String mask(String value) {
            return maskMiddle(value, 3, 4);
        }
    },

    /**
     * 身份证号：保留前 6 位和后 4 位
     */
    ID_CARD {
        @Override
        public String mask(String value) {
            return maskMiddle(value, 6, 4);
        }
    },

    /**
     * 银行卡号：保留前 4 位和后 4 位
     */
    BANK_CARD {
        @Override
        public String mask(String value) {
            return maskMiddle(value, 4, 4);
        }
    },

    /**
     * 邮箱：保留用户名前 2 位，域名不变
     */
    EMAIL {
        @Override
        public String mask(String value) {
            if (value == null || value.isEmpty()) {
                return value;
            }
            int at = value.indexOf('@');
            if (at <= 0) {
                return maskTail(value, 2);
            }
            String local = value.substring(0, at);
            int keep = Math.min(2, local.length() - 1);
            return local.substring(0, keep)
                    + repeat('*', Math.max(local.length() - keep, 1))
                    + value.substring(at);
        }
    },

    /**
     * 地址：保留前 6 位，其余隐藏
     */
    ADDRESS {
        @Override
        public String mask(String value) {
            return maskTail(value, 6);
        }
    };

    public abstract String mask(String value);

    /**
     * 保留首尾若干位，中间用 * 替换
     */
    protected static String maskMiddle(String value, int prefix, int suffix) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        if (value.length() <= prefix + suffix) {
            return repeat('*', value.length());
        }
        return value.substring(0, prefix)
                + repeat('*', value.length() - prefix - suffix)
                + value.substring(value.length() - suffix);
    }

    /**
     * 保留前若干位，其余用 * 替换
     */
    protected static String maskTail(String value, int prefix) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        if (value.length() <= prefix) {
            return repeat('*', value.length());
        }
        return value.substring(0, prefix) + repeat('*', value.length() - prefix);
    }

    protected static String repeat(char c, int count) {
        StringBuilder sb = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            sb.append(c);
        }
        return sb.toString();
    }
}
