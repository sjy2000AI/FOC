package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.ListUtil;
import cn.wilmar.acrc.api.domain.AcrcFormMatchedData;
import cn.wilmar.acrc.mapper.AcrcFormMatchedDataMapper;
import cn.wilmar.acrc.service.IAcrcFormMatchedDataService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【acrc_form_matched_data(对账平台_已匹配数据)】的数据库操作Service实现
 * @createDate 2024-01-03 16:54:04
 */
@Service
public class AcrcFormMatchedDataServiceImpl extends ServiceImpl<AcrcFormMatchedDataMapper, AcrcFormMatchedData>
        implements IAcrcFormMatchedDataService {

    @Autowired
    private AcrcFormMatchedDataMapper acrcFormMatchedDataMapper;

    @Override
    @Slave
    public List<AcrcFormMatchedData> queryFormMatchedData(String batchNo) {
        return acrcFormMatchedDataMapper.selectList(
                new LambdaQueryWrapper<AcrcFormMatchedData>()
                        //对账批次号
                        .eq(AcrcFormMatchedData::getBatchNo, batchNo)
        );
    }

    @Override
    public int deleteMatchedDataByBatchNo(String batchNo) {
        return acrcFormMatchedDataMapper.delete(
                new LambdaQueryWrapper<AcrcFormMatchedData>()
                        //对账批次号
                        .eq(AcrcFormMatchedData::getBatchNo, batchNo)
        );
    }

    @Override
    @Slave
    public List<AcrcFormMatchedData> queryMatchedDataByList(List<String> mtchNoList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(mtchNoList, 1000);
        LambdaQueryWrapper<AcrcFormMatchedData> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o -> partitionList.forEach(subList -> o.or().in(AcrcFormMatchedData::getMatchNo, subList)));
        // 查询结果
        return acrcFormMatchedDataMapper.selectList(qw);
    }
}




