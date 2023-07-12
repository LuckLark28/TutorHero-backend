package com.seahigh.tutorheroes.common.utils;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * @author wangyonggang
 * @date 2023/7/12
 * @description
 */
@Component
public class ProfileUtils implements ApplicationContextAware {

    private static ApplicationContext context= null;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        context = applicationContext;
    }

    public static String getActiveProfile(){
        String[] profiles = context.getEnvironment().getActiveProfiles();
        if(profiles.length != 0){
            return profiles[0];
        }
        return "";
    }
}
