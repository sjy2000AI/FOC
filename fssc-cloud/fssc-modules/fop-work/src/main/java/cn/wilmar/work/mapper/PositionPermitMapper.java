package cn.wilmar.work.mapper;

import cn.wilmar.work.domain.PositionPermit;
import cn.wilmar.work.domain.vo.TypePost;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.common.core.web.domain.AjaxResult;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 岗位权限Mapper接口
 * 
 * @author kongjie
 * @date 2023-11-21
 */
public interface PositionPermitMapper extends BaseMapper<PositionPermit>
{
    /**
     * 查询岗位权限
     * 
     * @param id 岗位权限主键
     * @return 岗位权限
     */
    public PositionPermit selectPositionPermitById(String id);

    /**
     * 查询岗位权限列表
     * 
     * @param positionPermit 岗位权限
     * @return 岗位权限集合
     */
    public List<PositionPermit> selectPositionPermitList(PositionPermit positionPermit);

    /**
     * 新增岗位权限
     * 
     * @param positionPermit 岗位权限
     * @return 结果
     */
    public int insertPositionPermit(PositionPermit positionPermit);

    /**
     * 修改岗位权限
     * 
     * @param positionPermit 岗位权限
     * @return 结果
     */
    public int updatePositionPermit(PositionPermit positionPermit);

    /**
     * 删除岗位权限
     * 
     * @param id 岗位权限主键
     * @return 结果
     */
    public int deletePositionPermitById(String id);

    /**
     * 批量删除岗位权限
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePositionPermitByIds(String[] ids);

    /**
     * 查询某位用户的所有主岗、跨岗、兼岗
     * @author KongJie
     */
    public List<TypePost> selectTypePostListByUserCode(String userCode);
    public List<TypePost> selectTypePostListByUserCode1(String userCode,String keyword,String type);

    void deletePositionPermitByUsercode(String userCode);

    int insertBatch(@Param("permitList") List<PositionPermit> permitList);

    int zhu_delete(@Param("usercode") String usercode, @Param("postcode") String postcode, @Param("ids") String[] ids,@Param("userName") String userName);

    List<PositionPermit> selectPositionPermitListExport(PositionPermit positionPermit);

    void updatepermit(@Param("userCode") String userCode);

     int checkName(@Param("userCode")String userCode,@Param("postDesc") String postDesc);

    List<PositionPermit> selectByUserCodeAndPostCode(@Param("userCode")String userCode,@Param("postCode") String postCode);

    int deleteByUserCodeAndPostIds(@Param("userCode") String userCode, @Param("postCode") String postCode, @Param("postDescs") List<String> postDescs);
}
