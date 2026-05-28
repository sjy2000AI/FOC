package com.ruoyi.system.api.domain.vo;

import com.ruoyi.system.api.domain.MdmSapSoHead;
import com.ruoyi.system.api.domain.MdmSapSoItem;
import com.ruoyi.system.api.domain.MdmSapSoItemCond;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Description: 借贷项销售订单对账数据封装类
 * @Author: xinpu
 * @Date: 2024-07-02 1:17
 * @Version: v1.0
 **/
@Data
public class AcrcLoanSoDataDto implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * 销售凭证
     */
    private String vbeln;

    /**
     * 销售订单抬头数据
     */
    private MdmSapSoHead soHead;
    /**
     * 销售订单行项目数据
     */
    private List<MdmSapSoItem> soItemLst;

    /**
     * 销售订单定价数据
     */
    private List<MdmSapSoItemCond> soItemCondLst;
}