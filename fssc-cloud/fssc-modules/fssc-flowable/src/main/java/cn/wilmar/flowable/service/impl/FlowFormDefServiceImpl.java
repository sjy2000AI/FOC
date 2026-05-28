package cn.wilmar.flowable.service.impl;

import cn.hutool.json.JSONUtil;
import cn.wilmar.flowable.common.constant.FlowConstant;
import cn.wilmar.flowable.common.enums.MsgPoolCode;
import cn.wilmar.flowable.domain.FlowFormDef;
import cn.wilmar.flowable.domain.vo.FlowFormDefVo;
import cn.wilmar.flowable.domain.vo.OrgInfoVo;
import cn.wilmar.flowable.mapper.FlowFormDefMapper;
import cn.wilmar.flowable.service.IFlowFormDefService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.MultiVauleFilterUtil;
import com.ruoyi.common.datasource.annotation.Slave;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zhouming
 * @description 针对表【flow_form_def】的数据库操作Service实现
 * @date 2024-03-17 16:57:40
 */
@Service
@Slf4j
public class FlowFormDefServiceImpl extends ServiceImpl<FlowFormDefMapper, FlowFormDef>
        implements IFlowFormDefService {

    private final FlowFormDefMapper flowFormDefMapper;

    @Autowired
    public FlowFormDefServiceImpl(FlowFormDefMapper flowFormDefMapper) {
        this.flowFormDefMapper = flowFormDefMapper;
    }

    @Override
    public boolean add(FlowFormDefVo flowFormDefVo) {
        FlowFormDef flowFormDef = this.builderFormDefVo2Dao(flowFormDefVo);
        flowFormDef.setDefCode(flowFormDef.getFormCode() + flowFormDefMapper.getMaxDefId());
        return save(flowFormDef);
    }

    @Override
    public boolean update(FlowFormDefVo flowFormDefVo) {
        FlowFormDef flowFormDef = this.builderFormDefVo2Dao(flowFormDefVo);
        return updateById(flowFormDef);
    }

    @Override
    public boolean batchUpdate(List<FlowFormDefVo> flowFormDefVos) {
        List<FlowFormDef> flowFormDefs = new ArrayList<>();
        for (FlowFormDefVo flowFormDefVo : flowFormDefVos) {
            flowFormDefs.add(this.builderFormDefVo2Dao(flowFormDefVo));
        }

        return updateBatchById(flowFormDefs);
    }

    @Override
    @Slave
    public List<FlowFormDef> list(Map<String, MultiVauleFilterVo> filters) {
        LambdaQueryWrapper<FlowFormDef> queryWrapper = MultiVauleFilterUtil.buildFilterConditions(filters,
                FlowFormDef.class);
        return flowFormDefMapper.selectList(queryWrapper);
    }

    @Override
    @Slave
    public FlowFormDef queryFlow(Integer formId, String orgId) {
        LambdaQueryWrapper<FlowFormDef> queryWrapper = new LambdaQueryWrapper<>();
        //单据号
        queryWrapper.eq(FlowFormDef::getFormId, formId).in(FlowFormDef::getOrgId, Arrays.asList(orgId, CommonConstants.COMM_MATCH));
        //组织ID(具体值或通配)
        final List<FlowFormDef> flowFormDefs = flowFormDefMapper.selectList(queryWrapper);
        log.error(JSONUtil.toJsonStr(flowFormDefs));
        if (flowFormDefs == null || flowFormDefs.isEmpty()) {
            throw new ServiceException(MsgPoolCode.E_GET_SYS_FORM.getMsg());
        }

        // 选择保留现有的元素，忽略替换的元素
        Map<String, FlowFormDef> flowFormDefMap = flowFormDefs.stream().collect(Collectors.toMap(
                FlowFormDef::getOrgId,
                flowFormDef -> flowFormDef,
                (existing, replacement) -> existing
        ));

        if (flowFormDefMap.containsKey(orgId)) {
            return flowFormDefMap.get(orgId);
        }

        return flowFormDefMap.get(CommonConstants.COMM_MATCH);
    }

    @Override
    public boolean delete(String defId) {
        return removeById(defId);
    }

    @Override
    public boolean deleteByIds(String[] ids) {
        return super.removeByIds(Arrays.stream(ids).toList());
    }

    /**
     * 将前端请求参数转为数据库bean
     *
     * @param flowFormDefVo 前端传入的配置数据
     * @return FlowTaskInstance
     */
    public FlowFormDef builderFormDefVo2Dao(FlowFormDefVo flowFormDefVo) {
        FlowFormDef flowFormDef = new FlowFormDef();
        BeanUtils.copyProperties(flowFormDefVo, flowFormDef);
        List<OrgInfoVo> orgInfos = flowFormDefVo.getOrgInfos();
        StringJoiner orgIdJoiner = new StringJoiner(FlowConstant.splitStr);
        StringJoiner orgNameJoiner = new StringJoiner(FlowConstant.splitStr);
        orgInfos.forEach(orgInfo -> {
            orgIdJoiner.add(orgInfo.getOrgId());
            orgNameJoiner.add(orgInfo.getOrgName());
        });

        //检查是否存在相同的配置
        flowFormDef.setOrgId(orgIdJoiner.toString());
        flowFormDef.setOrgName(orgNameJoiner.toString());
        return flowFormDef;
    }

}




