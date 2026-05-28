package cn.wilmar.work.service;

import java.util.List;
import java.util.Map;

import cn.wilmar.work.domain.AuditReflect;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 智能审核字段描述映射Service接口
 * 
 * @author kongjie
 * @date 2024-04-08
 */
public interface IAuditReflectService extends IService<AuditReflect>
{
    /**
     * 查询
     * 
     * @param id 智能审核字段描述映射主键
     * @return 智能审核字段描述映射
     */
    public AuditReflect selectAuditReflectById(String id);

    /**
     * 查询列表
     * 
     * @param auditReflect 智能审核字段描述映射
     * @return 智能审核字段描述映射集合
     */
    public long selectAuditReflectCount(AuditReflect auditReflect);
    public List<AuditReflect> selectAuditReflectList(AuditReflect auditReflect);

    /**
     * 新增
     * 
     * @param auditReflect 智能审核字段描述映射
     * @return 结果
     */
    public boolean insertAuditReflect(AuditReflect auditReflect);

    /**
     * 修改
     * 
     * @param auditReflect 智能审核字段描述映射
     * @return 结果
     */
    public boolean updateAuditReflect(AuditReflect auditReflect);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的智能审核字段描述映射主键集合
     * @return 结果
     */
    public boolean deleteAuditReflectByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 智能审核字段描述映射主键
     * @return 结果
     */
    public boolean deleteAuditReflectById(String id);

    /**
     * 导入
     *
     */
    public String importAuditReflect(List<AuditReflect> dataList, boolean updateSupport, String operName);

    /**
     * 查出映射表所有的数据并生成Map
     */
    public Map<String,String> parseReflectMap();
}
