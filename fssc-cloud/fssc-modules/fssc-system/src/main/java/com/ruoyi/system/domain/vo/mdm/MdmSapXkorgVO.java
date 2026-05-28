package com.ruoyi.system.domain.vo.mdm;

import lombok.Data;

import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.domain.vo
 * @ClassName: MdmSapXkorgVO
 * @Description: SAP虚拟销售组织VO
 * @Author: yangmingrui
 * @CreateAt: 2024-03-01 15:42
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-01 15:42
 * @Comments: SAP虚拟销售组织VO
 * @version: V1.0
 */
@Data
public class MdmSapXkorgVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 销售组织
     */
    private String vkorg;

    /**
     * 客户
     */
    private String kunnr;

    /**
     * 送达方
     */
    private String kunwe;

    /**
     * 虚拟销售组织
     */
    private String xkorg;
}
