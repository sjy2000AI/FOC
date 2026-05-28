package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

/**
 * 线下培训附件表 train_offline_issue_info
 *
 * @author ruoyi
 */
@Data
@TableName("train_offline_issue_info")
public class TrainOfflineIssueInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long id;

    private String offlineId;

    private String  url;

    @TableLogic
    private Integer isDeleted;

}
