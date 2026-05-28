package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcFormBatchHead;
import cn.wilmar.acrc.domain.vo.BaseBatchVO;
import cn.wilmar.acrc.mapper.AcrcFormBatchHeadMapper;
import cn.wilmar.acrc.service.IAcrcFormBatchHeadService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【acrc_form_batch_head(对账平台-抬头表)】的数据库操作Service实现
 * @createDate 2024-01-03 16:40:18
 */
@Service
public class AcrcFormBatchHeadServiceImpl extends ServiceImpl<AcrcFormBatchHeadMapper, AcrcFormBatchHead>
        implements IAcrcFormBatchHeadService {

    @Autowired
    private AcrcFormBatchHeadMapper acrcFormBatchHeadMapper;

    @Override
    @Slave
    public AcrcFormBatchHead queryFormBatchHead(String batchNo) {
        return acrcFormBatchHeadMapper.selectOne(
                new LambdaQueryWrapper<AcrcFormBatchHead>()
                        //对账批次号
                        .eq(AcrcFormBatchHead::getBatchNo, batchNo)
        );
    }

    @Override
    public AcrcFormBatchHead queryFormBatchHeadFromMaster(String batchNo) {
        return acrcFormBatchHeadMapper.selectOne(
                new LambdaQueryWrapper<AcrcFormBatchHead>()
                        //对账批次号
                        .eq(AcrcFormBatchHead::getBatchNo, batchNo)
        );
    }

    @Override
    public int deleteBatchHeadByBatchNo(String batchNo) {
        return acrcFormBatchHeadMapper.delete(
                new LambdaQueryWrapper<AcrcFormBatchHead>()
                        //对账批次号
                        .eq(AcrcFormBatchHead::getBatchNo, batchNo)
        );
    }

    @Override
    @Slave
    public List<AcrcFormBatchHead> queryAcrcBatchHead(BaseBatchVO filter) {
        String salesOrg = filter.getSalesOrg();
        String cust = filter.getCust();
        String bu = filter.getBu();
        int isSubmit = filter.getIsSubmit();
        Date startDate = filter.getBatchDate();
        int isInvoice = filter.getIsInvoice();
        return acrcFormBatchHeadMapper.selectList(
                new LambdaQueryWrapper<AcrcFormBatchHead>()
                        .eq(StringUtils.isNotEmpty(salesOrg), AcrcFormBatchHead::getSalesOrg, salesOrg)
                        .eq(StringUtils.isNotEmpty(cust), AcrcFormBatchHead::getCust, cust)
                        .eq(StringUtils.isNotEmpty(bu), AcrcFormBatchHead::getBu, bu)
                        .eq(AcrcFormBatchHead::getIsSubmit, isSubmit)
                        .ge(ObjectUtil.isNotNull(startDate), AcrcFormBatchHead::getBatchDate, startDate)
                        .eq(AcrcFormBatchHead::getIsInvoice, isInvoice)
        );
    }

    @Override
    public int coverBatchHeadData(List<AcrcFormBatchHead> list) {
        return acrcFormBatchHeadMapper.coverBatchHeadData(list);
    }

    @Override
    public List<AcrcFormBatchHead> queryHeadByList(List<String> batchNoList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(batchNoList, 1000);
        LambdaQueryWrapper<AcrcFormBatchHead> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o -> partitionList.forEach(subList -> o.or().in(AcrcFormBatchHead::getBatchNo, subList)));
        // 查询结果
        return acrcFormBatchHeadMapper.selectList(qw);
    }

    @Override
    public List<AcrcFormBatchHead> querySapBySalesOrgBuCust(String salesOrg, String bu, String customer) {
        return acrcFormBatchHeadMapper.querySapBySalesOrgBuCust(salesOrg, bu, customer);
    }

    @Override
    public List<AcrcFormBatchHead> queryMarketBySalesOrgBuCust(String salesOrg, String bu, String customer) {
        return acrcFormBatchHeadMapper.queryMarketBySalesOrgBuCust(salesOrg, bu, customer);
    }
}




