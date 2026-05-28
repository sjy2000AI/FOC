package cn.wilmar.system.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;
import lombok.Getter;

/**
 * 个人电子档案对象 sys_user_info
 * 
 * @author shijunyi
 * @date 2024-06-17
 */
@Data
@TableName("sys_user_info")
public class SysUserInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private String id;

    /** $column.columnComment */
    @Getter
    private Long userId;

    /** $column.columnComment */
    private String userName;

    /** $column.columnComment */
    @Excel(name = "文件类型")
    private String type;

    /** $column.columnComment */
    @Excel(name = "文件路径")
    private String url;

    /** 是否删除 */
    @TableLogic
    private String isDeleted;

    /** 时间排序 */
    @TableField(exist = false)
    private String createtimeSort;

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
