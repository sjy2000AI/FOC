package cn.wilmar.acrc.domain;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.ruoyi.common.core.config.jackson.SapDateTypeDeserializer;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain
 * @ClassName: StacSettlementVatResponseDetail
 * @Description: 回款发票更新金税信息接口返回结果明细
 * @Author: yangmingrui
 * @CreateAt: 2024-12-02 10:47
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-12-02 10:47
 * @Comments: 回款发票更新金税信息接口返回结果明细
 * @version: V1.0
 */
@Data
public class StacSettlementVatResponseDetail implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 全电VAT号码
     */
    @Alias("VATNUM")
    private String vatNum;

    /**
     * 开具增值税发票日期
     */
    @Alias("ZIVDATE")
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    private Date zivDate;

    /**
     * 含税金额
     */
    @Alias("NETWRX")
    private BigDecimal netwrx;

    /**
     * 销售组织
     */
    @Alias("VKORG")
    private String vkorg;

    /**
     * 售达方
     */
    @Alias("KUNAG")
    private String kunag;

    /**
     * 结算单号
     */
    @Alias("DOC_NO")
    private String docNo;
}
