package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 附件信息
 * @TableName acrc_form_attachment
 */
@TableName(value ="acrc_form_attachment")
@Data
public class AcrcFormAttachment extends BaseEntity implements Serializable {

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;


    /**
     * 序号
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 业务单号
     */
    private String businessId;

    /**
     * 文件名称
     */
    private String attachmentFileName;

    /**
     * 文件MD5值
     */
    private String fileMd5;

    /**
     * 文件大小(字节)
     */
    private Long fileSize;

    /**
     * 文件类型
     */
    private String fileType;

    /**
     * 文件后缀
     */
    private String suffix;

}