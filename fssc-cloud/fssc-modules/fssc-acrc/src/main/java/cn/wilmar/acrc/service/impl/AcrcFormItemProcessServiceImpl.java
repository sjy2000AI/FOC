package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcFormItemProcess;
import cn.wilmar.acrc.mapper.AcrcFormItemProcessMapper;
import cn.wilmar.acrc.service.IAcrcFormItemProcessService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author yangmingrui
 * @description 针对表【acrc_form_item_process(对账平台-行项目流程信息)】的数据库操作Service实现
 * @createDate 2023-12-29 13:08:50
 */
@Service
public class AcrcFormItemProcessServiceImpl extends ServiceImpl<AcrcFormItemProcessMapper, AcrcFormItemProcess>
        implements IAcrcFormItemProcessService {

    @Autowired
    private AcrcFormItemProcessMapper acrcFormItemProcessMapper;

    @Override
    @Slave
    public List<AcrcFormItemProcess> getItemProcess(AcrcFormItemProcess filter) {
        //对账批次号
        String batchNo = filter.getBatchNo();
        //流程类型
        String procType = filter.getProcType();
        //行项目ID
        Long itemId = filter.getItemId();
        //单据号
        String businessId = filter.getBusinessId();
        //数据标识：S-我司数据；M-客户数据；
        String dataCatg = filter.getDataCatg();
        return acrcFormItemProcessMapper.selectList(
                new LambdaQueryWrapper<AcrcFormItemProcess>()
                        .eq(StringUtils.isNotEmpty(batchNo), AcrcFormItemProcess::getBatchNo, batchNo)
                        .eq(StringUtils.isNotEmpty(procType), AcrcFormItemProcess::getProcType, procType)
                        .eq(ObjectUtil.isNotEmpty(itemId), AcrcFormItemProcess::getItemId, itemId)
                        .eq(StringUtils.isNotEmpty(businessId), AcrcFormItemProcess::getBusinessId, businessId)
                        .eq(StringUtils.isNotEmpty(dataCatg), AcrcFormItemProcess::getDataCatg, dataCatg)
        );
    }

    @Override
    public List<AcrcFormItemProcess> getItemProcessFromMaster(AcrcFormItemProcess filter) {
        //对账批次号
        String batchNo = filter.getBatchNo();
        //流程类型
        String procType = filter.getProcType();
        //行项目ID
        Long itemId = filter.getItemId();
        //单据号
        String businessId = filter.getBusinessId();
        //数据标识：S-我司数据；M-客户数据；
        String dataCatg = filter.getDataCatg();
        return acrcFormItemProcessMapper.selectList(
                new LambdaQueryWrapper<AcrcFormItemProcess>()
                        .eq(StringUtils.isNotEmpty(batchNo), AcrcFormItemProcess::getBatchNo, batchNo)
                        .eq(StringUtils.isNotEmpty(procType), AcrcFormItemProcess::getProcType, procType)
                        .eq(ObjectUtil.isNotEmpty(itemId), AcrcFormItemProcess::getItemId, itemId)
                        .eq(StringUtils.isNotEmpty(businessId), AcrcFormItemProcess::getBusinessId, businessId)
                        .eq(StringUtils.isNotEmpty(dataCatg), AcrcFormItemProcess::getDataCatg, dataCatg)
        );
    }

    @Override
    @Slave
    public List<AcrcFormItemProcess> getItemProcByList(List<String> batchNoList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(batchNoList, 1000);
        LambdaQueryWrapper<AcrcFormItemProcess> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o -> partitionList.forEach(sublist -> o.or().in(AcrcFormItemProcess::getBatchNo, sublist)));
        // 查询结果
        return acrcFormItemProcessMapper.selectList(qw);
    }

    @Override
    public Map<String, String> initItemProcMap(String batchNo) {
        Map<String, String> itemMap = new HashMap<>();
        AcrcFormItemProcess filter = new AcrcFormItemProcess();
        filter.setBatchNo(batchNo);
        List<AcrcFormItemProcess> itemList = getItemProcess(filter);
        if(CollUtil.isNotEmpty(itemList)){
            itemList.forEach(bean -> {
                String businessId = bean.getBusinessId();
                Long itemId = bean.getItemId();
                String dataCatg = bean.getDataCatg();
                String key = dataCatg + "&" + itemId;
                itemMap.put(key, businessId);
            });
        }
        return itemMap;
    }

    @Override
    public int delteItemProc(String batchNo, String businessId) {
        return acrcFormItemProcessMapper.delete(
                new LambdaQueryWrapper<AcrcFormItemProcess>()
                        .eq(StringUtils.isNotEmpty(batchNo), AcrcFormItemProcess::getBatchNo, batchNo)
                        .eq(StringUtils.isNotEmpty(businessId), AcrcFormItemProcess::getBusinessId, businessId));
    }

    @Override
    public int coverItemProcData(List<AcrcFormItemProcess> list) {
        return acrcFormItemProcessMapper.coverItemProcData(list);
    }
}




