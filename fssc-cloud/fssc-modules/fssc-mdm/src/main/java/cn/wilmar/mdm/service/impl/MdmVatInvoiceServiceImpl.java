package cn.wilmar.mdm.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.mdm.domain.SapVatInvoiceIdoc;
import cn.wilmar.mdm.mapper.MdmVatInvoiceItemMapper;
import cn.wilmar.mdm.mapper.MdmVatInvoiceSubItemMapper;
import cn.wilmar.mdm.mapper.MdmVatInvoiceSummaryMapper;
import cn.wilmar.mdm.service.IMdmVatInvoiceService;
import com.ruoyi.system.api.domain.MdmVatInvoiceItem;
import com.ruoyi.system.api.domain.MdmVatInvoiceSubItem;
import com.ruoyi.system.api.domain.MdmVatInvoiceSummary;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.mdm.service.impl
 * @ClassName: MdmVatInvoiceServiceImpl
 * @Description: SAP金税发票VAT服务实现类
 * @version: V1.0
 */
@Service
@Slf4j
public class MdmVatInvoiceServiceImpl implements IMdmVatInvoiceService {

    @Autowired
    private MdmVatInvoiceItemMapper vatInvoiceItemMapper;

    @Autowired
    private MdmVatInvoiceSubItemMapper vatInvoiceSubItemMapper;

    @Autowired
    private MdmVatInvoiceSummaryMapper vatInvoiceSummaryMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean receiveVatInvoiceData(List<SapVatInvoiceIdoc> list) throws Exception {
        try {
            if (CollUtil.isEmpty(list)) {
                return true;
            }
            List<MdmVatInvoiceItem> itemList = new ArrayList<>();
            List<MdmVatInvoiceSubItem> subItemList = new ArrayList<>();
            List<MdmVatInvoiceSummary> summaryList = new ArrayList<>();

            // 展开vatItem
            for (SapVatInvoiceIdoc idoc : list) {
                List<MdmVatInvoiceItem> vatItems = idoc.getVatItem();
                if (CollUtil.isNotEmpty(vatItems)) {
                    for (MdmVatInvoiceItem item : vatItems) {
                        itemList.add(item);
                        // 展开vatSubItem
                        List<MdmVatInvoiceSubItem> subItems = item.getVatSubItem();
                        if (CollUtil.isNotEmpty(subItems)) {
                            subItems.forEach(sub -> {
                                sub.setVatnum(item.getVatnum());
                                sub.setZposnr(item.getZposnr());
                            });
                            subItemList.addAll(subItems);
                        }
                        // 展开vatSummary
                        List<MdmVatInvoiceSummary> summaries = item.getVatSummary();
                        if (CollUtil.isNotEmpty(summaries)) {
                            summaries.forEach(summary -> {
                                summary.setVatnum(item.getVatnum());
                                summary.setZposnr(item.getZposnr());
                            });
                            summaryList.addAll(summaries);
                        }
                    }
                }
            }

            if (CollUtil.isEmpty(itemList)) {
                return true;
            }

            // 先删除同vatnum的旧数据，保证数据一致性
            List<String> vatnumList = itemList.stream()
                    .map(MdmVatInvoiceItem::getVatnum)
                    .distinct()
                    .collect(Collectors.toList());

            vatInvoiceItemMapper.deleteByVatnumList(vatnumList);
            vatInvoiceSubItemMapper.deleteByVatnumList(vatnumList);
            vatInvoiceSummaryMapper.deleteByVatnumList(vatnumList);

            // 批量插入
            vatInvoiceItemMapper.saveOrUpdate(itemList);
            if (CollUtil.isNotEmpty(subItemList)) {
                vatInvoiceSubItemMapper.saveOrUpdate(subItemList);
            }
            if (CollUtil.isNotEmpty(summaryList)) {
                vatInvoiceSummaryMapper.saveOrUpdate(summaryList);
            }
            return true;
        } catch (Exception e) {
            log.error("保存SAP金税发票VAT数据失败：{}", e.getMessage(), e);
            throw e;
        }
    }
}
