package cn.wilmar.system.domain;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

/**
 * RPA配置对象 rpa_config
 * 
 * @author shijunyi
 * @date 2024-07-26
 */
@Data
public class RpaConfig extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private String configId;

    /** 项目信息ID */
    @Excel(name = "项目信息ID")
    private Long projectId;

    /** 项目名称 */
    @Excel(name = "项目名称")
    private String projectName;


    /** 配置类型（0：默认，1：账号，2：密码） */
    @Excel(name = "配置类型", readConverterExp = "0=：默认，1：账号，2：密码")
    private Long configType;

    /** 配置名称 */
    @Excel(name = "配置名称")
    private String configName;

    /** 配置内容 */
    @Excel(name = "配置内容")
    private String configValue;

    /** 删除标志 */
    @TableLogic
    private Integer delFlg;

    /** 负责人 */
    @Excel(name = "负责人")
    private String projectOwnerName;

    /** 负责人 */
    @Excel(name = "负责部门")
    private String projectDept;

    /** 配置说明 */
    @Excel(name = "配置说明")
    private String remark;

}
