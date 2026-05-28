package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.WorkBussinessInfoFoc;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * foc上线企业附件Service接口
 * 
 * @author shijunyi
 * @date 2026-01-26
 */
public interface IWorkBussinessInfoFocService extends IService<WorkBussinessInfoFoc>
{
    /**
     * 查询
     * 
     * @param id foc上线企业附件主键
     * @return foc上线企业附件
     */
    public WorkBussinessInfoFoc selectWorkBussinessInfoFocById(String id);

    /**
     * 查询列表
     * 
     * @param workBussinessInfoFoc foc上线企业附件
     * @return foc上线企业附件集合
     */
    public List<WorkBussinessInfoFoc> selectWorkBussinessInfoFocList(WorkBussinessInfoFoc workBussinessInfoFoc);

    /**
     * 新增
     * 
     * @param workBussinessInfoFoc foc上线企业附件
     * @return 结果
     */
    public boolean insertWorkBussinessInfoFoc(WorkBussinessInfoFoc workBussinessInfoFoc);

    /**
     * 修改
     * 
     * @param workBussinessInfoFoc foc上线企业附件
     * @return 结果
     */
    public boolean updateWorkBussinessInfoFoc(WorkBussinessInfoFoc workBussinessInfoFoc);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的foc上线企业附件主键集合
     * @return 结果
     */
    public boolean deleteWorkBussinessInfoFocByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id foc上线企业附件主键
     * @return 结果
     */
    public boolean deleteWorkBussinessInfoFocById(String id);

    /**
     * 导入
     *
     */
    public String importWorkBussinessInfoFoc(List<WorkBussinessInfoFoc> dataList, boolean updateSupport, String operName);
}
