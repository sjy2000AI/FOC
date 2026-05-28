package cn.wilmar.voucher.dto;

import cn.wilmar.voucher.domain.VoucherFieldRule;
import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class VoucherFieldRuleQueryResult {
    /**
     * 模板名称
     */
    private String templateName;
    /**
     * 分录区行号
     */
    private Integer pos;
    /**
     * 分录区名称
     */
    private String entryAreaName;
    /**
     * 借贷方向(1:借方；2:贷方)
     */
    private String entryAreaType;
    /**
     * 分录行描述
     */
    private String entryAreaDesc;
    /**
     * 凭证抬头字段规则
     */
    private List<VoucherFieldRule> headVoucherFieldRuleList;
    /**
     * 凭证行项目字段规则
     */
    private List<VoucherFieldRule> detailVoucherFieldRuleList;
}
