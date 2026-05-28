package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.EpmpendingContractInfo;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * epm传送合同Service接口
 * 
 * @author lujunda
 * @date 2025-01-24
 */
public interface IEpmpendingContractInfoService extends IService<EpmpendingContractInfo>
{
    /**
     * 查询
     * 
     * @param id epm传送合同主键
     * @return epm传送合同
     */
    public EpmpendingContractInfo selectEpmpendingContractInfoById(String id);

    /**
     * 查询列表
     * 
     * @param epmpendingContractInfo epm传送合同
     * @return epm传送合同集合
     */
    public List<EpmpendingContractInfo> selectEpmpendingContractInfoList(EpmpendingContractInfo epmpendingContractInfo);

    /**
     * 新增
     * 
     * @param epmpendingContractInfo epm传送合同
     * @return 结果
     */
    public boolean insertEpmpendingContractInfo(EpmpendingContractInfo epmpendingContractInfo);

    /**
     * 修改
     * 
     * @param epmpendingContractInfo epm传送合同
     * @return 结果
     */
    public boolean updateEpmpendingContractInfo(EpmpendingContractInfo epmpendingContractInfo);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的epm传送合同主键集合
     * @return 结果
     */
    public boolean deleteEpmpendingContractInfoByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id epm传送合同主键
     * @return 结果
     */
    public boolean deleteEpmpendingContractInfoById(String id);

    /**
     * 导入
     *
     */
    public String importEpmpendingContractInfo(List<EpmpendingContractInfo> dataList, boolean updateSupport, String operName);

    List<EpmpendingContractInfo> getFiles(String documentNumber, Integer pushTimes);

    boolean isContractInfoExists(EpmpendingContractInfo epmpendingContractInfo);
}
