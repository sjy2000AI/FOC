package cn.wilmar.system.service;

import java.util.List;
import cn.wilmar.system.domain.MdataSuSchedule;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.datasource.annotation.AIORPA;

@AIORPA
/**
 * SU客服排班Service接口
 * 
 * @author lujunda
 * @date 2025-09-24
 */
public interface IMdataSuScheduleService extends IService<MdataSuSchedule>
{
    /**
     * 查询
     * 
     * @param id SU客服排班主键
     * @return SU客服排班
     */
    public MdataSuSchedule selectMdataSuScheduleById(String id);

    /**
     * 查询列表
     * 
     * @param mdataSuSchedule SU客服排班
     * @return SU客服排班集合
     */
    public List<MdataSuSchedule> selectMdataSuScheduleList(MdataSuSchedule mdataSuSchedule);

    /**
     * 新增
     * 
     * @param mdataSuSchedule SU客服排班
     * @return 结果
     */
    public boolean insertMdataSuSchedule(MdataSuSchedule mdataSuSchedule);

    /**
     * 修改
     * 
     * @param mdataSuSchedule SU客服排班
     * @return 结果
     */
    public boolean updateMdataSuSchedule(MdataSuSchedule mdataSuSchedule);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的SU客服排班主键集合
     * @return 结果
     */
    public boolean deleteMdataSuScheduleByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id SU客服排班主键
     * @return 结果
     */
    public boolean deleteMdataSuScheduleById(String id);

    /**
     * 导入
     *
     */
    public String importMdataSuSchedule(List<MdataSuSchedule> dataList, boolean updateSupport, String operName);

    /**
     * 调用存储过程GetAll_Suscedule
     *
     * @param ids ID数组
     * @return 结果
     */
    public int planSuscedule(String[] ids);
}
