package com.ruoyi.system.api.domain;

import cn.hutool.core.annotation.Alias;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 提单抬头文本ZSGSD002
 * @TableName mdm_sap_delvo_head_txt
 */
@TableName(value ="mdm_sap_delvo_head_txt")
@Data
public class MdmSapDelvoHeadTxt implements Serializable {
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
     * 文本:应用程序对象
     */
    private String tdobject;

    /**
     * 名称
     */
    private String tdobname;

    /**
     * 文本id
     */
    private String tdid;

    /**
     * 语言代码
     */
    private String tdspras;

    /**
     * 版本号组件
     */
    @JsonProperty("langua_iso")
    @Alias("langua_iso")
    private String languaIso;

    /**
     * 
     */
    @JsonProperty("text_head")
    @Alias("text_head")
    private String textHead;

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

    @TableField(exist = false)
    private List<MdmSapDelvoHeadTxtDetail> delvoHeadTextDetailLst;
}