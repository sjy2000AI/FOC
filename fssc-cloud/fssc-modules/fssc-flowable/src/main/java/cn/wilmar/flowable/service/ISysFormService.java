package cn.wilmar.flowable.service;

import cn.wilmar.flowable.domain.SysForm;
import cn.wilmar.flowable.domain.dto.MasterData;

import java.util.List;
import java.util.Map;

/**
 * 表单
 *
 * @author Tony
 * @date 2021-04-03
 */
public interface ISysFormService {

    /**
     * 查询流程表单
     *
     * @param formId 流程表单id
     * @return 流程表单
     */
    SysForm selectSysFormById(Integer formId);

    /**
     * 查询流程表单列表
     *
     * @param sysForm 流程表单
     * @return 流程表单集合
     */
    List<SysForm> selectSysFormList(SysForm sysForm);

    Integer getFormId(String formCode, String businessType);

    /**
     * 新增流程表单
     *
     * @param sysForm 流程表单
     * @return 结果
     */
    int insertSysForm(SysForm sysForm);

    /**
     * 修改流程表单
     *
     * @param sysForm 流程表单
     * @return 结果
     */
    int updateSysForm(SysForm sysForm);

    /**
     * 批量删除流程表单
     *
     * @param formIds 需要删除的流程表单编码
     * @return 结果
     */
    int deleteSysFormByIds(Integer[] formIds);

    /**
     * 删除流程表单信息
     *
     * @param formId 表单ID
     * @return 结果
     */
    int deleteSysFormById(Integer formId);

    /**
     * 查询所有流程类型
     *
     * @param
     * @return: java.util.List<cn.wilmar.flowable.domain.dto.MasterData>
     * @author: zhanliangliang
     * @time: 2024/6/26 17:17
     */
    List<MasterData> listAllFormCode();

    /**
     * 根据流程类型查询业务类型
     *
     * @param formCodes 流程类型数字
     * @return: java.util.List<cn.wilmar.flowable.domain.dto.MasterData>
     * @author: zhanliangliang
     * @time: 2024/6/27 8:57
     */
    List<MasterData> listBussTypeByFormCode(String[] formCodes);

    /**
     * 查询所有业务类型
     *
     * @return: java.util.List<cn.wilmar.flowable.domain.dto.MasterData>
     * @author: zhanliangliang
     * @time: 2024/7/5 16:39
     */
    List<MasterData> listAllBussType();

    /**
     * 查询所有单据分类
     *
     * @param
     * @return: java.util.List<cn.wilmar.flowable.domain.dto.MasterData>
     * @author: zhanliangliang
     * @time: 2024/6/26 17:17
     */
    Map<Integer, String> listAllFormCategory();

    /**
     * @param formId 表单ID
     * @return java.util.List<cn.wilmar.flowable.domain.dto.MasterData>
     * @Description 根据formId查询流程提交前校验接口清单
     * @Author xinpu
     * @Date 2025-02-14 8:59
     */
    String getCheckUrlDict(int formId);

}
