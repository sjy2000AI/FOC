package cn.wilmar.flowable.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serial;
import java.io.Serializable;

/**
 * 流程表单的公共数据和流程参数
 * @TableName flow_form_data
 * @author zhanliangliang
 */
@TableName(value = "flow_form_data")
@Data
public class FlowFormData extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = -1902714408653217737L;

    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 业务单号
     */
    @NotEmpty(message = "业务单号不能为空")
    private String businessId;


    /**
     * 表单公共数据的JSON
     * 参考 cn.wilmar.flowable.api.domain.FormCommonData
     */
    private String commData;

    /**
     * 流程参数
     */
    private String flowParams;

    /**
     * 单据状态(5:草稿;1-已发起流程)
     */
    private int status;

    /**
     * 公司编码
     */
    private String bukrs;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 单据id
     */
    private Integer formId;

    /**
     * 单据编码
     */
    private String formCode;

}
