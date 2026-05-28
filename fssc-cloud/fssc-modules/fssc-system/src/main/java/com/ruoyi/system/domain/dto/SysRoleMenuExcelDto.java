package com.ruoyi.system.domain.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 角色和菜单导出数据
 * @date 2025/5/27 10:00
 */
@Data
public class SysRoleMenuExcelDto implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    @ExcelProperty("角色ID")
    private Long roleId;

    @ExcelProperty("角色名称")
    private String roleName;

    @ExcelIgnore
    private Long menuId;

    @ExcelIgnore
    private String menuName;

    @ExcelIgnore
    private Long parentId;

    @ExcelProperty("菜单路径")
    @ColumnWidth(40)
    private String menuPath;

    @ExcelIgnore
    private Integer menuLevel;

    @ExcelProperty("菜单类型")
    private String menuType;

}
