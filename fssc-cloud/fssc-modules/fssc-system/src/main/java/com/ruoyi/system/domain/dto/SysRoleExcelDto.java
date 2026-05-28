package com.ruoyi.system.domain.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.system.util.converter.RoleDataScopeConverter;
import com.ruoyi.system.util.converter.RoleStatusConverter;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 角色Excel导出数据
 * @date 2025/5/27 15:23
 */
@Data
public class SysRoleExcelDto implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty("角色编号")
    private Long roleId;

    /**
     * 角色名称
     */
    @ExcelProperty("角色名称")
    private String roleName;

    /**
     * 角色权限
     */
    @ExcelProperty("权限字符")
    private String roleKey;

    /**
     * 角色排序
     */
    @ExcelProperty("显示顺序")
    private Integer roleSort;

    /**
     * 角色状态（0正常 1停用）
     */
    @ExcelProperty(value = "角色状态", converter = RoleStatusConverter.class)
    private String status;

    /**
     * 数据范围（1：所有数据权限；2：自定义数据权限；3：本部门数据权限；4：本部门及以下数据权限；5：仅本人数据权限）
     */
    @ExcelProperty(value = "数据权限范围", converter = RoleDataScopeConverter.class)
    private String dataScope;


}
