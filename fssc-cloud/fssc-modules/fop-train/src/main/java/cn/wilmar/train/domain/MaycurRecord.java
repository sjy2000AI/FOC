package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 每刻日志对象 maycur_record
 * 
 * @author shijunyi
 * @date 2024-12-11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("maycur_record")
public class MaycurRecord
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /** 获取app */
    private String appcodes;

    /**获取取数类型*/
    private String type;

    /** 请求开始时间 */
    private String startTime;

    /** 请求结束时间 */
    private String endTime;

    /** 插入总量 */
    private String total;

    /** 插入总量 */
    private String totalFinal;

    private String createBy;

    private String createTime;

    /** 是否删除 */
    @TableLogic
    private String isDeleted;

}
