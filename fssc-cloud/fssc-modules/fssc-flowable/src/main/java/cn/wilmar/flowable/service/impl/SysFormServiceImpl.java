package cn.wilmar.flowable.service.impl;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.flowable.common.constant.FlowConstant;
import cn.wilmar.flowable.common.enums.FlowCheckInterfaceDickey;
import cn.wilmar.flowable.common.enums.MsgPoolCode;
import cn.wilmar.flowable.domain.SysForm;
import cn.wilmar.flowable.domain.dto.MasterData;
import cn.wilmar.flowable.mapper.SysFormMapper;
import cn.wilmar.flowable.service.ISysFormService;
import cn.wilmar.flowable.util.CacheHelper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.system.api.domain.SysDictData;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 表单Service业务层处理
 *
 * @author zhouming
 * @date 2024年3月19日 19:18
 */
@Service
public class SysFormServiceImpl extends ServiceImpl<SysFormMapper, SysForm> implements ISysFormService {

    private final SysFormMapper sysFormMapper;

    private final RedisService redisService;

    @Autowired
    public SysFormServiceImpl(SysFormMapper sysFormMapper, RedisService redisService) {
        this.sysFormMapper = sysFormMapper;
        this.redisService = redisService;
    }

    /**
     * 查询表单
     *
     * @param formId 表单ID
     * @return 表单
     */
    @Override
    @Slave
    public SysForm selectSysFormById(Integer formId) {
        return sysFormMapper.selectSysFormById(formId);
    }

    /**
     * 查询流程表单列表
     *
     * @param sysForm 流程表单
     * @return 流程表单
     */
    @Override
    @Slave
    public List<SysForm> selectSysFormList(SysForm sysForm) {
        return sysFormMapper.selectSysFormList(sysForm);
    }

    @Override
    @Slave
    public Integer getFormId(String formCode, String businessType) {
        if (StringUtils.isEmpty(formCode) && StringUtils.isEmpty(businessType)) {
            throw new ServiceException(MsgPoolCode.E_SYS_FORM_NULL.getMsg());
        }

        LambdaQueryWrapper<SysForm> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StringUtils.isNotBlank(formCode), SysForm::getFormCode, formCode)
                .eq(StringUtils.isNotBlank(businessType), SysForm::getBusinessType, businessType);
        List<SysForm> sysForms = sysFormMapper.selectList(queryWrapper);
        if (CollUtil.isEmpty(sysForms)) {
            throw new ServiceException(MsgPoolCode.E_SYS_FORM_NULL.getMsg());
        }

        return sysForms.getFirst().getFormId();
    }

    /**
     * 新增流程表单
     *
     * @param sysForm 流程表单
     * @return 结果
     */
    @Override
    public int insertSysForm(SysForm sysForm) {
        sysForm.setCreateTime(DateUtils.getNowDate());
        return sysFormMapper.insertSysForm(sysForm);
    }

    /**
     * 修改流程表单
     *
     * @param sysForm 流程表单
     * @return 结果
     */
    @Override
    public int updateSysForm(SysForm sysForm) {
        sysForm.setUpdateTime(DateUtils.getNowDate());
        return sysFormMapper.updateSysForm(sysForm);
    }

    /**
     * 删除流程表单信息
     *
     * @param formId 流程表单ID
     * @return 结果
     */
    @Override
    public int deleteSysFormById(Integer formId) {
        return sysFormMapper.deleteSysFormById(formId);
    }

    /**
     * 批量删除流程表单
     *
     * @param formIds 需要删除的流程表单ID
     * @return 结果
     */
    @Override
    public int deleteSysFormByIds(Integer[] formIds) {
        return sysFormMapper.deleteSysFormByIds(formIds);
    }

    @Override
    public List<MasterData> listAllFormCode() {
        Map<String, SysDictData> formCodeMap = CacheHelper.loadDictMap(redisService, FlowConstant.FORM_TYPE);
        if (CollUtil.isEmpty(formCodeMap)) {
            return ListUtil.empty();
        }
        return formCodeMap.keySet()
                .stream()
                .sorted()
                .map(s -> {
                    return new MasterData(s, formCodeMap.get(s).getDictLabel());
                }).toList();
    }

    @Override
    @Slave
    public List<MasterData> listBussTypeByFormCode(String[] formCodes) {
        List<SysForm> list = list(
                new LambdaQueryWrapper<SysForm>()
                        .select(SysForm::getBusinessType, SysForm::getBusinessTypeTxt)
                        .in(SysForm::getFormCode, Arrays.stream(formCodes).toList())
        );
        if (CollUtil.isNotEmpty(list)) {
            return list.stream()
                    .filter(f -> null != f && StringUtils.isNotEmpty(f.getBusinessType()))
                    .map(s -> {
                        return new MasterData(s.getBusinessType(), s.getBusinessTypeTxt());
                    }).toList();
        }
        return ListUtil.empty();
    }

    @Override
    @Slave
    public List<MasterData> listAllBussType() {
        List<SysForm> list = list(
                new LambdaQueryWrapper<SysForm>()
                        .select(SysForm::getBusinessType, SysForm::getBusinessTypeTxt)
        );
        if (CollUtil.isNotEmpty(list)) {
            return list.stream()
                    .filter(f -> null != f && StringUtils.isNotEmpty(f.getBusinessType()))
                    .map(s -> {
                        return new MasterData(s.getBusinessType(), s.getBusinessTypeTxt());
                    }).toList();
        }
        return ListUtil.empty();
    }

    /**
     * 查询所有单据分类
     *
     * @return: java.util.List<cn.wilmar.flowable.domain.dto.MasterData>
     * @author: zhanliangliang
     * @time: 2024/6/26 17:17
     */
    @Slave
    @Override
    public Map<Integer, String> listAllFormCategory() {
        List<SysForm> formList = list(
                new LambdaQueryWrapper<SysForm>()
                        .select(SysForm::getFormId, SysForm::getFormCategory)
        );

        Map<Integer, String> formCategoryMap = new HashMap<>();
        if (CollUtil.isEmpty(formList)) {
            return formCategoryMap;
        }

        formList.forEach(formItem -> {
            formCategoryMap.put(formItem.getFormId(), formItem.getFormCategory());
        });

        return formCategoryMap;
    }

    @Override
    public String getCheckUrlDict(int formId) {
        // 根据formId 查询流程类型，根据流程类型查询对应的字典码配置信息
        SysForm sysForm = selectSysFormById(formId);
        if (ObjectUtil.isNull(sysForm) || StringUtils.isEmpty(sysForm.getFormCode())) {
            return null;
        }

        return FlowCheckInterfaceDickey.getDicKey(sysForm.getFormCode());
    }

}
