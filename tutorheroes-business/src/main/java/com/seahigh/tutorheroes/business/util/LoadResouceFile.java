package com.seahigh.tutorheroes.business.util;

import cn.hutool.core.io.resource.ClassPathResource;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * @author wangyonggang
 * @date 2023/6/9
 * @description
 */
public class LoadResouceFile {
    public static String loadResourceFileToString(String fileName) {

        ClassPathResource classPathResource = new ClassPathResource(fileName);
        InputStream stream = classPathResource.getStream();
        try {
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
