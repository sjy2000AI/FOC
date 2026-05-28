package cn.wilmar.acrc.service.impl;

import cn.wilmar.acrc.domain.CfgSpreadBearDiffreason;
import cn.wilmar.acrc.mapper.CfgSpreadBearDiffreasonMapper;
import cn.wilmar.acrc.service.ICfgSpreadBearDiffreasonService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.stereotype.Service;

import java.util.List;

import static feign.Util.isNotBlank;

/**
* @author xinpu
* @description 针对表【cfg_spread_bear_diffreason(差异承担方差异原因配置表)】的数据库操作Service实现
* @createDate 2024-11-05 11:13:42
*/
@Service
public class CfgSpreadBearDiffreasonServiceImpl extends ServiceImpl<CfgSpreadBearDiffreasonMapper, CfgSpreadBearDiffreason>
    implements ICfgSpreadBearDiffreasonService {

    @Slave
    @Override
    public List<CfgSpreadBearDiffreason> selectPageList(String bear) {
        return this.lambdaQuery()
                .eq(isNotBlank(bear), CfgSpreadBearDiffreason::getBear, bear)
                .list();
    }

    @Override
    public boolean insertCfgSpreadBearDiffreason(CfgSpreadBearDiffreason cfgSpreadBearDiffreason) {
        return save(cfgSpreadBearDiffreason);
    }

    @Override
    public boolean updateCfgSpreadBearDiffreason(CfgSpreadBearDiffreason cfgSpreadBearDiffreason) {
        return updateById(cfgSpreadBearDiffreason);
    }

    @Override
    public boolean deleteCfgSpreadBearDiffreasonById(Long id) {
        return removeById(id);
    }
}




