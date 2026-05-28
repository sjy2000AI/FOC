package cn.wilmar.system.mapper;

import cn.wilmar.system.domain.RpaAccountInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * 密钥管理Mapper接口
 *
 * @author shijunyi
 * @date 2024-03-21
 */
public interface RpaAccountInfoMapper extends BaseMapper<RpaAccountInfo>
{
    /**
     * 查询密钥管理
     *
     * @param id 密钥管理主键
     * @return 密钥管理
     */
    public RpaAccountInfo selectRpaAccountInfoById(String id);

    /**
     * 查询密钥管理列表
     *
     * @param rpaAccountInfo 密钥管理
     * @return 密钥管理集合
     */
    public List<RpaAccountInfo> selectRpaAccountInfoList(RpaAccountInfo rpaAccountInfo);

    /**
     * 新增密钥管理
     *
     * @param rpaAccountInfo 密钥管理
     * @return 结果
     */
    public int insertRpaAccountInfo(RpaAccountInfo rpaAccountInfo);

    /**
     * 修改密钥管理
     *
     * @param rpaAccountInfo 密钥管理
     * @return 结果
     */
    public int updateRpaAccountInfo(RpaAccountInfo rpaAccountInfo);

    /**
     * 删除密钥管理
     *
     * @param id 密钥管理主键
     * @return 结果
     */
    public int deleteRpaAccountInfoById(String id);

    /**
     * 批量删除密钥管理
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteRpaAccountInfoByIds(String[] ids);

    List<RpaAccountInfo> selectNoticeListBycode(RpaAccountInfo rpaAccountInfo);

    List<RpaAccountInfo> selectNoticeListBydept(RpaAccountInfo rpaAccountInfo);
}
