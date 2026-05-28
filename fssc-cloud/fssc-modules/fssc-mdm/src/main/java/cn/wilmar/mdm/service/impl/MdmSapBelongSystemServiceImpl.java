package cn.wilmar.mdm.service.impl;

import cn.wilmar.mdm.mapper.MdmSapBelongSystemMapper;
import cn.wilmar.mdm.service.IMdmSapBelongSystemService;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSapBelongSystem;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author guofeng5
 * @description 针对表【mdm_sap_belong_system(所属系统主数据表)】的数据库操作Service实现
 * @createDate 2024-04-08 14:33:42
 */
@Service
public class MdmSapBelongSystemServiceImpl extends ServiceImpl<MdmSapBelongSystemMapper, MdmSapBelongSystem>
        implements IMdmSapBelongSystemService {

    @CacheEvict(value = CacheConstants.MDM_SAP_BELONG_SYSTEM, allEntries = true)
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveBatch(List<MdmSapBelongSystem> list) {
        super.remove(new LambdaUpdateWrapper<>());
        super.saveBatch(list);
    }

    @Cacheable(value = CacheConstants.MDM_SAP_BELONG_SYSTEM, key = "'list'")
    @Slave
    @Override
    public List<MdmSapBelongSystem> listAll() {
        return super.list();
    }

}




