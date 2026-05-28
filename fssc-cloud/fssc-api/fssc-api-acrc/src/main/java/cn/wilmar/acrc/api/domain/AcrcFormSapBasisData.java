package cn.wilmar.acrc.api.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.api.domain
 * @ClassName: AcrcFormSapBasisData
 * @Description: 对账平台我司基础数据类
 * @Author: yangmingrui
 * @CreateAt: 2024-01-26 10:57
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-01-26 10:57
 * @Comments: 对账平台我司基础数据类
 * @version: V1.0
 */
@TableName(value ="acrc_form_sap_data")
@Data
public class AcrcFormSapBasisData extends BaseEntity implements Serializable {
}
