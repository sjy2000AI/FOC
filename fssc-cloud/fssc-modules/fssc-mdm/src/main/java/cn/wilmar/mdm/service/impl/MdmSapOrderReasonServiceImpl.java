package cn.wilmar.mdm.service.impl;

import cn.hutool.core.collection.ListUtil;
import cn.wilmar.mdm.mapper.MdmSapOrderReasonMapper;
import cn.wilmar.mdm.service.IMdmSapOrderReasonService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSapOrderReason;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_order_reason(SAP订单原因)】的数据库操作Service实现
 * @createDate 2024-02-22 14:44:38
 */
@Service
public class MdmSapOrderReasonServiceImpl extends ServiceImpl<MdmSapOrderReasonMapper, MdmSapOrderReason>
        implements IMdmSapOrderReasonService {

    @Autowired
    MdmSapOrderReasonMapper sapOrderReasonMapper;

    @CacheEvict(value = CacheConstants.MDM_ORDER_REASON, allEntries = true)
    @Override
    public int saveOrUpdate(List<MdmSapOrderReason> list) {

        return sapOrderReasonMapper.saveOrUpdate(list);
    }

    @Slave
    @Override
    public List<MdmSapOrderReason> getSapOrderReason(MdmSapOrderReason filter) {
        //订单原因代码
        String augru = filter.getAugru();
        //营销公司可选
        Integer yx = filter.getYx();
        //营销公司借贷可选
        Integer yxjd = filter.getYxjd();
        return sapOrderReasonMapper.selectList(
                new LambdaQueryWrapper<MdmSapOrderReason>()
                        .eq(StringUtils.isNotEmpty(augru), MdmSapOrderReason::getAugru, augru)
                        .eq(MdmSapOrderReason::getYx, yx)
                        .eq(MdmSapOrderReason::getYxjd, yxjd)
        );
    }

    @Override
    public int delete(List<String> augruList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(augruList, 1000);
        LambdaQueryWrapper<MdmSapOrderReason> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o -> {
            for (List<String> sublist : partitionList) {
                o.or().in(MdmSapOrderReason::getAugru, sublist);
            }
        });
        // 查询结果
        return sapOrderReasonMapper.delete(qw);
    }

    @Cacheable(value = CacheConstants.MDM_ORDER_REASON, key = "'list'")
    @Slave
    @Override
    public List<MdmSapOrderReason> listAll() {
        return super.list();
    }
}




