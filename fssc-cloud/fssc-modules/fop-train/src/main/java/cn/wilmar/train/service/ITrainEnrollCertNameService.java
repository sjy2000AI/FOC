package cn.wilmar.train.service;

import cn.wilmar.train.domain.TrainEnrollCertName;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 报名管理-岗位资质名称 Service
 */
public interface ITrainEnrollCertNameService extends IService<TrainEnrollCertName> {

    List<TrainEnrollCertName> listAll();

    /** 从系统字典 train_certificate_name 同步（补齐新增/更新label） */
    int syncFromDict();

    /** 新增资质名称（新增到字典并同步到本地） */
    int addCertName(String dictLabel);

    /** 改名（更新字典label并同步到本地） */
    int renameCertName(Long dictCode, String dictValue, String newLabel);
}

