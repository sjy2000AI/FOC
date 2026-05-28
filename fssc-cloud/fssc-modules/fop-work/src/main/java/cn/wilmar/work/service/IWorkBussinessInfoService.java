package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.WorkBussinessInfo;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 上线企业附件Service接口
 * 
 * @author shijunyi
 * @date 2026-01-26
 */
public interface IWorkBussinessInfoService extends IService<WorkBussinessInfo>
{
    /**
     * 查询
     * 
     * @param id 上线企业附件主键
     * @return 上线企业附件
     */
    public WorkBussinessInfo selectWorkBussinessInfoById(String id);

    /**
     * 查询列表
     * 
     * @param workBussinessInfo 上线企业附件
     * @return 上线企业附件集合
     */
    public List<WorkBussinessInfo> selectWorkBussinessInfoList(WorkBussinessInfo workBussinessInfo);

    /**
     * 新增
     * 
     * @param workBussinessInfo 上线企业附件
     * @return 结果
     */
    public boolean insertWorkBussinessInfo(WorkBussinessInfo workBussinessInfo);

    /**
     * 修改
     * 
     * @param workBussinessInfo 上线企业附件
     * @return 结果
     */
    public boolean updateWorkBussinessInfo(WorkBussinessInfo workBussinessInfo);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的上线企业附件主键集合
     * @return 结果
     */
    public boolean deleteWorkBussinessInfoByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 上线企业附件主键
     * @return 结果
     */
    public boolean deleteWorkBussinessInfoById(String id);

    /**
     * 导入
     *
     */
    public String importWorkBussinessInfo(List<WorkBussinessInfo> dataList, boolean updateSupport, String operName);
}
