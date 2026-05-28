package cn.wilmar.work.service.impl;

import cn.wilmar.work.domain.WorkCodeMapping;
import cn.wilmar.work.mapper.WorkCodeMappingMapper;
import cn.wilmar.work.service.IWorkCodeMappingService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.utils.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class WorkCodeMappingServiceImpl implements IWorkCodeMappingService {

    private static final long DEFAULT_CACHE_TTL_MS = 10 * 60 * 1000L;

    private final WorkCodeMappingMapper workCodeMappingMapper;

    private final ConcurrentHashMap<String, CacheEntry> cache = new ConcurrentHashMap<>();

    public WorkCodeMappingServiceImpl(WorkCodeMappingMapper workCodeMappingMapper) {
        this.workCodeMappingMapper = workCodeMappingMapper;
    }

    @Override
    public String getTargetValue(String mapType, String sourceKey) {
        if (StringUtils.isBlank(mapType) || StringUtils.isBlank(sourceKey)) {
            return null;
        }
        String cacheKey = mapType.trim() + "|" + sourceKey.trim();
        long now = System.currentTimeMillis();

        CacheEntry cached = cache.get(cacheKey);
        if (cached != null && cached.expireAtMs > now) {
            return cached.value;
        }

        WorkCodeMapping one = workCodeMappingMapper.selectOne(new LambdaQueryWrapper<WorkCodeMapping>()
                .eq(WorkCodeMapping::getMapType, mapType.trim())
                .eq(WorkCodeMapping::getSourceKey, sourceKey.trim())
                .eq(WorkCodeMapping::getIsDeleted, "0")
                .last("limit 1"));

        String value = one == null ? null : one.getTargetValue();
        // 允许缓存 null（避免不存在映射时每次都查库）
        cache.put(cacheKey, new CacheEntry(value, now + DEFAULT_CACHE_TTL_MS));
        return value;
    }

    private static final class CacheEntry {
        final String value;
        final long expireAtMs;

        CacheEntry(String value, long expireAtMs) {
            this.value = value;
            this.expireAtMs = expireAtMs;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            CacheEntry that = (CacheEntry) o;
            return expireAtMs == that.expireAtMs && Objects.equals(value, that.value);
        }

        @Override
        public int hashCode() {
            return Objects.hash(value, expireAtMs);
        }
    }
}

