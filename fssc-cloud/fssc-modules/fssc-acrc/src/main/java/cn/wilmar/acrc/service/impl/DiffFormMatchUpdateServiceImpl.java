package cn.wilmar.acrc.service.impl;

import cn.wilmar.acrc.domain.DiffFormMatchUpdate;
import cn.wilmar.acrc.mapper.DiffFormMatchUpdateMapper;
import cn.wilmar.acrc.service.IDiffFormMatchUpdateService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Description: 针对表无法匹配流程-对账平台推送变更数据表【diff_form_match_update】的数据库操作Service实现
 * @Author: xinpu
 * @Date: 2024-01-03 17:24
 * @Version: v1.0
 **/
@Service
public class DiffFormMatchUpdateServiceImpl extends ServiceImpl<DiffFormMatchUpdateMapper, DiffFormMatchUpdate>
        implements IDiffFormMatchUpdateService {
    @Override
    @Slave
    public Long countUpdateDataByBusinessId(String businessId) {
        return this.count(new LambdaQueryWrapper<DiffFormMatchUpdate>().eq(DiffFormMatchUpdate::getBusinessId, businessId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean confirmUpdateData(String businessId) {
        // 清空待更新数据清单
        return remove(new LambdaQueryWrapper<DiffFormMatchUpdate>().eq(DiffFormMatchUpdate::getBusinessId, businessId));
    }
}




