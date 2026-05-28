package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.PositionUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * 支付安全用户Mapper接口
 * 
 * @author kongjie
 * @date 2025-05-19
 */
public interface PositionUserMapper extends BaseMapper<PositionUser>
{
    /**
     * 查询支付安全用户
     * 
     * @param id 支付安全用户主键
     * @return 支付安全用户
     */
    public PositionUser selectPositionUserById(String id);

    /**
     * 查询支付安全用户列表
     * 
     * @param positionUser 支付安全用户
     * @return 支付安全用户集合
     */
    public List<PositionUser> selectPositionUserList(PositionUser positionUser);

    /**
     * 新增支付安全用户
     * 
     * @param positionUser 支付安全用户
     * @return 结果
     */
    public int insertPositionUser(PositionUser positionUser);

    /**
     * 修改支付安全用户
     * 
     * @param positionUser 支付安全用户
     * @return 结果
     */
    public int updatePositionUser(PositionUser positionUser);

    /**
     * 删除支付安全用户
     * 
     * @param id 支付安全用户主键
     * @return 结果
     */
    public int deletePositionUserById(String id);

    /**
     * 批量删除支付安全用户
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePositionUserByIds(String[] ids);

    Integer checkUserExists(@Param("userCode")String userCode);

    List<String> selectPositionUser();

    List<String> selectPositionUserNew();

    void batchInsert(@Param("list") List<PositionUser> userList);

    void batchDeleteByUserCodes(@Param("userCodes") List<String> userCodes);
}
