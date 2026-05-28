package cn.wilmar.system.mapper;

import java.util.List;
import cn.wilmar.system.domain.MdataSuSchedule;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * SU客服排班Mapper接口
 * 
 * @author lujunda
 * @date 2025-09-24
 */
public interface MdataSuScheduleMapper extends BaseMapper<MdataSuSchedule>
{
    /**
     * 查询SU客服排班
     * 
     * @param id SU客服排班主键
     * @return SU客服排班
     */
    public MdataSuSchedule selectMdataSuScheduleById(String id);

    /**
     * 查询SU客服排班列表
     * 
     * @param mdataSuSchedule SU客服排班
     * @return SU客服排班集合
     */
    public List<MdataSuSchedule> selectMdataSuScheduleList(MdataSuSchedule mdataSuSchedule);

    /**
     * 新增SU客服排班
     * 
     * @param mdataSuSchedule SU客服排班
     * @return 结果
     */
    public int insertMdataSuSchedule(MdataSuSchedule mdataSuSchedule);

    /**
     * 修改SU客服排班
     * 
     * @param mdataSuSchedule SU客服排班
     * @return 结果
     */
    public int updateMdataSuSchedule(MdataSuSchedule mdataSuSchedule);

    /**
     * 删除SU客服排班
     * 
     * @param id SU客服排班主键
     * @return 结果
     */
    public int deleteMdataSuScheduleById(String id);

    /**
     * 批量删除SU客服排班
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteMdataSuScheduleByIds(String[] ids);

    /**
     * 调用存储过程 GetAll_Suscedule
     *
     * @param nickName 用户昵称
     * @param id ID
     * @return 结果
     */
    public void planSuscedule(@Param("nickName") String nickName, @Param("id") String id);
}
