package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.WorkFirstpageLayout;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 首页个人配置Mapper接口
 * 
 * @author lujunda
 * @date 2026-04-15
 */
public interface WorkFirstpageLayoutMapper extends BaseMapper<WorkFirstpageLayout>
{
    /**
     * 查询首页个人配置
     * 
     * @param id 首页个人配置主键
     * @return 首页个人配置
     */
    public WorkFirstpageLayout selectWorkFirstpageLayoutById(String id);

    /**
     * 查询首页个人配置列表
     * 
     * @param workFirstpageLayout 首页个人配置
     * @return 首页个人配置集合
     */
    public List<WorkFirstpageLayout> selectWorkFirstpageLayoutList(WorkFirstpageLayout workFirstpageLayout);

    /**
     * 新增首页个人配置
     * 
     * @param workFirstpageLayout 首页个人配置
     * @return 结果
     */
    public int insertWorkFirstpageLayout(WorkFirstpageLayout workFirstpageLayout);

    /**
     * 修改首页个人配置
     * 
     * @param workFirstpageLayout 首页个人配置
     * @return 结果
     */
    public int updateWorkFirstpageLayout(WorkFirstpageLayout workFirstpageLayout);

    /**
     * 删除首页个人配置
     * 
     * @param id 首页个人配置主键
     * @return 结果
     */
    public int deleteWorkFirstpageLayoutById(String id);

    /**
     * 批量删除首页个人配置
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteWorkFirstpageLayoutByIds(String[] ids);
}
