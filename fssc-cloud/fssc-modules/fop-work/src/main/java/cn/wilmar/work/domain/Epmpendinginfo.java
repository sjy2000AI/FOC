package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

/**
 * 审核二级菜单附件上传
 *
 * @author ruoyi
 */
@Data
public class Epmpendinginfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    private String documentNumber;

    private int pushTimes;

    private String  url;

    @TableLogic
    private Integer isDeleted;

    @Version
    private String version;
}
