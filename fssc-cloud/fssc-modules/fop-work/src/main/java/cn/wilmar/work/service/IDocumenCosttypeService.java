package cn.wilmar.work.service;

import cn.wilmar.work.domain.DocumenCosttype;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 费用小类主数据维护Service接口
 * 
 * @author shijunyi
 * @date 2024-12-23
 */
public interface IDocumenCosttypeService extends IService<DocumenCosttype>
{
    /**
     * 查询
     * 
     * @param id 费用小类主数据维护主键
     * @return 费用小类主数据维护
     */
    public DocumenCosttype selectDocumenCosttypeById(String id);

    /**
     * 查询列表
     * 
     * @param documenCosttype 费用小类主数据维护
     * @return 费用小类主数据维护集合
     */
    public List<DocumenCosttype> selectDocumenCosttypeList(DocumenCosttype documenCosttype);

    /**
     * 新增
     * 
     * @param documenCosttype 费用小类主数据维护
     * @return 结果
     */
    public boolean insertDocumenCosttype(DocumenCosttype documenCosttype);

    /**
     * 修改
     * 
     * @param documenCosttype 费用小类主数据维护
     * @return 结果
     */
    public boolean updateDocumenCosttype(DocumenCosttype documenCosttype);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的费用小类主数据维护主键集合
     * @return 结果
     */
    public boolean deleteDocumenCosttypeByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 费用小类主数据维护主键
     * @return 结果
     */
    public boolean deleteDocumenCosttypeById(String id);

    /**
     * 导入
     *
     */
    public String importDocumenCosttype(List<DocumenCosttype> dataList, boolean updateSupport, String operName);

    public List<DocumenCosttype> selectAllCo();
}
