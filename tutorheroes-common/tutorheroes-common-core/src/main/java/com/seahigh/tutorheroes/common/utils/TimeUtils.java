package com.seahigh.tutorheroes.common.utils;

import com.seahigh.tutorheroes.common.exception.TutorHeroesException;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * @author wangyonggang
 * @date 2023/4/10
 * @description
 */
public class TimeUtils {
    public static Long now() {
        return System.currentTimeMillis() / 1000;
    }

    public static Long strToTs(String time, String format, Locale locale) throws ParseException {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        if (!"".equals(format)) {
            simpleDateFormat = new SimpleDateFormat(format, locale);
        }
        Date date = simpleDateFormat.parse(time);
        return date.getTime();
    }
}
