package com.ruoyi.system.api.domain.vo;

import com.ruoyi.common.core.domain.idoc.IdocBase;
import com.ruoyi.common.core.domain.idoc.IdocInfo;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: MULE推送的客户主数据结构
 * @date 2024/1/23 18:09
 */
@Data
public class MdmCustomerDataVO extends IdocBase implements Serializable {
    @Serial
    private static final long serialVersionUID = -2778382968233020740L;
    /**
     * idoc信息
     */
    private IdocInfo idocInfo;
    /**
     * 客户主数据信息
     */
    @Valid
    @NotEmpty(message = "客户主数据list不能为空！")
    private List<MdmCustomerBasicVO> customers;
}
