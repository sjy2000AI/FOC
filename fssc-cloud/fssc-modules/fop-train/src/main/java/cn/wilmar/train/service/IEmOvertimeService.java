package cn.wilmar.train.service;

import com.baomidou.mybatisplus.extension.service.IService;
import cn.wilmar.train.domain.EmOvertime;

import java.util.List;

/**
 * 员工加班信息Service接口
 * 
 * @author shijunyi
 * @date 2024-04-25
 */
public interface IEmOvertimeService extends IService<EmOvertime>
{
    /**
     * 查询
     * 
     * @param ids 员工加班信息主键
     * @return 员工加班信息
     */
    public EmOvertime selectEmOvertimeByIds(Long ids);

    /**
     * 查询列表
     * 
     * @param emOvertime 员工加班信息
     * @return 员工加班信息集合
     */
    public List<EmOvertime> selectEmOvertimeList(EmOvertime emOvertime);

    /**
     * 新增
     * 
     * @param emOvertime 员工加班信息
     * @return 结果
     */
    public boolean insertEmOvertime(EmOvertime emOvertime);

    /**
     * 修改
     * 
     * @param emOvertime 员工加班信息
     * @return 结果
     */
    public boolean updateEmOvertime(EmOvertime emOvertime);

    /**
     * 批量删除
     * 
     * @param idss 需要删除的员工加班信息主键集合
     * @return 结果
     */
    public boolean deleteEmOvertimeByIdss(Long[] idss);

    /**
     * 删除信息
     * 
     * @param ids 员工加班信息主键
     * @return 结果
     */
    public boolean deleteEmOvertimeByIds(Long ids);

    /**
     * 导入
     *
     */
    public String importEmOvertime(List<EmOvertime> dataList, boolean updateSupport, String operName);
}
