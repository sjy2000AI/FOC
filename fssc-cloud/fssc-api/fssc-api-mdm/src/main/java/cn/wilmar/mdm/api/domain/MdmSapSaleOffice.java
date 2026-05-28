package cn.wilmar.mdm.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * SAP客户销售办事处
 *
 * @TableName mdm_sap_sale_office
 */
@TableName(value = "mdm_sap_sale_office")
@Data
public class MdmSapSaleOffice extends BaseEntity implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 销售办事处
     */
    private String saleOffice;

    /**
     * 销售办事处描述
     */
    private String saleOfficeTxt;

    /**
     * 删除标记(0:正常；1:删除)
     */
    private Integer deleteFlag;


    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
