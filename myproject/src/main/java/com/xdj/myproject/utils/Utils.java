package com.xdj.myproject.utils;


import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;

import java.util.UUID;

public class Utils {
    private static ApplicationContext context;

    public static String getSalt(){
        return UUID.randomUUID().toString().substring(4,8);
    }

    //在启动类里面将ApplicationContext传递进来
    public static void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        context=applicationContext;
    }

    public static <T> T getBean(Class<T> clazz){
        T bean = context.getBean(clazz);
        return bean;
    }

    public static Object getBean(String name){
        Object bean = context.getBean(name);
        return bean;
    }
}