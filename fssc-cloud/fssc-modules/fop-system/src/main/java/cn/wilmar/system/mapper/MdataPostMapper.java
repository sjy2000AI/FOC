package cn.wilmar.system.mapper;

import java.util.List;
import cn.wilmar.system.domain.MdataPost;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * SU客服排班Mapper接口
 * 
 * @author lujunda
 * @date 2025-09-28
 */
public interface MdataPostMapper extends BaseMapper<MdataPost>
{
    /**
     * 查询SU客服排班
     * 
     * @param id SU客服排班主键
     * @return SU客服排班
     */
    public MdataPost selectMdataPostById(String id);

    /**
     * 查询SU客服排班列表
     * 
     * @param mdataPost SU客服排班
     * @return SU客服排班集合
     */
    public List<MdataPost> selectMdataPostList(MdataPost mdataPost);

    /**
     * 新增SU客服排班
     * 
     * @param mdataPost SU客服排班
     * @return 结果
     */
    public int insertMdataPost(MdataPost mdataPost);

    /**
     * 修改SU客服排班
     * 
     * @param mdataPost SU客服排班
     * @return 结果
     */
    public int updateMdataPost(MdataPost mdataPost);

    /**
     * 删除SU客服排班
     * 
     * @param id SU客服排班主键
     * @return 结果
     */
    public int deleteMdataPostById(String id);

    /**
     * 批量删除SU客服排班
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteMdataPostByIds(String[] ids);
}
