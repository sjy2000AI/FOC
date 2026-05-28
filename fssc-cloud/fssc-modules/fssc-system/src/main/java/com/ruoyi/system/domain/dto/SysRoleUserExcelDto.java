package com.ruoyi.system.domain.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 角色用户导出数据
 * @date 2025/5/27 13:14
 */
@Data
public class SysRoleUserExcelDto implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty("*角色编号")
    private Long roleId;

    @ExcelProperty("角色名称")
    private String roleName;

    @ExcelProperty("*用户编号")
    private Long userId;

    @ExcelProperty("用户账号")
    private String userName;

    @ExcelProperty("用户姓名")
    private String nickName;
}
