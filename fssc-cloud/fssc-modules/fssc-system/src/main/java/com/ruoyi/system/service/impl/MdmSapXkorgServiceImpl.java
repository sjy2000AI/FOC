package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSapXkorg;
import com.ruoyi.system.domain.vo.mdm.MdmSapXkorgVO;
import com.ruoyi.system.service.IMdmSapXkorgService;
import com.ruoyi.system.mapper.MdmSapXkorgMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【mdm_sap_xkorg(SAP虚拟销售组织映射表)】的数据库操作Service实现
* @createDate 2024-03-01 14:13:27
*/
@Service
public class MdmSapXkorgServiceImpl extends ServiceImpl<MdmSapXkorgMapper, MdmSapXkorg>
    implements IMdmSapXkorgService {

    @Autowired
    MdmSapXkorgMapper sapXkorgMapper;

    @CacheEvict(value = CacheConstants.MDM_ORDER_REASON, allEntries = true)
    @Override
    public int saveOrUpdate(List<MdmSapXkorg> list) {
        return sapXkorgMapper.saveOrUpdate(list);
    }

    @Override
    @Slave
    public List<MdmSapXkorg> getSapXkorg(MdmSapXkorgVO filter) {
        String vkorg = filter.getVkorg();
        String kunnr = filter.getKunnr();
        String kunwe = filter.getKunwe();
        return sapXkorgMapper.selectList(
                new LambdaQueryWrapper<MdmSapXkorg>()
                        .eq(StringUtils.isNotEmpty(vkorg), MdmSapXkorg::getVkorg, vkorg)
                        .eq(StringUtils.isNotEmpty(kunnr), MdmSapXkorg::getKunnr, kunnr)
                        .eq(StringUtils.isNotEmpty(kunwe), MdmSapXkorg::getKunwe, kunwe)
        );
    }

    @Override
    public int delete(List<MdmSapXkorg> list) {
        //根据list中MdmSapXkorg的vkorg、kunnr、sendTo删除数据
       LambdaQueryWrapper<MdmSapXkorg> qw = new LambdaQueryWrapper<>();
        list.forEach(mdmSapXkorg -> {
            qw.or().eq(MdmSapXkorg::getVkorg, mdmSapXkorg.getVkorg())
                    .eq(MdmSapXkorg::getKunnr, mdmSapXkorg.getKunnr())
                    .eq(MdmSapXkorg::getKunwe, mdmSapXkorg.getKunwe());
        });
        return sapXkorgMapper.delete(qw);
    }

    @Override
    @Slave
    public List<MdmSapXkorg> listAll() {
        return super.list();
    }
}




