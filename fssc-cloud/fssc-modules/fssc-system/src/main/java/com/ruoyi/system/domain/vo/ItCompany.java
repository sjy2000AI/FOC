package com.ruoyi.system.domain.vo;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.ruoyi.common.core.config.jackson.SapInvalidXFlagDeserializer;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.system.domain.vo
 * @className: IT_COMPANY
 * @description: 公司代码主数据Idoc推送过来的JSON结构
 * @author: guofeng5
 * @createAt: 2024-01-16 13:23
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-01-16 13:23
 * @comments: Idoc推送过来的JSON结构
 * @version: V1.0
 */
@Data
@NoArgsConstructor
public class ItCompany implements Serializable {
    //公司代码
    private String	bukrs;

    //公司名称
    private String	name1;

    //增值税登记号
    private String	stceg;

    //地址
    private String	street;

    //电话
    private String	tel;

    //银行名称
    private String	banka;

    //银行账户号码
    private String	bankn;

    //百分率容差限制
    private String	proz2;

    //公司性质（1营销公司）
    private String	gstype;

    //未上SAP标识
    @JsonDeserialize(using = SapInvalidXFlagDeserializer.class)
    private String	znonsap;

    //币种
    private String	waers;
}
