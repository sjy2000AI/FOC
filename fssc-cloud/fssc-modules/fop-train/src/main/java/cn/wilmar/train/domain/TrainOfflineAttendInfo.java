package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

import java.math.BigDecimal;

/**
 * 培训评估统计信息对象 train_offline_attend_info
 * 
 * @author shijunyi
 * @date 2026-03-30
 */
@Data
@TableName("train_offline_attend_info")
public class TrainOfflineAttendInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 序号 */
    private String id;

    /** 关联场次 */
    private String relatedId;

    /** 评估维度 */
    @Excel(name = "评估维度")
    private String evaDimension;

    /** 评估细项 */
    @Excel(name = "评估细项")
    private String evaTitle;

    /** 权重 */
    @Excel(name = "权重")
    private BigDecimal aveQuality;

    /** 平均分 */
    @Excel(name = "平均分")
    private BigDecimal aveScore;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;

}
