package com.ruoyi.common.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 百望云密码加密工具
 * 
 * @author ruoyi
 */
public class BaiwangPasswordUtils
{
    /**
     * 计算MD5
     * 
     * @param input 输入字符串
     * @return MD5字符串
     */
    public static String md5(String input)
    {
        try
        {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            byte[] hashBytes = digest.digest(input.getBytes());
            
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            
            return hexString.toString();
        }
        catch (NoSuchAlgorithmException e)
        {
            throw new RuntimeException("MD5算法不可用", e);
        }
    }
    
    /**
     * 测试方法
     */
    public static void main(String[] args)
    {
        // 替换为你的真实密码
        String password = "your_password";
        String md5Password = md5(password);
        System.out.println("原始密码: " + password);
        System.out.println("MD5密码: " + md5Password);
    }
}
