package cn.wilmar.system.mapper;

import java.util.List;
import cn.wilmar.system.domain.SysSerialNumber;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 流水号生成器Mapper接口
 * 
 * @author shijunyi
 * @date 2024-06-03
 */
public interface SysSerialNumberMapper extends BaseMapper<SysSerialNumber>
{
    /**
     * 查询流水号生成器
     * 
     * @param id 流水号生成器主键
     * @return 流水号生成器
     */
    public SysSerialNumber selectSysSerialNumberById(Long id);

    /**
     * 查询流水号生成器列表
     * 
     * @param sysSerialNumber 流水号生成器
     * @return 流水号生成器集合
     */
    public List<SysSerialNumber> selectSysSerialNumberList(SysSerialNumber sysSerialNumber);

    /**
     * 新增流水号生成器
     * 
     * @param sysSerialNumber 流水号生成器
     * @return 结果
     */
    public int insertSysSerialNumber(SysSerialNumber sysSerialNumber);

    /**
     * 修改流水号生成器
     * 
     * @param sysSerialNumber 流水号生成器
     * @return 结果
     */
    public int updateSysSerialNumber(SysSerialNumber sysSerialNumber);

    /**
     * 删除流水号生成器
     * 
     * @param id 流水号生成器主键
     * @return 结果
     */
    public int deleteSysSerialNumberById(Long id);

    /**
     * 批量删除流水号生成器
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteSysSerialNumberByIds(Long[] ids);
}
