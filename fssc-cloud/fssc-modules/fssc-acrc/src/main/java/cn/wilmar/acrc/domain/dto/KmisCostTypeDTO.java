package cn.wilmar.acrc.domain.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: EPM2.0返回的费用投入类型
 * @date 2025/8/18 10:59
 */
@Data
public class KmisCostTypeDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String year;
    private String bigClass;
    private String bigClassTxt;
    private String middleClass;
    private String middleClassTxt;
    private String littleClass;
    private String littleClassTxt;
    private BigDecimal rootInvestTypeId;
}
