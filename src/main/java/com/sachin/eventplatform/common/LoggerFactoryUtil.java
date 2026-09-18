package com.sachin.eventplatform.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoggerFactoryUtil {
    private LoggerFactoryUtil(){}
    public static Logger getLogger(Class<?>clazz){
        return LoggerFactory.getLogger(clazz);
    }

}
