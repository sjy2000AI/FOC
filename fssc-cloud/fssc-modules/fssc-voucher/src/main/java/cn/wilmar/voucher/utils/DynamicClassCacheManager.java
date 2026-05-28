package cn.wilmar.voucher.utils;

import cn.wilmar.voucher.dto.DynamicClassField;
import com.ruoyi.common.core.exception.ServiceException;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class DynamicClassCacheManager {
    // 使用ConcurrentHashMap保证线程安全
    private static final Map<String, Class<?>> CLASS_CACHE = new ConcurrentHashMap<>();

    // 最大缓存大小
    private static final int MAX_CACHE_SIZE = 1000;

    /**
     * 根据字段列表生成缓存键
     */
    public static String generateCacheKey(List<? extends DynamicClassField> fields) {
        if (fields == null || fields.isEmpty()) {
            throw new ServiceException("维度属性列表不能为空");
        }

        // 按字段名排序以确保相同字段集生成相同的键
        String fieldSignature = fields.stream()
                .filter(field -> field != null && field.getDynamicField() != null)
                .map(DynamicClassField::getCacheKey)
                .sorted()
                .collect(Collectors.joining("|"));

        // 生成MD5哈希作为缓存键
        return generateMD5(fieldSignature);
    }

    /**
     * 获取缓存的类
     */
    public static Class<?> getCachedClass(String cacheKey) {
        return CLASS_CACHE.get(cacheKey);
    }

    /**
     * 缓存类
     */
    public static void cacheClass(String cacheKey, Class<?> clazz) {
        // 控制缓存大小
        if (CLASS_CACHE.size() >= MAX_CACHE_SIZE) {
            evictOldestEntries();
        }
        CLASS_CACHE.put(cacheKey, clazz);
    }

    /**
     * 清除缓存
     */
    public static void clearCache() {
        CLASS_CACHE.clear();
    }

    /**
     * 获取缓存大小
     */
    public static int getCacheSize() {
        return CLASS_CACHE.size();
    }

    /**
     * 生成MD5哈希
     */
    private static String generateMD5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(input.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            // 如果MD5不可用，使用简单哈希
            return String.valueOf(input.hashCode());
        }
    }

    /**
     * 淘汰最久未使用的缓存项
     */
    private static void evictOldestEntries() {
        int removeCount = Math.max(1, MAX_CACHE_SIZE / 10);
        int count = 0;

        for (String key : CLASS_CACHE.keySet()) {
            if (count++ >= removeCount) break;
            CLASS_CACHE.remove(key);
        }
    }
}
