package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.AuditScreenToggle;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 审核结果界面切换Mapper接口
 * 
 * @author kongjie
 * @date 2024-01-29
 */
public interface AuditScreenToggleMapper extends BaseMapper<AuditScreenToggle>
{
    /**
     * 查询审核结果界面切换
     * 
     * @param id 审核结果界面切换主键
     * @return 审核结果界面切换
     */
    public AuditScreenToggle selectAuditScreenToggleById(String id);

    /**
     * 查询审核结果界面切换列表
     * 
     * @param auditScreenToggle 审核结果界面切换
     * @return 审核结果界面切换集合
     */
    public List<AuditScreenToggle> selectAuditScreenToggleList(AuditScreenToggle auditScreenToggle);

    /**
     * 新增审核结果界面切换
     * 
     * @param auditScreenToggle 审核结果界面切换
     * @return 结果
     */
    public int insertAuditScreenToggle(AuditScreenToggle auditScreenToggle);

    /**
     * 修改审核结果界面切换
     * 
     * @param auditScreenToggle 审核结果界面切换
     * @return 结果
     */
    public int updateAuditScreenToggle(AuditScreenToggle auditScreenToggle);

    /**
     * 删除审核结果界面切换
     * 
     * @param id 审核结果界面切换主键
     * @return 结果
     */
    public int deleteAuditScreenToggleById(String id);

    /**
     * 批量删除审核结果界面切换
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteAuditScreenToggleByIds(String[] ids);

    long selectAuditScreenToggleCount(AuditScreenToggle auditScreenToggle);
}
