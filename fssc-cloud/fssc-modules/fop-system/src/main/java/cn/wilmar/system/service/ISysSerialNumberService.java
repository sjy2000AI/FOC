package cn.wilmar.system.service;

import cn.wilmar.system.domain.SysSerialNumber;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 流水号生成器Service接口
 *
 * @author shijunyi
 * @date 2024-06-03
 */
public interface ISysSerialNumberService extends IService<SysSerialNumber>
{
    /**
     * 查询
     *
     * @param id 流水号生成器主键
     * @return 流水号生成器
     */
    public SysSerialNumber selectSysSerialNumberById(String id);

    /**
     * 查询列表
     *
     * @param sysSerialNumber 流水号生成器
     * @return 流水号生成器集合
     */
    public List<SysSerialNumber> selectSysSerialNumberList(SysSerialNumber sysSerialNumber);

    /**
     * 新增
     *
     * @param sysSerialNumber 流水号生成器
     * @return 结果
     */
    public boolean insertSysSerialNumber(SysSerialNumber sysSerialNumber);

    /**
     * 修改
     *
     * @param sysSerialNumber 流水号生成器
     * @return 结果
     */
    public boolean updateSysSerialNumber(SysSerialNumber sysSerialNumber);

    /**
     * 批量删除
     *
     * @param ids 需要删除的流水号生成器主键集合
     * @return 结果
     */
    public boolean deleteSysSerialNumberByIds(Long[] ids);

    /**
     * 删除信息
     *
     * @param id 流水号生成器主键
     * @return 结果
     */
    public boolean deleteSysSerialNumberById(Long id);

    /**
     * 导入
     *
     */
    public String importSysSerialNumber(List<SysSerialNumber> dataList, boolean updateSupport, String operName);

    String getCode(String modle) throws Exception;
}
