package cn.wilmar.work.domain;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;

/**
 * 接口json日志记录对象 work_json_log
 * 
 * @author kongjie
 * @date 2024-04-11
 */
@TableName("work_json_log_s3")
@Data
public class JsonLog extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 单据号 */
    @Excel(name = "单据号")
    private String documentNumber;

    @Excel(name = "推送轮次")
    private String pushTimes;

    /** json类别 */
    @Excel(name = "json类别")
    private String jsonType;

    @Excel(name = "json类别Desc")
    @TableField(exist = false)
    private String jsonTypeDesc;

    /** 收到的json文本 */
    @Excel(name = "收到的json文本")
    private String jsonInText;

    @TableField(exist = false)
    private JSONObject jsonIn;

    /** 发出的json文本 */
    @Excel(name = "发出的json文本")
    private String jsonOutText;

    @TableField(exist = false)
    private JSONObject jsonOut;

    @Excel(name = "结果报文")
    private String jsonResultText;

    @Excel(name = "是否成功")
    private Boolean isSuccess;

    /** 乐观锁版本号 */
    @Version
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    @TableLogic
    private String isDeleted;

}
