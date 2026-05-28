package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.StacFormProc;
import cn.wilmar.acrc.domain.dto.StacResultMsg;
import cn.wilmar.acrc.mapper.StacFormProcMapper;
import cn.wilmar.acrc.service.IStacFormProcService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author guofeng5
 * @description 针对表【stac_form_proc(按rv单生成的清账子流程信息)】的数据库操作Service实现
 * @createDate 2024-02-01 16:48:05
 */
@Service
public class StacFormProcServiceImpl extends ServiceImpl<StacFormProcMapper, StacFormProc>
        implements IStacFormProcService {

    @Slave
    @Override
    public StacFormProc queryStacFormById(String businessId) {
        StacFormProc formProc = new StacFormProc();
        List<StacFormProc> procList = list(new LambdaQueryWrapper<StacFormProc>().eq(StacFormProc::getBusinessId, businessId));
        if(CollUtil.isNotEmpty(procList)){
            formProc = procList.getFirst();
        }
        return formProc;
    }

    @Slave
    @Override
    public Map<String, StacFormProc> querySubProcInfo(List<String> busIdList) {
        Map<String, StacFormProc> formProcMap = new HashMap<>();
        if(CollUtil.isNotEmpty(busIdList)){
            List<StacFormProc> procList = list(new LambdaQueryWrapper<StacFormProc>()
                    .in(StacFormProc::getBusinessId, busIdList)
                    .select(StacFormProc::getBusinessId, StacFormProc::getApplicantTxt, StacFormProc::getCreateTime)
            );
            formProcMap = procList.stream().collect(
                    Collectors.toMap(StacFormProc::getBusinessId,
                            formProc -> formProc, (key1, key2)->key1));
        }
        return formProcMap;
    }

    @Slave
    @Override
    public StacResultMsg checkHasInProc(String bukrs, String bankrefid) {
        StacResultMsg returnMsg = new StacResultMsg();
        List<StacFormProc> procList = list(new LambdaQueryWrapper<StacFormProc>()
                .eq(StacFormProc::getBukrs, bukrs)
                .eq(StacFormProc::getBankrefid, bankrefid)
                .eq(StacFormProc::getIsSubProc, StacConstant.IS_SUB_PROC_FALSE)
                .select(StacFormProc::getBusinessId));
        if(CollUtil.isNotEmpty(procList)){
            returnMsg.setEmType(StacConstant.COMM_RESULT_S);
            returnMsg.setEmMsg(procList.getFirst().getBusinessId());
        } else {
            returnMsg.setEmType(StacConstant.COMM_RESULT_E);
        }
        return returnMsg;
    }

    @Slave
    @Override
    public Map<String, StacFormProc> queryStacRefId(List<String> stacRefIdList) {
        List<StacFormProc> list = list(new LambdaQueryWrapper<StacFormProc>().in(StacFormProc::getBusinessId, stacRefIdList));
        if(CollUtil.isEmpty(list)){
            return null;
        }
        return list.stream().collect(Collectors.toMap(StacFormProc::getBusinessId, formProc -> formProc, (key1, key2)->key1));
    }

    @Override
    public StacFormProc queryStacProcFromMaster(String businessId) {
        StacFormProc formProc = new StacFormProc();
        List<StacFormProc> procList = list(new LambdaQueryWrapper<StacFormProc>().eq(StacFormProc::getBusinessId, businessId));
        if(CollUtil.isNotEmpty(procList)){
            formProc = procList.getFirst();
        }
        return formProc;
    }
}




