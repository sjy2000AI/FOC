package cn.wilmar.mdm.service.impl;

import cn.hutool.core.collection.ListUtil;
import cn.wilmar.mdm.mapper.MdmSapSoItemCondMapper;
import cn.wilmar.mdm.service.IMdmSapSoItemCondService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSapSoItemCond;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_so_item_cond(销售订单定价ZSGSD013)】的数据库操作Service实现
 * @createDate 2024-01-31 17:35:19
 */
@Service
public class MdmSapSoItemCondServiceImpl extends ServiceImpl<MdmSapSoItemCondMapper, MdmSapSoItemCond>
        implements IMdmSapSoItemCondService {

    @Autowired
    MdmSapSoItemCondMapper mdmSapSoItemCondMapper;

    @Override
    public int saveOrUpdate(List<MdmSapSoItemCond> list) {
        return mdmSapSoItemCondMapper.saveOrUpdate(list);
    }

    @Slave
    @Override
    public List<MdmSapSoItemCond> getSapSoItemCond(MdmSapSoItemCond filter) {
        //凭证号
        String vbeln = filter.getVbeln();
        //条件项目号
        String kposn = filter.getKposn();
        //条件类型
        String kschl = filter.getKschl();
        return mdmSapSoItemCondMapper.selectList(
                new LambdaQueryWrapper<MdmSapSoItemCond>()
                        .eq(StringUtils.isNotEmpty(vbeln), MdmSapSoItemCond::getVbeln, vbeln)
                        .eq(StringUtils.isNotEmpty(kposn), MdmSapSoItemCond::getKposn, kposn)
                        .eq(StringUtils.isNotEmpty(kschl), MdmSapSoItemCond::getKschl, kschl)
        );
    }

    @Override
    public int delete(List<String> vbelnList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(vbelnList, 1000);
        LambdaQueryWrapper<MdmSapSoItemCond> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o -> {
            for (List<String> sublist : partitionList) {
                o.or().in(MdmSapSoItemCond::getVbeln, sublist);
            }
        });
        // 查询结果
        return mdmSapSoItemCondMapper.delete(qw);
    }

    @Override
    @Slave
    public List<MdmSapSoItemCond> getSapSoItemCondByVbelnList(List<String> vbelnList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(vbelnList, 1000);
        LambdaQueryWrapper<MdmSapSoItemCond> qw = new LambdaQueryWrapper<>();
        qw.in(MdmSapSoItemCond::getKschl, Arrays.asList("MWSI", "PRYX", "Y602", "K602", "Y603", "K603", "K605", "Y605"));
        // 传参
        qw.and(o -> {
            for (List<String> sublist : partitionList) {
                o.or().in(MdmSapSoItemCond::getVbeln, sublist);
            }
        });
        // 查询结果
        return mdmSapSoItemCondMapper.selectList(qw);
    }
}




