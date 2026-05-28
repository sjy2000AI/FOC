package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.AuditScreenToggle;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 审核结果界面切换Service接口
 * 
 * @author kongjie
 * @date 2024-01-29
 */
public interface IAuditScreenToggleService extends IService<AuditScreenToggle>
{
    /**
     * 查询
     * 
     * @param id 审核结果界面切换主键
     * @return 审核结果界面切换
     */
    public AuditScreenToggle selectAuditScreenToggleById(String id);

    /**
     * 查询列表
     * 
     * @param auditScreenToggle 审核结果界面切换
     * @return 审核结果界面切换集合
     */
    public long selectAuditScreenToggleCount(AuditScreenToggle auditScreenToggle);
    public List<AuditScreenToggle> selectAuditScreenToggleList(AuditScreenToggle auditScreenToggle);

    /**
     * 新增
     * 
     * @param auditScreenToggle 审核结果界面切换
     * @return 结果
     */
    public boolean insertAuditScreenToggle(AuditScreenToggle auditScreenToggle);

    /**
     * 修改
     * 
     * @param auditScreenToggle 审核结果界面切换
     * @return 结果
     */
    public boolean updateAuditScreenToggle(AuditScreenToggle auditScreenToggle);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的审核结果界面切换主键集合
     * @return 结果
     */
    public boolean deleteAuditScreenToggleByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 审核结果界面切换主键
     * @return 结果
     */
    public boolean deleteAuditScreenToggleById(String id);

    /**
     * 导入
     *
     */
    public String importAuditScreenToggle(List<AuditScreenToggle> dataList, boolean updateSupport, String operName);
}
