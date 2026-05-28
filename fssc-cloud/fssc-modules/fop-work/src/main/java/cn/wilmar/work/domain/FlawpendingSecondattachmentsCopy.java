package cn.wilmar.work.domain;

import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 审核岗二次实体对象 work_flawpending_secondattachments_copy
 * 
 * @author shijunyi
 * @date 2025-07-21
 */
@Data
public class FlawpendingSecondattachmentsCopy extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 流程编号 */
    @Excel(name = "流程编号")
    private String processNumber;

    /** 文档链接 */
    @Excel(name = "文档链接")
    private String url;

    /** 乐观锁版本号 */
    @Version
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    @TableLogic
    private String isDeleted;



}
