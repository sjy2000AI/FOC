package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.PositionUser;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 支付安全用户Service接口
 * 
 * @author kongjie
 * @date 2025-05-19
 */
public interface IPositionUserService extends IService<PositionUser>
{
    /**
     * 查询
     * 
     * @param id 支付安全用户主键
     * @return 支付安全用户
     */
    public PositionUser selectPositionUserById(String id);

    /**
     * 查询列表
     * 
     * @param positionUser 支付安全用户
     * @return 支付安全用户集合
     */
    public List<PositionUser> selectPositionUserList(PositionUser positionUser);

    /**
     * 新增
     * 
     * @param positionUser 支付安全用户
     * @return 结果
     */
    public boolean insertPositionUser(PositionUser positionUser);

    /**
     * 修改
     * 
     * @param positionUser 支付安全用户
     * @return 结果
     */
    public boolean updatePositionUser(PositionUser positionUser);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的支付安全用户主键集合
     * @return 结果
     */
    public boolean deletePositionUserByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 支付安全用户主键
     * @return 结果
     */
    public boolean deletePositionUserById(String id);

    /**
     * 导入
     *
     */
    public String importPositionUser(List<PositionUser> dataList, boolean updateSupport, String operName);

    public String updateDataList();
}
