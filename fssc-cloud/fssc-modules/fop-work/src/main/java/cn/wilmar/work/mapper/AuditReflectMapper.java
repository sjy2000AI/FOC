package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.AuditReflect;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 智能审核字段描述映射Mapper接口
 * 
 * @author kongjie
 * @date 2024-04-08
 */
public interface AuditReflectMapper extends BaseMapper<AuditReflect>
{
    /**
     * 查询智能审核字段描述映射
     * 
     * @param id 智能审核字段描述映射主键
     * @return 智能审核字段描述映射
     */
    public AuditReflect selectAuditReflectById(String id);

    /**
     * 查询智能审核字段描述映射列表
     * 
     * @param auditReflect 智能审核字段描述映射
     * @return 智能审核字段描述映射集合
     */
    public List<AuditReflect> selectAuditReflectList(AuditReflect auditReflect);

    /**
     * 新增智能审核字段描述映射
     * 
     * @param auditReflect 智能审核字段描述映射
     * @return 结果
     */
    public int insertAuditReflect(AuditReflect auditReflect);

    /**
     * 修改智能审核字段描述映射
     * 
     * @param auditReflect 智能审核字段描述映射
     * @return 结果
     */
    public int updateAuditReflect(AuditReflect auditReflect);

    /**
     * 删除智能审核字段描述映射
     * 
     * @param id 智能审核字段描述映射主键
     * @return 结果
     */
    public int deleteAuditReflectById(String id);

    /**
     * 批量删除智能审核字段描述映射
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteAuditReflectByIds(String[] ids);

    long selectAuditReflectCount(AuditReflect auditReflect);
}
