package cn.wilmar.train.service;

import cn.wilmar.train.domain.TrainEnrollCertDeptConfig;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 报名管理-岗位资质配置 Service
 */
public interface ITrainEnrollCertDeptConfigService extends IService<TrainEnrollCertDeptConfig> {

    List<TrainEnrollCertDeptConfig> selectList(TrainEnrollCertDeptConfig query);

    int insertConfig(TrainEnrollCertDeptConfig config);

    int updateConfig(TrainEnrollCertDeptConfig config);

    int deleteByIds(String[] ids);

    /**
     * 从系统字典 train_certificate_name 同步到配置表：
     * - 字典中的每个值生成一行“资质名称配置”（部门/组别/岗位类型为空，后续再绑定）
     * - 若配置表已存在相同 certificateValue 或 certificateLabel，则跳过
     * @return 本次插入的行数
     */
    int syncFromDict();
}

