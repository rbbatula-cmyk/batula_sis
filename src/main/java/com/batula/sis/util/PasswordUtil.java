package com.batula.sis.util;
import java.security.MessageDigest;import java.nio.charset.StandardCharsets;
public class PasswordUtil { public static String hash(String s)throws Exception{byte[] b=MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));StringBuilder x=new StringBuilder();for(byte n:b)x.append(String.format("%02x",n));return x.toString();} }
