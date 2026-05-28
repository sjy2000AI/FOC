package cn.wilmar.work.service;

import java.util.List;
import java.util.Map;

import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.work.domain.spilitConfigAr;
import cn.wilmar.work.mapper.EpmpendingMapper;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * AR单据分单规则配置Service接口
 * 
 * @author lujunda
 * @date 2026-02-12
 */
public interface IspilitConfigArService extends IService<spilitConfigAr>
{
    /**
     * 查询
     * 
     * @param id AR单据分单规则配置主键
     * @return AR单据分单规则配置
     */
    public spilitConfigAr selectspilitConfigArById(String id);

    /**
     * 查询列表
     * 
     * @param spilitConfigAr AR单据分单规则配置
     * @return AR单据分单规则配置集合
     */
    public List<spilitConfigAr> selectspilitConfigArList(spilitConfigAr spilitConfigAr);

    /**
     * 新增
     * 
     * @param spilitConfigAr AR单据分单规则配置
     * @return 结果
     */
    public boolean insertspilitConfigAr(spilitConfigAr spilitConfigAr);

    /**
     * 修改
     * 
     * @param spilitConfigAr AR单据分单规则配置
     * @return 结果
     */
    public boolean updatespilitConfigAr(spilitConfigAr spilitConfigAr);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的AR单据分单规则配置主键集合
     * @return 结果
     */
    public boolean deletespilitConfigArByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id AR单据分单规则配置主键
     * @return 结果
     */
    public boolean deletespilitConfigArById(String id);

    /**
     * 导入
     *
     */
    public String importspilitConfigAr(List<spilitConfigAr> dataList, boolean updateSupport, String operName);

    /**
     * 查询下拉列表数据
     *
     * @return 包含客户所属集团和 SAP 系统主数据的 Map
     */
    public Map<String, Object> listDropList();

    /**
     * 根据集团和系统代码获取客户列表
     *
     * @param grp 集团代码（可选）
     * @param system 系统代码（可选）
     * @return 客户信息列表
     */
    public List<MasterData> getClientListByGroupAndSystem(String grp, String system, String client);

    boolean validateDuplicate(spilitConfigAr spilitConfigAr);
}
