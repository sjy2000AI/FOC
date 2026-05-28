package cn.wilmar.acrc.domain.vo;

import lombok.Data;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: BolAcctNumVO
 * @Description: 提单对账处理VO
 * @Author: yangmingrui
 * @CreateAt: 2025-06-17 21:29
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-06-17 21:29
 * @Comments: 提单对账处理VO
 * @version: V1.0
 */
@Data
public class BolAcctNumVO {

    /**
     * 是否存在多个提单单位
     */
    private boolean existMultiBolUnit;

    /**
       * 多个提单单位前提下是否存在结算单位为空的，即没有选择结算单位
       */
    private boolean existEmptySettlementUnit;

    /**
     * 是否有非定量包装
     */
    private boolean existNotFixedQuanPack;

    /**
     * 是否存在没有最小单位的物料
     */
    private boolean existNoMinUnit;

    /**
     * 是否存在没有无聊映射关系的物料
     */
    private boolean existNoMrtlMapping;

}
