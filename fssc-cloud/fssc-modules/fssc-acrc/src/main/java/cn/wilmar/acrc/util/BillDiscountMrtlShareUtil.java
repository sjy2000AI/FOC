package cn.wilmar.acrc.util;

import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcFormRuleBasis;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.DiscountConstant;
import cn.wilmar.acrc.domain.CfgBillDiscountMrtlShareHead;
import cn.wilmar.acrc.domain.dto.BillAutoMrtlDto;
import cn.wilmar.acrc.domain.dto.MrtlAllocDTO;
import com.ruoyi.common.core.exception.ServiceException;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.MessageFormat;

/**
 * @Description: 票折物料分摊配置工具类
 * @Author: xinpu
 * @Date: 2025-01-07 14:38
 * @Version: v1.0
 **/
public class BillDiscountMrtlShareUtil {

    public static void checkRuleBasisData(AcrcFormRuleBasis ruleBasis, String batchNo) {
        if (ObjectUtil.isNull(ruleBasis)) {
            throw new ServiceException(MessageFormat.format("对账批次{0}表头数据的销售组织，事业部，客户编码没有配置生效的客户对账规则，不能处理：票折分摊物料", batchNo));
        }

        if (ObjectUtil.isNull(ruleBasis.getHaveBillDiscount())) {
            throw new ServiceException(MessageFormat.format("对账批次{0}表头数据的销售组织，事业部，客户编码没有配置是否有票折费用，不能处理：票折分摊物料", batchNo));
        }

        if (ruleBasis.getHaveBillDiscount() == 0) {
            throw new ServiceException(MessageFormat.format("对账批次{0}没有配置是否有票折费用，不能处理：票折自动分摊物料", batchNo));
        }

        if (ObjectUtil.isNull(ruleBasis.getBillDiscountShare())) {
            throw new ServiceException(MessageFormat.format("对账批次{0}没有配置：票折费用分摊要求配置ID，不能处理：票折自动分摊物料", batchNo));
        }
    }
}