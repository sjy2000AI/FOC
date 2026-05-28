package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.util.Date;

@Data
@TableName("train_oa_record_turnover")
public class TrainOaRecordTurnover extends BaseEntity {
    /** 序号 */
    private String id;

    @Excel(name = "修改数据id")
    private String recordId;

    @Excel(name = "修改字段")
    private String changeType;

    @Excel(name = "修改字段名")
    private String changeName;

    @Excel(name = "修改前的值")
    private String oldValue;

    @Excel(name = "修改后的值")
    private String newValue;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "修改时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @TableField(exist = false)
    private String createTimeSort;

    private String createBy;

    @Excel(name = "修改人")
    private String createName;

    @TableLogic
    private Integer isDeleted;

}
