package cn.wilmar.work.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * foc上线企业附件对象 work_bussiness_info_foc
 * 
 * @author shijunyi
 * @date 2026-01-26
 */
@Data
public class WorkBussinessInfoFoc extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private String id;

    /** 单据号 */
    @Excel(name = "单据号")
    private String documentNumber;

    /** 附件url */
    @Excel(name = "附件url")
    private String originAttachmentUrl;

    /** 文件名 */
    @Excel(name = "文件名")
    private String originAttachmentName;

    /** 上传时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "上传时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date originAttachmentCreateAt;

    /** 上传人 */
    @Excel(name = "上传人")
    private String originAttachmentCreateBy;

    /** 上传人名称 */
    @Excel(name = "上传人名称")
    private String originAttachmentCreateByTxt;

    /** 是否删除 */
    @TableLogic
    private String isDeleted;

    /** 乐观锁版本号 */
    @Version
    private Long version;



}
