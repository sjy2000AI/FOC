package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSapDelvoItem;
import com.ruoyi.system.api.domain.MdmSapInvoiceItem;
import com.ruoyi.system.mapper.MdmSapInvoiceItemMapper;
import com.ruoyi.system.service.IMdmSapInvoiceItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_invoice_item(订单(系统)发票明细ZSGSD021)】的数据库操作Service实现
 * @createDate 2024-01-31 17:35:19
 */
@Service
public class MdmSapInvoiceItemServiceImpl extends ServiceImpl<MdmSapInvoiceItemMapper, MdmSapInvoiceItem>
        implements IMdmSapInvoiceItemService {

    @Autowired
    MdmSapInvoiceItemMapper mdmSapInvoiceItemMapper;

    @Override
    public int saveOrUpdate(List<MdmSapInvoiceItem> list) {
        return mdmSapInvoiceItemMapper.saveOrUpdate(list);
    }

    @Slave
    @Override
    public List<MdmSapInvoiceItem> getSapInvoiceItem(MdmSapInvoiceItem filter) {
        //系统发票
        String invoice = filter.getInvoice();
        //发票行项目
        String posnr = filter.getPosnr();
        return mdmSapInvoiceItemMapper.selectList(
                new LambdaQueryWrapper<MdmSapInvoiceItem>()
                        .eq(StringUtils.isNotEmpty(invoice), MdmSapInvoiceItem::getInvoice, invoice)
                        .eq(StringUtils.isNotEmpty(posnr), MdmSapInvoiceItem::getPosnr, posnr)
        );
    }

    @Override
    public int delete(List<String> invoiceList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(invoiceList, 1000);
        LambdaQueryWrapper<MdmSapInvoiceItem> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o -> {
            for (List<String> sublist : partitionList) {
                o.or().in(MdmSapInvoiceItem::getInvoice, sublist);
            }
        });
        // 查询结果
        return mdmSapInvoiceItemMapper.delete(qw);
    }

    @Override
    public List<MdmSapInvoiceItem> selectByVbelnList(List<String> invoiceList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(invoiceList, 1000);
        LambdaQueryWrapper<MdmSapInvoiceItem> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o -> {
            for (List<String> sublist : partitionList) {
                o.or().in(MdmSapInvoiceItem::getInvoice, sublist);
            }
        });
        // 查询结果
        return mdmSapInvoiceItemMapper.selectList(qw);
    }

    @Slave
    @Override
    public List<MdmSapInvoiceItem> getInvoiceItemByDelvo(List<MdmSapDelvoItem> delvoList) {
        // 如果delvoList为空或没有元素，则直接返回空列表
        if (CollUtil.isEmpty(delvoList)) {
            return Collections.emptyList();
        }

        // 将查询列表拆分成多个分区   in表达式超出1000限制 将查询list拆分后用or连接
        List<List<MdmSapDelvoItem>> partitionList = ListUtil.partition(delvoList, 1000);

        LambdaQueryWrapper<MdmSapInvoiceItem> qw = new LambdaQueryWrapper<>();
        qw.and(wrapper -> partitionList.forEach(list -> list.forEach(item -> wrapper.or().eq(MdmSapInvoiceItem::getVgbel, item.getCharg())
                .eq(MdmSapInvoiceItem::getVgpos, item.getPosnr()))));

        return mdmSapInvoiceItemMapper.selectList(qw);
    }

    @Override
    public List<MdmSapInvoiceItem> batchQuery(List<MdmSapInvoiceItem> list) {
        return mdmSapInvoiceItemMapper.batchQuery(list);
    }

    @Slave
    @Override
    public List<MdmSapInvoiceItem> selectByInvoice(String invoice) {
        if (StringUtils.isEmpty(invoice)) {
            throw new IllegalArgumentException("发票号不能为空");
        }

        LambdaQueryWrapper<MdmSapInvoiceItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MdmSapInvoiceItem::getInvoice, invoice);
        return mdmSapInvoiceItemMapper.selectList(wrapper);
    }
}




