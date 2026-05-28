package cn.wilmar.work.domain;

import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * epm传送合同对象 work_epmpending_contract_info
 * 
 * @author lujunda
 * @date 2025-01-24
 */
@Data
public class EpmpendingContractInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private String id;

    /** 单据号 */
    @Excel(name = "单据号")
    private String documentNumber;

    /** $column.columnComment */
    @Excel(name = "${comment}", readConverterExp = "$column.readConverterExp()")
    private Long pushTimes;

    /** 合同号 */
    @Excel(name = "合同号")
    private String originContractCode;

    /** url */
    @Excel(name = "url")
    private String originContractUrl;

    /** 是否删除 */
    @TableLogic
    private String isDeleted;

    /** 乐观锁版本号 */
    private Long version;



}
