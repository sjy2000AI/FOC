package cn.wilmar.work.service;

/**
 * 编码映射字典 Service
 */
public interface IWorkCodeMappingService {

    /**
     * 根据映射类型 + 源值获取目标值。
     * 若未配置返回 null。
     */
    String getTargetValue(String mapType, String sourceKey);
}

