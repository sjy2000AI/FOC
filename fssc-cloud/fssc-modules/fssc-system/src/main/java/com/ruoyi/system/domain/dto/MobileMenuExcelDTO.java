package com.ruoyi.system.domain.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.domain.dto
 * @ClassName: MobileMenuExcelDTO
 * @Description: 移动菜单导出数据DTO
 * @Author: yangmingrui
 * @CreateAt: 2025-05-30 17:26
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-05-30 17:26
 * @Comments: 移动菜单导出数据DTO
 * @version: V1.0
 */
@Data
@ExcelIgnoreUnannotated
public class MobileMenuExcelDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty("菜单ID")
    private Long menuId;

    @ExcelProperty("菜单名称")
    private String menuName;

    @ExcelProperty("父菜单ID")
    @ExcelIgnore
    private Long parentId;

    @ExcelProperty("排序")
    private Integer orderNum;

    @ExcelProperty("路由地址")
    private String path;

    @ExcelProperty("组件路径")
    private String component;

    @ExcelProperty("路由参数")
    private String query;

    /**
     * 是否为外链（0是 1否）
     */
    @ExcelProperty("是否外链")
    private String isFrame;

    /**
     * 是否缓存（0缓存 1不缓存）
     */
    @ExcelProperty("是否缓存")
    private String isCache;

    /**
     * 菜单类型（M目录 C菜单 F按钮）
     */
    @ExcelProperty("菜单类型")
    private String menuType;

    /**
     * 显示状态（0显示 1隐藏）
     */
    @ExcelProperty("显示状态")
    private String visible;

    /**
     * 菜单状态（0正常 1停用）
     */
    @ExcelProperty("菜单状态")
    private String status;

    @ExcelProperty("权限标识")
    private String perms;

    @ExcelProperty("菜单图标")
    private String iconUrl;

    @ExcelProperty("创建者")
    private String createBy;

    @ExcelProperty("创建时间")
    private Date createTime;

    @ExcelProperty("更新者")
    private String updateBy;

    @ExcelProperty("更新时间")
    private Date updateTime;

    @ExcelProperty("备注")
    private String remark;

}
