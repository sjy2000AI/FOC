package cn.wilmar.system.service;

import java.util.List;
import cn.wilmar.system.domain.RpaMarketInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.domain.R;

/**
 * 卖场信息Service接口
 * 
 * @author shijunyi
 * @date 2024-08-12
 */
public interface IRpaMarketInfoService extends IService<RpaMarketInfo>
{
    /**
     * 查询
     * 
     * @param id 卖场信息主键
     * @return 卖场信息
     */
    public RpaMarketInfo selectRpaMarketInfoById(String id);

    /**
     * 查询列表
     * 
     * @param rpaMarketInfo 卖场信息
     * @return 卖场信息集合
     */
    public List<RpaMarketInfo> selectRpaMarketInfoList(RpaMarketInfo rpaMarketInfo);

    /**
     * 新增
     * 
     * @param rpaMarketInfo 卖场信息
     * @return 结果
     */
    public int insertRpaMarketInfo(RpaMarketInfo rpaMarketInfo);

    /**
     * 修改
     * 
     * @param rpaMarketInfo 卖场信息
     * @return 结果
     */
    public int updateRpaMarketInfo(RpaMarketInfo rpaMarketInfo);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的卖场信息主键集合
     * @return 结果
     */
    public boolean deleteRpaMarketInfoByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 卖场信息主键
     * @return 结果
     */
    public boolean deleteRpaMarketInfoById(String id);

    /**
     * 导入
     *
     */
    public String importRpaMarketInfo(List<RpaMarketInfo> dataList, boolean updateSupport, String operName);

    R copy(String id);
}
