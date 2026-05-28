package cn.wilmar.train.service;

import java.util.List;
import cn.wilmar.train.domain.ReturnRate;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 退单率Service接口
 * 
 * @author shijunyi
 * @date 2024-05-10
 */
public interface IReturnRateService extends IService<ReturnRate>
{
    /**
     * 查询
     * 
     * @param id 退单率主键
     * @return 退单率
     */
    public ReturnRate selectReturnRateById(String id);

    /**
     * 查询列表
     * 
     * @param returnRate 退单率
     * @return 退单率集合
     */
    public List<ReturnRate> selectReturnRateList(ReturnRate returnRate);

    /**
     * 新增
     * 
     * @param returnRate 退单率
     * @return 结果
     */
    public boolean insertReturnRate(ReturnRate returnRate);

    /**
     * 修改
     * 
     * @param returnRate 退单率
     * @return 结果
     */
    public boolean updateReturnRate(ReturnRate returnRate);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的退单率主键集合
     * @return 结果
     */
    public boolean deleteReturnRateByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 退单率主键
     * @return 结果
     */
    public boolean deleteReturnRateById(String id);

    /**
     * 导入
     *
     */
    public String importReturnRate(List<ReturnRate> dataList, boolean updateSupport, String operName);
}
