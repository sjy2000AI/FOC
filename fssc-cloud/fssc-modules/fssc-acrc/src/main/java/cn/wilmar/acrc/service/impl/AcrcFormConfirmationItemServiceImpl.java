package cn.wilmar.acrc.service.impl;

import cn.wilmar.acrc.domain.AcrcFormConfirmationItem;
import cn.wilmar.acrc.mapper.AcrcFormConfirmationItemMapper;
import cn.wilmar.acrc.service.IAcrcFormConfirmationItemService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.utils.MultiVauleFilterUtil;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
* @author yangmingrui
* @description 针对表【acrc_form_confirmation_item(询证函行项目信息)】的数据库操作Service实现
* @createDate 2025-04-08 17:32:13
*/
@Service
public class AcrcFormConfirmationItemServiceImpl extends ServiceImpl<AcrcFormConfirmationItemMapper, AcrcFormConfirmationItem>
    implements IAcrcFormConfirmationItemService {

    @Override
    @Slave
    public List<AcrcFormConfirmationItem> searchDataByBusinessId(String businessId, Map<String, MultiVauleFilterVo> filters) {
        // 构建过滤条件
        LambdaQueryWrapper<AcrcFormConfirmationItem> qw = MultiVauleFilterUtil.buildFilterConditions(filters, AcrcFormConfirmationItem.class);
        qw.eq(AcrcFormConfirmationItem::getBusinessId, businessId);
        return baseMapper.selectList(qw);
    }

}




