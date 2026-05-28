package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.api.domain.AcrcFormBatchHead;
import cn.wilmar.acrc.domain.AcrcFormTaxBillingInfo;
import cn.wilmar.acrc.domain.SapInvoiceStatusResponseDetail;
import cn.wilmar.acrc.domain.vo.TaxBillingInfoVo;
import cn.wilmar.acrc.mapper.AcrcFormTaxBillingInfoMapper;
import cn.wilmar.acrc.service.IAcrcFormTaxBillingInfoService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【acrc_form_tax_billing_info(金税开票信息)】的数据库操作Service实现
 * @createDate 2024-11-05 10:08:37
 */
@Slf4j
@Service
public class AcrcFormTaxBillingInfoServiceImpl extends ServiceImpl<AcrcFormTaxBillingInfoMapper, AcrcFormTaxBillingInfo>
        implements IAcrcFormTaxBillingInfoService {

    private final AcrcFormTaxBillingInfoMapper taxBillingInfoMapper;

    @Autowired
    public AcrcFormTaxBillingInfoServiceImpl(AcrcFormTaxBillingInfoMapper taxBillingInfoMapper) {
        this.taxBillingInfoMapper = taxBillingInfoMapper;
    }

    @Override
    public List<AcrcFormTaxBillingInfo> queryTaxBillingInfo(List<String> vatNumList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(vatNumList, 1000);
        LambdaQueryWrapper<AcrcFormTaxBillingInfo> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o -> partitionList.forEach(sublist -> o.or().in(AcrcFormTaxBillingInfo::getVatnum, sublist)));
        // 查询结果
        return taxBillingInfoMapper.selectList(qw);
    }

    @Override
    public boolean saveBillingInfo(TaxBillingInfoVo taxBillingInfoVo) {
        log.info("saveBillingInfo 数据： {}", JSONUtil.toJsonStr(taxBillingInfoVo));
        AcrcFormBatchHead batchHead = taxBillingInfoVo.getBatchHead();
        List<SapInvoiceStatusResponseDetail> statusList = taxBillingInfoVo.getStatusList();
        if (CollUtil.isNotEmpty(statusList)) {
            List<SapInvoiceStatusResponseDetail> rsList = statusList.stream().filter(
                    obj -> StringUtils.isNotEmpty(obj.getVatNum())).toList();
            if (CollUtil.isNotEmpty(rsList)) {
                List<AcrcFormTaxBillingInfo> list = new ArrayList<>();
                for (SapInvoiceStatusResponseDetail status : rsList) {
                    AcrcFormTaxBillingInfo bean = new AcrcFormTaxBillingInfo();
                    bean.setBatchNo(batchHead.getBatchNo());
                    bean.setVkorg(batchHead.getSalesOrg());
                    bean.setVtext(batchHead.getSalesOrgTxt());
                    bean.setZno(status.getZno());
                    bean.setZposnr(status.getZposnr());
                    bean.setVbelnfp(status.getVbelnfp());
                    bean.setPosnr(status.getPosnr());
                    bean.setVatnum(status.getVatNum());
                    bean.setBtype(status.getBtype());
                    bean.setZno1(status.getZno1());
                    bean.setZno2(status.getZno2());
                    bean.setZivdate(status.getZivDate());
                    bean.setSapbtype(status.getSapbtype());
                    bean.setBstatus(status.getBStatus());
                    bean.setVatsta(status.getVatsta());
                    bean.setVatnetwr(NumberUtil.toBigDecimal(status.getVatnetwr()));
                    bean.setYmwsbp(NumberUtil.toBigDecimal(status.getYmwsbp()));
                    bean.setVatco(status.getVatco());
                    bean.setVatsfhc(status.getVatSfhc());
                    bean.setKunag(batchHead.getCust());
                    bean.setName1(batchHead.getCustTxt());
                    bean.setYline(status.getYline());
                    bean.setZbukrs(batchHead.getCpyToSo());
                    bean.setDocNo(status.getDocNo());
                    list.add(bean);
                }
                log.info("saveBillingInfo 最终保存数据： {}", JSONUtil.toJsonStr(list));
                int rs = taxBillingInfoMapper.coverData(list);
                return rs > 0;
            }
        }
        return true;
    }
}




