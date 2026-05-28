package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.ListUtil;
import cn.wilmar.acrc.api.domain.AcctFilterVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSapInvoiceHead;
import com.ruoyi.system.mapper.MdmSapInvoiceHeadMapper;
import com.ruoyi.system.service.IMdmSapInvoiceHeadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import static feign.Util.isNotBlank;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_invoice_head(订单(系统)发票抬头ZSGSD020)】的数据库操作Service实现
 * @createDate 2024-01-31 17:35:19
 */
@Service
public class MdmSapInvoiceHeadServiceImpl extends ServiceImpl<MdmSapInvoiceHeadMapper, MdmSapInvoiceHead>
        implements IMdmSapInvoiceHeadService {

    @Autowired
    MdmSapInvoiceHeadMapper mdmSapInvoiceHeadMapper;

    @Override
    public int saveOrUpdate(List<MdmSapInvoiceHead> list) {
        return mdmSapInvoiceHeadMapper.saveOrUpdate(list);
    }

    @Slave
    @Override
    public List<MdmSapInvoiceHead> getSapInvoiceHead(MdmSapInvoiceHead filter) {
        //销售组织
        String vkorg = filter.getVkorg();
        //系统发票号
        String vbeln = filter.getVbeln();
        //售达方
        String kunag = filter.getKunag();
        return mdmSapInvoiceHeadMapper.selectList(
                new LambdaQueryWrapper<MdmSapInvoiceHead>()
                        .eq(StringUtils.isNotEmpty(vkorg), MdmSapInvoiceHead::getVkorg, vkorg)
                        .eq(StringUtils.isNotEmpty(vbeln), MdmSapInvoiceHead::getVbeln, vbeln)
                        .eq(StringUtils.isNotEmpty(kunag), MdmSapInvoiceHead::getKunag, kunag)
        );
    }

    @Override
    public int delete(List<String> vbelnList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(vbelnList, 1000);
        LambdaQueryWrapper<MdmSapInvoiceHead> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o -> {
            for (List<String> sublist : partitionList) {
                o.or().in(MdmSapInvoiceHead::getVbeln, sublist);
            }
        });
        // 查询结果
        return mdmSapInvoiceHeadMapper.delete(qw);
    }

    @Slave
    @Override
    public List<MdmSapInvoiceHead> getSapInvoiceStatusByBolNo(List<String> bolNoList) {
        // SFAKN值为-1
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(bolNoList, 1000);
        return list(new LambdaQueryWrapper<MdmSapInvoiceHead>()
                .eq(MdmSapInvoiceHead::getSfakn, CommonConstants.NORMAL_INVOICE_XBLNR)
                .and(o -> {
                    for (List<String> sublist : partitionList) {
                        o.or().in(MdmSapInvoiceHead::getZuonr, sublist);
                    }
                }));
    }

    @Slave
    @Override
    public List<MdmSapInvoiceHead> getSapInvoiceHeadByInvoice(List<String> invoiceList) {
        return list(new LambdaQueryWrapper<MdmSapInvoiceHead>()
                .and(o -> ListUtil.partition(invoiceList, 1000)
                        .forEach(sublist -> o.or().in(MdmSapInvoiceHead::getVbeln, sublist))));
    }

    @Slave
    @Override
    public List<MdmSapInvoiceHead> getWriteOffIvHead(List<String> invoiceList) {
        return list(new LambdaQueryWrapper<MdmSapInvoiceHead>()
                .and(o -> ListUtil.partition(invoiceList, 1000)
                        .forEach(sublist -> o.or().in(MdmSapInvoiceHead::getSfakn, sublist))));
    }

    @Override
    public List<MdmSapInvoiceHead> queryUnAcctInvoice(AcctFilterVO filter) {
        return mdmSapInvoiceHeadMapper.queryUnAcctInvoice(filter);
    }

    @Slave
    @Override
    public List<MdmSapInvoiceHead> selectPageList(String vbeln) {
        LambdaQueryWrapper<MdmSapInvoiceHead> qw = new LambdaQueryWrapper<>();
        qw.eq(isNotBlank(vbeln), MdmSapInvoiceHead::getVbeln, vbeln);
        return mdmSapInvoiceHeadMapper.selectList(qw);
    }
}




