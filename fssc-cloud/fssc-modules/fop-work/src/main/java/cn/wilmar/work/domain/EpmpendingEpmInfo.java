package cn.wilmar.work.domain;

import cn.hutool.core.date.DateTime;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.util.Date;

/**
 * 审核二级菜单附件上传
 *
 * @author ruoyi
 */
@Data
public class EpmpendingEpmInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    private String documentNumber;

    private Integer pushTimes;

    private String  originAttachmentUrl;

    private String  originAttachmentName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date originAttachmentCreateAt;

    private String  originAttachmentCreateBy;

    private String  originAttachmentCreateByTxt;

    @TableLogic
    private Integer isDeleted;

    @Version
    private String version;
}
