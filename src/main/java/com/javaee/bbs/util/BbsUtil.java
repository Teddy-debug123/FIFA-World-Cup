package com.javaee.bbs.util;

import org.apache.commons.lang3.StringUtils;
import org.springframework.util.DigestUtils;

import java.util.UUID;

/**
 * @author: tianzihe
 * @date: 2026/4/13 - 14:21
 * @mail: maxtian123@hotmail.com
 * @info:
 */
public class BbsUtil {
    public static String generateUUID(){
        return UUID.randomUUID().toString().replaceAll("-","");
    }public static String md5(String key){
        if (StringUtils.isBlank(key)){
            return null;
        }else {
            return DigestUtils.md5DigestAsHex(key.getBytes());
        }
    }
}
