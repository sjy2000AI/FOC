package cn.wilmar.work.service;

import cn.wilmar.work.domain.PositionPermitBasic;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IPositionPermitBasicService extends IService<PositionPermitBasic> {
    List<PositionPermitBasic> listByUserCode(String userCode);
    boolean saveOrUpdateWithAudit(PositionPermitBasic basic);
    boolean saveOrUpdateBatchWithAudit(List<PositionPermitBasic> list);
    boolean logicDeleteById(String id);
}

