package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

/**
 * 1.0卖场清单对象 work_market_list
 * 
 * @author shijunyi
 * @date 2024-10-15
 */
@Data
public class MarketList extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 客户名称 */
    @Excel(name = "客户名称")
    private String payee;

    /** 客户代码 */
    @Excel(name = "客户代码")
    private String payeeCode;

    /** 是否删除 */
    @TableLogic
    private String isDeleted;

    /** 乐观锁版本号 */
    @Version
    private Long version;



}
