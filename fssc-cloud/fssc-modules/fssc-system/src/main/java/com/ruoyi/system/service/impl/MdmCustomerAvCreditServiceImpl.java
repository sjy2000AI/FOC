package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmCustomerAvCredit;
import com.ruoyi.system.mapper.MdmCustomerAvCreditMapper;
import com.ruoyi.system.service.IMdmCustomerAvCreditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
* @author guofeng5
* @description 针对表【mdm_customer_av_credit(客户信贷范围账期控制类型关系表)】的数据库操作Service实现
* @createDate 2024-03-09 17:14:29
*/
@Service
public class MdmCustomerAvCreditServiceImpl extends ServiceImpl<MdmCustomerAvCreditMapper, MdmCustomerAvCredit>
    implements IMdmCustomerAvCreditService {

    @Autowired
    MdmCustomerAvCreditMapper avCreditMapper;

    @Override
    public String genCustomerAvCreditKey(MdmCustomerAvCredit bean) {
        String key = "%s-%s-%s-%s";
        return String.format(key, bean.getKunnr(), bean.getBukrs(), bean.getKkber(), bean.getDbwae());
    }

    @Slave
    @Override
    public Map<String, MdmCustomerAvCredit> queryHistoryData(List<MdmCustomerAvCredit> avCreditList) {
        LambdaQueryWrapper<MdmCustomerAvCredit> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.and(o->{
            for (MdmCustomerAvCredit rvItem : avCreditList) {
                o.or().eq(MdmCustomerAvCredit::getKunnr, rvItem.getKunnr())
                        .eq(MdmCustomerAvCredit::getBukrs, rvItem.getBukrs())
                        .eq(MdmCustomerAvCredit::getKkber, rvItem.getKkber());
            }
        });
        queryWrapper.select(MdmCustomerAvCredit::getKunnr,
                MdmCustomerAvCredit::getBukrs,
                MdmCustomerAvCredit::getKkber,
                MdmCustomerAvCredit::getMddat,
                MdmCustomerAvCredit::getZqctrl,
                MdmCustomerAvCredit::getDbwae);
        List<MdmCustomerAvCredit> list = avCreditMapper.selectList(queryWrapper);
        if(CollUtil.isEmpty(list)){
            return Collections.emptyMap();
        } else {
            return list.stream().collect(Collectors.toMap(this::genCustomerAvCreditKey, obj -> obj, (key1, key2) -> key1));
        }
    }

    @Override
    public int saveOrUpdateBatch(List<MdmCustomerAvCredit> list) {
        return avCreditMapper.saveOrUpdateBatch(list);
    }

    @Slave
    @Override
    public List<MdmCustomerAvCredit> queryCustomerAvCredit(String kunnr, String bukrs, String currency) {
        return avCreditMapper.selectList(
                new LambdaQueryWrapper<MdmCustomerAvCredit>()
                        .eq(MdmCustomerAvCredit::getKunnr, kunnr)
                        .eq(MdmCustomerAvCredit::getBukrs, bukrs)
                        .eq(MdmCustomerAvCredit::getDbwae, currency));
    }

    @Slave
    @Override
    public List<MdmCustomerAvCredit> batchQueryCustAvCredit(List<MdmCustomerAvCredit> input) {
        List<MdmCustomerAvCredit> output = new ArrayList<>();
        ListUtil.partition(input, 500).forEach(sublist -> output.addAll(avCreditMapper.batchQueryCustAvCredit(sublist)));
        return output;
    }

    @Slave
    @Override
    public List<MdmCustomerAvCredit> selectAvCreditByKunnr(String kunnr) {
        LambdaQueryWrapper<MdmCustomerAvCredit> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MdmCustomerAvCredit::getKunnr, kunnr);
        return avCreditMapper.selectList(wrapper);
    }
}




