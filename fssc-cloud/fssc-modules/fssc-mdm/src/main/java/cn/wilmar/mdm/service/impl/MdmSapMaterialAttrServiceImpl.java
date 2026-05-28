package cn.wilmar.mdm.service.impl;

import cn.hutool.core.collection.ListUtil;
import cn.wilmar.mdm.api.domain.MdmSapMaterialAttr;
import cn.wilmar.mdm.mapper.MdmSapMaterialAttrMapper;
import cn.wilmar.mdm.service.IMdmSapMaterialAttrService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_sap_material_attr(物料管理属性)】的数据库操作Service实现
 * @createDate 2025-08-27 16:38:00
 */
@Service
public class MdmSapMaterialAttrServiceImpl extends ServiceImpl<MdmSapMaterialAttrMapper, MdmSapMaterialAttr>
        implements IMdmSapMaterialAttrService {

    @Override
    public boolean saveOrUpdateBatch(List<MdmSapMaterialAttr> attrList) {

        return getBaseMapper().saveOrUpdateBatch(attrList);
    }

    @Override
    public List<MdmSapMaterialAttr> getByMaterialCode(String businessLineCode, List<String> materialCodeList) {
        return this.lambdaQuery()
                .eq(MdmSapMaterialAttr::getBusinessLineCode, businessLineCode)
                .in(MdmSapMaterialAttr::getMaterialCode, materialCodeList)
                .list();
    }

    @Slave
    @Override
    public List<MdmSapMaterialAttr> getMatAttrByList(List<String> matnrList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(matnrList, 1000);
        LambdaQueryWrapper<MdmSapMaterialAttr> qw = new LambdaQueryWrapper<MdmSapMaterialAttr>()
                .and(o -> partitionList.forEach(
                        sublist -> o.or().in(MdmSapMaterialAttr::getMaterialCode, sublist)));
        // 查询结果
        return getBaseMapper().selectList(qw);
    }

    @Slave
    @Override
    public List<MdmSapMaterialAttr> selectByMaterialCode(String materialCode) {
        LambdaQueryWrapper<MdmSapMaterialAttr> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MdmSapMaterialAttr::getMaterialCode, materialCode);
        return baseMapper.selectList(wrapper);
    }
}




