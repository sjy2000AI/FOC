package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

/**
 * 考勤附件表 train_oa_check_info
 *
 * @author ruoyi
 */
@Data
@TableName("train_oa_check_info")
public class TrainOaCheckInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    private String subId;

    private String  url;

    @TableLogic
    private Integer isDeleted;

}
