package cn.wilmar.mdm.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.wilmar.mdm.api.domain.vo.CodeNameVo;
import cn.wilmar.mdm.api.domain.vo.MdmMaterialBigClassVo;
import cn.wilmar.mdm.mapper.MdmMaterialBigClassMapper;
import cn.wilmar.mdm.service.IMdmMaterialBigClassService;
import cn.wilmar.mdm.service.IMdmMaterialMidClassService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmMaterialBigClass;
import com.ruoyi.system.api.domain.MdmMaterialMidClass;
import org.apache.commons.lang3.StringUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_material_big_class(物料大类)】的数据库操作Service实现
 * @createDate 2024-05-11 14:51:37
 */
@Service
public class MdmMaterialBigClassServiceImpl extends ServiceImpl<MdmMaterialBigClassMapper, MdmMaterialBigClass>
        implements IMdmMaterialBigClassService {

    @CacheEvict(value = CacheConstants.MDM_MATERIAL_BIG_CLASS, allEntries = true)
    @Override
    public boolean saveOrUpdate(List<MdmMaterialBigClass> list) {
        return super.saveOrUpdateBatch(list);
    }

    @Cacheable(value = CacheConstants.MDM_MATERIAL_BIG_CLASS, key = "'list'")
    @Slave
    @Override
    public List<MdmMaterialBigClass> listAll() {
        return list(
                new LambdaQueryWrapper<MdmMaterialBigClass>()
                        .select(MdmMaterialBigClass::getBigClass, MdmMaterialBigClass::getBigClassTxt)
                        .eq(MdmMaterialBigClass::getDeleteFlag, CommonConstants.NORMAL)
        );
    }

    @Override
    @Slave
    public List<MdmMaterialBigClassVo> getMaterialBigClass(String bigClassCode) {
        LambdaQueryWrapper<MdmMaterialBigClass> lqw = new LambdaQueryWrapper<>(MdmMaterialBigClass.class)
                .eq(MdmMaterialBigClass::getDeleteFlag, CommonConstants.NORMAL)
                .orderByAsc(MdmMaterialBigClass::getBigClass);
        if (StringUtils.isNotEmpty(bigClassCode)) {
            lqw.eq(MdmMaterialBigClass::getBigClass, bigClassCode);
        }
        List<MdmMaterialBigClass> bigClassesList = list(lqw);
        if (CollUtil.isNotEmpty(bigClassesList)) {
            // 加载物料中类数据
            List<String> bigClassCodelist = bigClassesList.stream()
                    .map(MdmMaterialBigClass::getBigClass)
                    .filter(StringUtils::isNotEmpty)
                    .toList();
            IMdmMaterialMidClassService mdmMaterialMidClassService = SpringUtils.getBean(IMdmMaterialMidClassService.class);
            Map<String, List<MdmMaterialMidClass>> midClassMap = mdmMaterialMidClassService.list(
                    new LambdaQueryWrapper<MdmMaterialMidClass>()
                            .select(MdmMaterialMidClass::getMidClass, MdmMaterialMidClass::getMidClassTxt, MdmMaterialMidClass::getBigClass)
                            .eq(MdmMaterialMidClass::getDeleteFlag, CommonConstants.NORMAL)
                            .and(wrapper -> ListUtil.partition(bigClassCodelist, 1000)
                                    .forEach(subList -> wrapper.or().in(MdmMaterialMidClass::getBigClass, subList))
                            )
                            .orderByAsc(MdmMaterialMidClass::getMidClass)).stream()
                    .collect(Collectors.groupingBy(MdmMaterialMidClass::getBigClass));
            return bigClassesList.stream()
                    .map(bigClass -> {
                        MdmMaterialBigClassVo bigClassVo = new MdmMaterialBigClassVo();
                        bigClassVo.setCode(bigClass.getBigClass());
                        bigClassVo.setName(bigClass.getBigClassTxt());
                        List<CodeNameVo> midClassVoList = new ArrayList<>();
                        List<MdmMaterialMidClass> midClassList = midClassMap.get(bigClass.getBigClass());
                        if (CollUtil.isNotEmpty(midClassList)) {
                            midClassList.forEach(midClass -> {
                                midClassVoList.add(new CodeNameVo(midClass.getMidClass(), midClass.getMidClassTxt()));
                            });
                        }
                        bigClassVo.setMidClassList(midClassVoList);
                        return bigClassVo;
                    }).toList();
        }
        return new ArrayList<>();
    }
}




