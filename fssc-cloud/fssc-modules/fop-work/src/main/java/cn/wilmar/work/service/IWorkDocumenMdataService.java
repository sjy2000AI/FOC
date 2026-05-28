package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.WorkDocumenMdata;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 单据类型主数据Service接口
 * 
 * @author kongjie
 * @date 2024-01-25
 */
public interface IWorkDocumenMdataService extends IService<WorkDocumenMdata>
{

    public List<WorkDocumenMdata> listByDocumentTypeCodes(List<String> documentTypeCodes);

    /**
     * 查询
     * 
     * @param id 单据类型主数据主键
     * @return 单据类型主数据
     */
    public WorkDocumenMdata selectWorkDocumenMdataById(String id);

    /**
     * 查询单据类型描述
     *
     * @param id 单据类型主数据主键
     * @return 单据类型主数据
     */
    public WorkDocumenMdata selectWorkDocumenMdataByCode(String documentTypeCode);


    /**
     * 查询列表
     * 
     * @param workDocumenMdata 单据类型主数据
     * @return 单据类型主数据集合
     */
    public List<WorkDocumenMdata> selectWorkDocumenMdataList(WorkDocumenMdata workDocumenMdata);

    /**
     * 新增
     * 
     * @param workDocumenMdata 单据类型主数据
     * @return 结果
     */
    public boolean insertWorkDocumenMdata(WorkDocumenMdata workDocumenMdata);

    /**
     * 修改
     * 
     * @param workDocumenMdata 单据类型主数据
     * @return 结果
     */
    public boolean updateWorkDocumenMdata(WorkDocumenMdata workDocumenMdata);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的单据类型主数据主键集合
     * @return 结果
     */
    public boolean deleteWorkDocumenMdataByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 单据类型主数据主键
     * @return 结果
     */
    public boolean deleteWorkDocumenMdataById(String id);

    /**
     * 导入
     *
     */
    public String importWorkDocumenMdata(List<WorkDocumenMdata> dataList, boolean updateSupport, String operName);

    /**
     * 根据foc单据编码查询epm单据编码
     */
    public String getEpmRawCode(String focCode) throws Exception;

    /**
     * 获取所有单据类型描述列表
     *
     * @return 单据类型描述列表
     */
    public List<String> getAllDocumentTypes();

}
