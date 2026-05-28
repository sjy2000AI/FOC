package cn.wilmar.reimb.domain.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhouming
 * @version 1.0
 * @description: 查询的公司信息
 * @date 2025年1月16日 13:11
 */
@Data
@NoArgsConstructor
public class CompanyInfoVo {
    private String companyCode;
    private String companyTxt;
    private String bukrs;

}
