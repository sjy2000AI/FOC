package com.ruoyi.system.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 提单抬头文本明细ZSGSD003
 * @TableName mdm_sap_delvo_head_txt_detail
 */
@TableName(value ="mdm_sap_delvo_head_txt_detail")
@Data
public class MdmSapDelvoHeadTxtDetail implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 销售和分销凭证号
     */
    private String vbeln;

    /**
     * 文本id
     */
    private String tdid;

    /**
     * 语言代码
     */
    private String tdspras;

    /**
     * 标记列
     */
    private String tdformat;

    /**
     * 文本行
     */
    private String tdline;

    /**
     * 标识：删除输入 1:是 0:否
     */
    @ApiModelProperty(value = "删除标识", notes = "(0:正常1:删除)")
    private Integer delflg=0;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 更新时间
     */
    private Date updateTime;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}