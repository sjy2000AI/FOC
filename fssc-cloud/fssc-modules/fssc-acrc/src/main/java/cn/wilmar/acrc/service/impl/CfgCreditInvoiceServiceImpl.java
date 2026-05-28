package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.constant.CreditInvoiceConstant;
import cn.wilmar.acrc.domain.dto.DicDataDto;
import cn.wilmar.acrc.service.ICfgCreditInvoiceService;
import cn.wilmar.acrc.util.DictUtil;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.RemoteSapDivisionService;
import com.ruoyi.system.api.domain.MdmSapDivision;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service.impl
 * @ClassName: CfgCreditInvoiceServiceImpl
 * @Description: 红字发票配置表服务接口实现类
 * @Author: yangmingrui
 * @CreateAt: 2025-11-07 13:23
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-11-07 13:23
 * @Comments: 红字发票配置表服务接口实现类
 * @version: V1.0
 */
@Service
@Slf4j
public class CfgCreditInvoiceServiceImpl implements ICfgCreditInvoiceService {

    private final RemoteSapDivisionService sapDivisionService;

    @Autowired
    public CfgCreditInvoiceServiceImpl(RemoteSapDivisionService sapDivisionService) {
        this.sapDivisionService = sapDivisionService;
    }


    @Override
    public Map<String, List<DicDataDto>> pageInitData() {
        Map<String, List<DicDataDto>> output = new HashMap<>();
        //分摊预留、发票时间选择范围，物料选择范围
        output = DictUtil.getDicData(
                CreditInvoiceConstant.DICT_ALLOCATION_REVERSE,
                CreditInvoiceConstant.DICT_INVOICE_TIME_RANGE,
                CreditInvoiceConstant.DICT_MRTL_RANGE);

        // 产线
        R<List<MdmSapDivision>> result = sapDivisionService.getAll(SecurityConstants.INNER);
        if(HttpStatus.SUCCESS == result.getCode() && CollUtil.isNotEmpty(result.getData())){
            List<MdmSapDivision> list = result.getData();
            if(CollUtil.isNotEmpty(list)){
                List<DicDataDto> prodLinelist = list.stream()
                        .map(obj -> new DicDataDto(obj.getId(), obj.getVtext(), obj.getSpart()))
                        .collect(Collectors.toList());
                output.put(StringUtils.toCamelCase(CreditInvoiceConstant.DICT_PRODUCTION_LINE), prodLinelist);
            }
        }

        return output;
    }
}
