package cn.wilmar.system.service;

import cn.wilmar.system.domain.RpaAccountInfo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 密钥管理Service接口
 *
 * @author shijunyi
 * @date 2024-03-21
 */

public interface IRpaAccountInfoService extends IService<RpaAccountInfo>
{
    /**
     * 查询
     *
     * @param id 密钥管理主键
     * @return 密钥管理
     */
    public RpaAccountInfo selectRpaAccountInfoById(String id);

    /**
     * 查询列表
     *
     * @param rpaAccountInfo 密钥管理
     * @return 密钥管理集合
     */
    public List<RpaAccountInfo> selectRpaAccountInfoList(RpaAccountInfo rpaAccountInfo);

    /**
     * 新增
     *
     * @param rpaAccountInfo 密钥管理
     * @return 结果
     */
    public int insertRpaAccountInfo(RpaAccountInfo rpaAccountInfo);

    /**
     * 修改
     *
     * @param rpaAccountInfo 密钥管理
     * @return 结果
     */
    public int updateRpaAccountInfo(RpaAccountInfo rpaAccountInfo);

    /**
     * 批量删除
     *
     * @param ids 需要删除的密钥管理主键集合
     * @return 结果
     */
    public boolean deleteRpaAccountInfoByIds(String[] ids);

    /**
     * 删除信息
     *
     * @param id 密钥管理主键
     * @return 结果
     */
    public boolean deleteRpaAccountInfoById(String id);

    /**
     * 导入
     *
     */
    public String importRpaAccountInfo(List<RpaAccountInfo> dataList, boolean updateSupport, String operName);
}
