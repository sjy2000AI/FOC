package cn.wilmar.mdm.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.wilmar.mdm.api.domain.vo.CodeNameVo;
import cn.wilmar.mdm.api.domain.vo.MdmMaterialBigClassVo;
import cn.wilmar.mdm.mapper.MdmSapMaterialHeadMapper;
import cn.wilmar.mdm.service.IMdmSapMaterialHeadService;
import cn.wilmar.mdm.service.IMdmSapMaterialUnitService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSapMaterialHead;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_material_head(物料主数据ZSGMM016)】的数据库操作Service实现
 * @createDate 2024-03-19 21:28:42
 */
@Service
public class MdmSapMaterialHeadServiceImpl extends ServiceImpl<MdmSapMaterialHeadMapper, MdmSapMaterialHead>
        implements IMdmSapMaterialHeadService {

    @Autowired
    MdmSapMaterialHeadMapper mdmSapMaterialHeadMapper;
    @Autowired
    IMdmSapMaterialUnitService mdmSapMaterialUnitService;

    @Override
    @Slave
    public List<MdmSapMaterialHead> getMdmSapMaterial(MdmSapMaterialHead filter) {
        //物料号
        String matnr = filter.getMatnr();
        return mdmSapMaterialHeadMapper.selectList(
                new LambdaQueryWrapper<MdmSapMaterialHead>()
                        .eq(StringUtils.isNotEmpty(matnr), MdmSapMaterialHead::getMatnr, matnr)
        );
    }

    @Override
    @Slave
    public List<MdmSapMaterialHead> getMdmSapMaterialByList(List<String> matnrList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(matnrList, 1000);
        LambdaQueryWrapper<MdmSapMaterialHead> qw = new LambdaQueryWrapper<MdmSapMaterialHead>()
                .and(o -> partitionList.forEach(sublist -> o.or().in(MdmSapMaterialHead::getMatnr, sublist)));
        // 查询结果
        return mdmSapMaterialHeadMapper.selectList(qw);
    }

    @Override
    public int saveOrUpdate(List<MdmSapMaterialHead> list) {
        return mdmSapMaterialHeadMapper.saveOrUpdate(list);
    }

    @Override
    public int delete(List<String> matnrList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(matnrList, 1000);
        LambdaQueryWrapper<MdmSapMaterialHead> qw = new LambdaQueryWrapper<MdmSapMaterialHead>()
                .and(o -> partitionList.forEach(sublist -> o.or().in(MdmSapMaterialHead::getMatnr, sublist)));
        // 查询结果
        return mdmSapMaterialHeadMapper.delete(qw);
    }

    @Override
    @Slave
    public List<MdmMaterialBigClassVo> getMaterialBigClassBySpart(String spart) {
        if (StringUtils.isEmpty(spart)) {
            return new ArrayList<>();
        }
        List<MdmMaterialBigClassVo> output = new ArrayList<>();
        List<MdmSapMaterialHead> list = getBaseMapper().getMaterialBigClassBySpart(spart);
        if (CollUtil.isNotEmpty(list)) {
            list.stream()
                    .filter(bean -> StringUtils.isNotEmpty(bean.getDalei()))
                    .collect(Collectors.groupingBy(MdmSapMaterialHead::getDalei))
                    .forEach((key, value) -> {
                        MdmMaterialBigClassVo vo = new MdmMaterialBigClassVo();
                        vo.setCode(key);
                        vo.setName(value.getFirst().getDatxt());
                        vo.setMidClassList(value.stream()
                                .filter(bean -> StringUtils.isNotEmpty(bean.getXilei()))
                                .map(bean -> new CodeNameVo(bean.getXilei(), bean.getXicht()))
                                .toList()
                        );
                        output.add(vo);
                    });
        }
        return output;
    }
}




