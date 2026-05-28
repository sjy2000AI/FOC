package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.wilmar.acrc.api.domain.AcrcFormMarketData;
import cn.wilmar.acrc.mapper.AcrcFormMarketDataMapper;
import cn.wilmar.acrc.service.IAcrcFormMarketDataService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【acrc_form_market_data(对账平台-客户数据)】的数据库操作Service实现
 * @createDate 2024-01-03 16:54:04
 */
@Service
public class AcrcFormMarketDataServiceImpl extends ServiceImpl<AcrcFormMarketDataMapper, AcrcFormMarketData>
        implements IAcrcFormMarketDataService {

    @Autowired
    private AcrcFormMarketDataMapper acrcFormMarketDataMapper;

    @Override
    @Slave
    public List<AcrcFormMarketData> queryFormMarketData(String batchNo, String sourceType) {
        return acrcFormMarketDataMapper.selectList(
                new LambdaQueryWrapper<AcrcFormMarketData>()
                        //对账批次号
                        .eq(AcrcFormMarketData::getBatchNo, batchNo)
                        //数据来源：U-未匹配；MD-已匹配
                        .eq(StringUtils.isNotEmpty(sourceType), AcrcFormMarketData::getSourceType, sourceType)
        );
    }

    @Override
    public List<AcrcFormMarketData> queryFormMarketDataFromMaster(String batchNo, String sourceType) {
        return acrcFormMarketDataMapper.selectList(
                new LambdaQueryWrapper<AcrcFormMarketData>()
                        //对账批次号
                        .eq(AcrcFormMarketData::getBatchNo, batchNo)
                        //数据来源：U-未匹配；MD-已匹配
                        .eq(StringUtils.isNotEmpty(sourceType), AcrcFormMarketData::getSourceType, sourceType)
        );
    }

    @Override
    public List<AcrcFormMarketData> getDataByGrpNoFromMaster(String batchNo, String sourceType, List<Integer> groupNoList) {
        List<AcrcFormMarketData> result =  acrcFormMarketDataMapper.selectList(
                new LambdaQueryWrapper<AcrcFormMarketData>()
                        //对账批次号
                        .eq(AcrcFormMarketData::getBatchNo, batchNo)
                        //数据来源：U-未匹配；MD-已匹配
                        .eq(StringUtils.isNotEmpty(sourceType), AcrcFormMarketData::getSourceType, sourceType)
        );

        if(CollUtil.isNotEmpty(result) && CollUtil.isNotEmpty(groupNoList)){
            return result.stream().filter(item -> groupNoList.contains(item.getGroupNo())).toList();
        }

        return result;
    }

    @Override
    public int deleteMarketDataByBatchNo(String batchNo) {
        return acrcFormMarketDataMapper.delete(
                new LambdaQueryWrapper<AcrcFormMarketData>()
                        //对账批次号
                        .eq(AcrcFormMarketData::getBatchNo, batchNo)
        );
    }

    @Override
    @Slave
    public List<AcrcFormMarketData> queryCustData(List<String> batchNoList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(batchNoList, 1000);
        LambdaQueryWrapper<AcrcFormMarketData> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o -> partitionList.forEach(sublist -> o.or().in(AcrcFormMarketData::getBatchNo, sublist)));
        // 查询结果
        return acrcFormMarketDataMapper.selectList(qw);
    }

    @Override
    public List<AcrcFormMarketData> queryCustDataByUuid(List<String> uuidList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(uuidList, 1000);
        LambdaQueryWrapper<AcrcFormMarketData> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o -> partitionList.forEach(sublist -> o.or().in(AcrcFormMarketData::getSlNo, sublist)));
        // 查询结果
        return acrcFormMarketDataMapper.selectList(qw);
    }

    @Override
    @Slave
    public List<AcrcFormMarketData> queryDataByMtchNo(List<String> matchNoList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(matchNoList, 1000);
        LambdaQueryWrapper<AcrcFormMarketData> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o -> partitionList.forEach(sublist -> o.or().in(AcrcFormMarketData::getMatchNo, sublist)));
        // 查询结果
        return acrcFormMarketDataMapper.selectList(qw);
    }

    @Override
    public int coverMarketData(List<AcrcFormMarketData> list) {
        return acrcFormMarketDataMapper.coverMarketData(list);
    }
}




