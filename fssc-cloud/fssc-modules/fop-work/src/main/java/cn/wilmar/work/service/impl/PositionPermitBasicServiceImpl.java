package cn.wilmar.work.service.impl;

import cn.wilmar.work.domain.PositionPermitBasic;
import cn.wilmar.work.mapper.PositionPermitBasicMapper;
import cn.wilmar.work.service.IPositionPermitBasicService;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class PositionPermitBasicServiceImpl
        extends ServiceImpl<PositionPermitBasicMapper, PositionPermitBasic>
        implements IPositionPermitBasicService {

    @Autowired
    private PositionPermitBasicMapper basicMapper;

    @Override
    public List<PositionPermitBasic> listByUserCode(String userCode) {
        return basicMapper.selectByUserCode(userCode);
    }

    @Override
    public boolean saveOrUpdateWithAudit(PositionPermitBasic basic) {
        Date now = DateUtils.getNowDate();
        String userName = SecurityContextHolder.getUserName();
        if (basic.getId() == null || "".equals(basic.getId())) {
            basic.setCreateBy(userName);
            basic.setCreateTime(now);
            basic.setUpdateBy(userName);
            basic.setUpdateTime(now);
            if (basic.getIsDeleted() == null) basic.setIsDeleted("0");
            return this.save(basic);
        }
        basic.setUpdateBy(userName);
        basic.setUpdateTime(now);
        return this.updateById(basic);
    }

    @Override
    @Transactional
    public boolean saveOrUpdateBatchWithAudit(List<PositionPermitBasic> list) {
        if (list == null || list.isEmpty()) return true;
        for (PositionPermitBasic item : list) {
            saveOrUpdateWithAudit(item);
        }
        return true;
    }

    @Override
    public boolean logicDeleteById(String id) {
        String userName = SecurityContextHolder.getUserName();
        return this.update(new LambdaUpdateWrapper<PositionPermitBasic>()
                .eq(PositionPermitBasic::getId, id)
                .set(PositionPermitBasic::getIsDeleted, "1")
                .set(PositionPermitBasic::getUpdateBy, userName)
                .set(PositionPermitBasic::getUpdateTime, DateUtils.getNowDate()));
    }
}

