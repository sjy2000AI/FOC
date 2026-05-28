package cn.wilmar.system.mapper;

import java.util.List;
import cn.wilmar.system.domain.RpaMarketInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * 卖场信息Mapper接口
 * 
 * @author shijunyi
 * @date 2024-08-12
 */
public interface RpaMarketInfoMapper extends BaseMapper<RpaMarketInfo>
{
    /**
     * 查询卖场信息
     * 
     * @param id 卖场信息主键
     * @return 卖场信息
     */
    public RpaMarketInfo selectRpaMarketInfoById(String id);

    /**
     * 查询卖场信息列表
     * 
     * @param rpaMarketInfo 卖场信息
     * @return 卖场信息集合
     */
    public List<RpaMarketInfo> selectRpaMarketInfoList(RpaMarketInfo rpaMarketInfo);

    /**
     * 新增卖场信息
     * 
     * @param rpaMarketInfo 卖场信息
     * @return 结果
     */
    public int insertRpaMarketInfo(RpaMarketInfo rpaMarketInfo);

    /**
     * 修改卖场信息
     * 
     * @param rpaMarketInfo 卖场信息
     * @return 结果
     */
    public int updateRpaMarketInfo(RpaMarketInfo rpaMarketInfo);

    /**
     * 删除卖场信息
     * 
     * @param id 卖场信息主键
     * @return 结果
     */
    public int deleteRpaMarketInfoById(String id);

    /**
     * 批量删除卖场信息
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteRpaMarketInfoByIds(String[] ids);

    List<RpaMarketInfo> selectRpaConfigBydept(RpaMarketInfo rpaMarketInfo);

    List<RpaMarketInfo> selectRpaConfigByname(RpaMarketInfo rpaMarketInfo);

}
