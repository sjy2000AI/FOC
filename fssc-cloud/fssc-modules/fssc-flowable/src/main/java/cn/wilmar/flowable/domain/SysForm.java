package cn.wilmar.flowable.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serial;

/**
 * 表单对象 sys_form
 *
 * @author Tony
 * @date 2021-03-30
 */
@Data
@ApiModel("单据定义")
public class SysForm extends BaseEntity {

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @Excel(name = "表单ID")
    private Integer formId;

    /**
     * 表单主键
     */
    @Excel(name = "表单编码")
    private String formCode;

    /**
     * 业务类型
     */
    @Excel(name = "业务类型")
    private String businessType;

    /**
     * 业务类型描述
     */
    @Excel(name = "业务类型描述")
    private String businessTypeTxt;

    /**
     * 前端对应的组件参数
     */
    @Excel(name = "前端对应的组件参数")
    private String component;

    /**
     * 表单名称
     */
    @Excel(name = "表单名称")
    private String formName;

    /**
     * 表单类别
     */
    @Excel(name = "表单类别")
    private String formCategory;

    /**
     * 表单内容
     */
    @Excel(name = "表单内容")
    private String formContent;

    @Excel(name = "发起流程显示的名称")
    private String displayExpression;

}
