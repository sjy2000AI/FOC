package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;

/**
 * @Description: CCP借贷项可开票类型
 * @Author: xinpu
 * @Date: 2024-04-09 13:09
 * @Version: v1.0
 **/
@ApiModel(value = "MdmLoanInvoiceType", description = "CCP借贷项可开票类型")
@TableName(value ="mdm_loan_invoice_type")
@Data
public class MdmLoanInvoiceType implements Serializable {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * 序号
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 借贷项类型
     */
    private String auarn;

    /**
     * 可开票类型
     */
    private String fkarv;
}