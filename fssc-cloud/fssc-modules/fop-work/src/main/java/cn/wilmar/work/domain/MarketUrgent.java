package cn.wilmar.work.domain;

import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 按卖场加急流程清单对象 work_market_urgent
 * 
 * @author shijunyi
 * @date 2024-10-15
 */
@Data
public class MarketUrgent extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private String id;

    /** 流程编码 */
    @Excel(name = "流程编码")
    private String processType;

    /** 流程描述 */
    @Excel(name = "流程描述")
    private String peocessTypeDesc;

    /** 是否删除 */
    private String isDeleted;

    /** 乐观锁版本号 */
    private Long version;



}
