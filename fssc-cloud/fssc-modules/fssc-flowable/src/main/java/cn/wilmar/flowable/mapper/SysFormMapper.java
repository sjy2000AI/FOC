package cn.wilmar.flowable.mapper;

import cn.wilmar.flowable.domain.SysForm;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * 表单Mapper接口
 *
 * @author Tony
 * @date 2021-03-30
 */
public interface SysFormMapper extends BaseMapper<SysForm> {

    /**
     * 查询表单
     *
     * @param formId 流程表单id
     * @return 表单
     */
    public SysForm selectSysFormById(Integer formId);

    /**
     * 查询表单列表
     *
     * @param sysForm 流程表单
     * @return 流程表单集合
     */
    public List<SysForm> selectSysFormList(SysForm sysForm);

    /**
     * 新增表单
     *
     * @param sysForm 流程表单
     * @return 结果
     */
    public int insertSysForm(SysForm sysForm);

    /**
     * 修改表单
     *
     * @param sysForm 流程表单
     * @return 结果
     */
    public int updateSysForm(SysForm sysForm);

    /**
     * 删除表单
     *
     * @param formId 流程表单编码
     * @return 结果
     */
    public int deleteSysFormById(Integer formId);

    /**
     * 批量删除表单
     *
     * @param formIds 需要删除的表单
     * @return 结果
     */
    public int deleteSysFormByIds(Integer[] formIds);


}
