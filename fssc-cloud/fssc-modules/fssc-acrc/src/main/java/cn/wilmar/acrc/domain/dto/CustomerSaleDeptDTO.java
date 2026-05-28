package cn.wilmar.acrc.domain.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 客户销售办事处
 * @date 2025/8/29 16:26
 */
@Data
public class CustomerSaleDeptDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 客户代码
     */
    private String customer;
    /**
     * 销售组织
     */
    private String salesOrg;
    /**
     * 事业部
     */
    private String bu;
    /**
     * 销售办事处
     */
    private String saleDepartment;
    /**
     * 销售办事处描述
     */
    private String saleDepartmentTxt;
}
