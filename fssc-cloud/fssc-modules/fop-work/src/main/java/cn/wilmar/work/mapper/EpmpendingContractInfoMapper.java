package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.EpmpendingContractInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * epm传送合同Mapper接口
 * 
 * @author lujunda
 * @date 2025-01-24
 */
public interface EpmpendingContractInfoMapper extends BaseMapper<EpmpendingContractInfo>
{
    /**
     * 查询epm传送合同
     * 
     * @param id epm传送合同主键
     * @return epm传送合同
     */
    public EpmpendingContractInfo selectEpmpendingContractInfoById(String id);

    /**
     * 查询epm传送合同列表
     * 
     * @param epmpendingContractInfo epm传送合同
     * @return epm传送合同集合
     */
    public List<EpmpendingContractInfo> selectEpmpendingContractInfoList(EpmpendingContractInfo epmpendingContractInfo);

    /**
     * 新增epm传送合同
     * 
     * @param epmpendingContractInfo epm传送合同
     * @return 结果
     */
    public int insertEpmpendingContractInfo(EpmpendingContractInfo epmpendingContractInfo);

    /**
     * 修改epm传送合同
     * 
     * @param epmpendingContractInfo epm传送合同
     * @return 结果
     */
    public int updateEpmpendingContractInfo(EpmpendingContractInfo epmpendingContractInfo);

    /**
     * 删除epm传送合同
     * 
     * @param id epm传送合同主键
     * @return 结果
     */
    public int deleteEpmpendingContractInfoById(String id);

    /**
     * 批量删除epm传送合同
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteEpmpendingContractInfoByIds(String[] ids);

    List<EpmpendingContractInfo> getFiles(@Param("documentNumber") String documentNumber, @Param("pushTimes") Integer pushTimes);

    int checkName(@Param("documentNumber") String documentNumber, @Param("pushTimes") Integer pushTimes);
}
