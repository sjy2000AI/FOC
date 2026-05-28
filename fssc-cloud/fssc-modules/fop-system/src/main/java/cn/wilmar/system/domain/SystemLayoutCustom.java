package cn.wilmar.system.domain;

import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 自定义布局对象 system_layout_custom
 * 
 * @author kongjie
 * @date 2024-04-12
 */
@Data
public class SystemLayoutCustom extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private String id;

    /** 用户账号 */
    @Excel(name = "用户账号")
    private String userName;

    /** dept id【用于布局模板】 */
    @Excel(name = "dept id【用于布局模板】")
    private Long deptId;

    /** 布局表名称 */
    @Excel(name = "布局表名称")
    private String layoutName;

    /** 布局级别：1是公司级 2 是部门级 3 是组级 4 是个人级，依次升高 */
    @Excel(name = "布局级别：1是公司级 2 是部门级 3 是组级 4 是个人级，依次升高")
    private String layoutLevel;

    /** 页面布局json字符串 */
    @Excel(name = "页面布局json字符串")
    private String layoutColumnList;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;



}
