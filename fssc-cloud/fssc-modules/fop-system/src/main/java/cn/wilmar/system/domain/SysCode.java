package cn.wilmar.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 流水单号生成表
 * @TableName sys_flow_code
 */
@TableName(value ="sys_flow_code")
@Data
public class SysCode implements Serializable {

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
    /**
     * 自增ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 流水号前缀
     */
    private String codePrefix;

    /**
     * 年份
     */
    private String codeAnnual;

    /**
     * 月份
     */
    private String codeMonth;

    /**
     * 序号
     */
    private Integer codeSeq;

    /**
     * 业务单号
     */
    private String codeNo;


}