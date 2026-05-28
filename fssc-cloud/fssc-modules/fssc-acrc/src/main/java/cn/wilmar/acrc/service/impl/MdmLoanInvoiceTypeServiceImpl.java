package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.constant.SpreadConstant;
import cn.wilmar.acrc.domain.MdmLoanInvoiceType;
import cn.wilmar.acrc.mapper.MdmLoanInvoiceTypeMapper;
import cn.wilmar.acrc.service.IMdmLoanInvoiceTypeService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.stereotype.Service;

import javax.validation.constraints.NotNull;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.groupingBy;

/**
 * @author xinpu
 * @description 针对表【mdm_loan_invoice_type(CCP借贷项可开票类型)】的数据库操作Service实现
 * @createDate 2024-02-19 14:59:13
 */
@Service
public class MdmLoanInvoiceTypeServiceImpl extends ServiceImpl<MdmLoanInvoiceTypeMapper, MdmLoanInvoiceType>
        implements IMdmLoanInvoiceTypeService {
    @Override
    @Slave
    public Map<String, List<String>> getMdmLoanInvoiceTypeList(@NotNull(message = "销售组织不能为空") String vkorg) {
        String subVkorg = vkorg.substring(0, 2);
        String loan60 = subVkorg + SpreadConstant.LOAN_60;
        String loan61 = subVkorg + SpreadConstant.LOAN_61;
        List<MdmLoanInvoiceType> types = super.list(new LambdaQueryWrapper<MdmLoanInvoiceType>()
                .eq(MdmLoanInvoiceType::getAuarn, loan60)
                .or().eq(MdmLoanInvoiceType::getAuarn, loan61)
        );
        if (CollUtil.isEmpty(types)) {
            // 查询结果为空时，返回空Map
            return Collections.emptyMap();
        }
        return types.stream().collect(groupingBy(MdmLoanInvoiceType::getAuarn, Collectors.mapping(MdmLoanInvoiceType::getFkarv, Collectors.toList())));
    }
}




