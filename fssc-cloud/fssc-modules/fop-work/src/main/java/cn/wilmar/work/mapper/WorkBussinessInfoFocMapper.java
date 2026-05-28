package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.WorkBussinessInfoFoc;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * foc上线企业附件Mapper接口
 * 
 * @author shijunyi
 * @date 2026-01-26
 */
public interface WorkBussinessInfoFocMapper extends BaseMapper<WorkBussinessInfoFoc>
{
    /**
     * 查询foc上线企业附件
     * 
     * @param id foc上线企业附件主键
     * @return foc上线企业附件
     */
    public WorkBussinessInfoFoc selectWorkBussinessInfoFocById(String id);

    /**
     * 查询foc上线企业附件列表
     * 
     * @param workBussinessInfoFoc foc上线企业附件
     * @return foc上线企业附件集合
     */
    public List<WorkBussinessInfoFoc> selectWorkBussinessInfoFocList(WorkBussinessInfoFoc workBussinessInfoFoc);

    /**
     * 新增foc上线企业附件
     * 
     * @param workBussinessInfoFoc foc上线企业附件
     * @return 结果
     */
    public int insertWorkBussinessInfoFoc(WorkBussinessInfoFoc workBussinessInfoFoc);

    /**
     * 修改foc上线企业附件
     * 
     * @param workBussinessInfoFoc foc上线企业附件
     * @return 结果
     */
    public int updateWorkBussinessInfoFoc(WorkBussinessInfoFoc workBussinessInfoFoc);

    /**
     * 删除foc上线企业附件
     * 
     * @param id foc上线企业附件主键
     * @return 结果
     */
    public int deleteWorkBussinessInfoFocById(String id);

    /**
     * 批量删除foc上线企业附件
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteWorkBussinessInfoFocByIds(String[] ids);
}
