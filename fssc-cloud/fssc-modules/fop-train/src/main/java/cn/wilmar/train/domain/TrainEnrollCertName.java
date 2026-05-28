package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

/**
 * 报名管理-岗位资质名称（从系统字典 train_certificate_name 镜像同步）
 */
@TableName("train_enroll_cert_name")
@Data
public class TrainEnrollCertName extends BaseEntity {

    private String id;

    /** sys_dict_data.dict_code */
    private Long dictCode;

    /** sys_dict_data.dict_value */
    private String dictValue;

    /** sys_dict_data.dict_label */
    private String dictLabel;
}

