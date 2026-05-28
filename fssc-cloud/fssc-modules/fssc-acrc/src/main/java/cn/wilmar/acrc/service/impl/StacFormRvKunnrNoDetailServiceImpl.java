package cn.wilmar.acrc.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.domain.StacFormRvDetail;
import cn.wilmar.acrc.domain.StacFormRvKunnrNoDetail;
import cn.wilmar.acrc.domain.dto.StacRvMergeFilter;
import cn.wilmar.acrc.mapper.StacFormRvKunnrNoDetailMapper;
import cn.wilmar.acrc.service.IStacFormRvKunnrNoDetailService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
* @author guofeng5
* @description 针对表【stac_form_rv_kunnr_no_detail(SAP推送的RV单信息-客户无明细)】的数据库操作Service实现
* @createDate 2024-05-14 20:32:47
*/
@Service
public class StacFormRvKunnrNoDetailServiceImpl extends ServiceImpl<StacFormRvKunnrNoDetailMapper, StacFormRvKunnrNoDetail>
    implements IStacFormRvKunnrNoDetailService {
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveNoDetailData(List<StacFormRvDetail> rvDetailList) {
        if(CollUtil.isEmpty(rvDetailList)){
            //rvDetailList为空，则不处理
            return;
        }
        //按银行流水号分组，统计每个银行流水号出现的次数
        Map<String, Long> countsMap = rvDetailList.stream()
                .collect(Collectors.groupingBy(StacFormRvDetail::getBankrefid, Collectors.counting()));
        List<String> bankrefidList = new ArrayList<>();
        //获取只出现1次的银行流水号
        countsMap.forEach((k,v)->{
            if(v == 1){
                bankrefidList.add(k);
            }
        });
        //过滤出客户无明细的数据，且只有一个RV单的银行流水
        List<StacFormRvDetail> list1 = rvDetailList.stream()
                .filter(item -> AcrcRuleConstant.ACRC_INFO_SOURCE_NO_DETAIL.equals(item.getInforSources()) &&
                        bankrefidList.contains(item.getBankrefid())).toList();
        if(CollUtil.isEmpty(list1)){
            //如不包含客户无明细，则不处理
            return;
        }

        List<StacFormRvKunnrNoDetail> kunnrNoDetailList = list1.stream().map(item ->
                BeanUtil.copyProperties(item, StacFormRvKunnrNoDetail.class)
        ).toList();
        super.remove(new LambdaUpdateWrapper<StacFormRvKunnrNoDetail>().eq(StacFormRvKunnrNoDetail::getCreateTime, DateUtil.offsetDay(DateUtil.date(), -30)));
        super.saveBatch(kunnrNoDetailList);
    }

    @Slave
    @Override
    public List<StacFormRvDetail> queryNoDetailData(StacRvMergeFilter filter, List<StacFormRvDetail> inProcRvInfo) {
        List<String> bankrefidList = new ArrayList<>();
        if(CollUtil.isNotEmpty(inProcRvInfo)){
            bankrefidList.addAll(inProcRvInfo.stream().map(StacFormRvDetail::getBankrefid).toList());
        }
        bankrefidList.add(filter.getBankrefid());
        List<StacFormRvKunnrNoDetail> list = super.list(new LambdaQueryWrapper<StacFormRvKunnrNoDetail>()
                .eq(StacFormRvKunnrNoDetail::getVkorg, filter.getVkorg())
                .eq(StacFormRvKunnrNoDetail::getKunnr, filter.getKunnr())
                .eq(StacFormRvKunnrNoDetail::getKkber, filter.getKkber())
                .eq(StringUtils.isNotEmpty(filter.getInforSources()), StacFormRvKunnrNoDetail::getInforSources, filter.getInforSources())
                .notIn(StacFormRvKunnrNoDetail::getBankrefid, bankrefidList));
        if(CollUtil.isEmpty(list)){
            return null;
        }
        return list.stream().map(item -> BeanUtil.copyProperties(item, StacFormRvDetail.class)).toList();
    }
}




