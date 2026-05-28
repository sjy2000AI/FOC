package cn.wilmar.system.domain;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

/**
 * 流水号生成器对象 sys_serial_number
 * 
 * @author shijunyi
 * @date 2024-06-03
 */
@Data
@TableName("sys_serial_number")
public class SysSerialNumber extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 岗位ID */
    private Long id;

    /** 规则ID */
    @Excel(name = "规则ID")
    private Long ruleId;

    /** 所属模块 */
    @Excel(name = "所属模块")
    private String ruleModle;

    /** 前缀字符 */
    @Excel(name = "前缀字符")
    private String codePrefix;

    /** 日期格式 */
    @Excel(name = "日期格式")
    private String dateFormat;

    /** 起始编号 */
    @Excel(name = "起始编号")
    private Long initNumber;

    /** 流水位数 */
    @Excel(name = "流水位数")
    private Long serialNumber;

    /** 分隔符 */
    @Excel(name = "分隔符")
    private String charSplitter;

    /** 是否删除 */
    @TableLogic
    private Integer isDeleted;

    /** 乐观锁版本号 */
    @Version
    private Long version;



}
