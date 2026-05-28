package cn.wilmar.system.domain;

import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 个人公告对象 sys_user_notice
 * 
 * @author lujunda
 * @date 2026-04-14
 */
@Data
public class SysUserNotice extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 员工编号 */
    @Excel(name = "员工编号")
    private String userCode;

    /** 公告ID */
    @Excel(name = "公告ID")
    private String noticeId;

    /** 是否已读 1表示已读 0表示未读 */
    @Excel(name = "是否已读 1表示已读 0表示未读")
    private String isRead;

    /** 乐观锁版本号 */
    @Version
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    @TableLogic
    private String isDeleted;



}
