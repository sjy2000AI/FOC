package cn.wilmar.train.service;

import cn.wilmar.train.domain.TrainEnrollExamDateConfig;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Map;

/**
 * 报名管理-考试日期配置 Service
 */
public interface ITrainEnrollExamDateConfigService extends IService<TrainEnrollExamDateConfig> {

    /**
     * 获取配置（若不存在返回默认配置）
     */
    Map<String, Object> getConfigView();

    /**
     * 保存配置（会计算并更新最近考试日期）
     */
    void saveConfig(Map<String, Object> body);
}

