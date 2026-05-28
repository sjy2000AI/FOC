
package cn.wilmar.voucher.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 凭证数据信息修改日志表
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "凭证数据信息修改日志")
@TableName(value = "voucher_data_info_modify_log")
@Data
public class VoucherDataInfoModifyLog extends BaseEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 凭证数据信息id
     */
    @ApiModelProperty(value = "凭证数据信息id")
    private Long voucherId;

    /**
     * 单据编号
     */
    @ApiModelProperty(value = "单据编号")
    private String businessId;

    /**
     * 字段ID
     */
    @ApiModelProperty(value = "字段ID")
    private String fieldId;

    /**
     * 字段名称
     */
    @ApiModelProperty(value = "字段名称")
    private String fieldName;

    /**
     * 字段位置(1:凭证抬头；2:凭证行项目)
     */
    @ApiModelProperty(value = "字段位置(1:凭证抬头；2:凭证行项目)")
    private Integer fieldPosition;

    /**
     * 修改前
     */
    @ApiModelProperty(value = "修改前")
    private String oldValue;

    /**
     * 修改后
     */
    @ApiModelProperty(value = "修改后")
    private String value;

    /**
     * 修改节点
     */
    @ApiModelProperty(value = "修改节点")
    private String modifyNode;

    /**
     * 操作类型
     */
    @ApiModelProperty(value = "操作类型")
    private String operateType;

    /**
     * 操作人类型:M-人工，S-系统
     */
    @ApiModelProperty(value = "操作人类型:M-人工，S-系统")
    private String operatorType;

    /**
     * 会计凭证行项目号
     */
    @ApiModelProperty(value = "会计凭证行项目号")
    private String accountingVoucherLineNo;

    /**
     * 提交批次
     */
    @ApiModelProperty(value = "提交批次")
    private String batchNo;

    /**
     * 操作(C-新増,R-重新产生,U-修改,D-删除)
     */
    @ApiModelProperty(value = "操作(C-新増,R-重新产生,U-修改,D-删除)")
    private String operate;

    /**
     * 分录区类型
     */
    private Integer type;
    /**
     * 序号
     */
    private Integer pos;
}