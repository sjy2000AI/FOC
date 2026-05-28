package cn.wilmar.work.mapper;

import cn.wilmar.work.domain.DocumenCosttype;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * 费用小类主数据维护Mapper接口
 * 
 * @author shijunyi
 * @date 2024-12-23
 */
public interface DocumenCosttypeMapper extends BaseMapper<DocumenCosttype>
{
    /**
     * 查询费用小类主数据维护
     * 
     * @param id 费用小类主数据维护主键
     * @return 费用小类主数据维护
     */
    public DocumenCosttype selectDocumenCosttypeById(String id);

    /**
     * 查询费用小类主数据维护列表
     * 
     * @param documenCosttype 费用小类主数据维护
     * @return 费用小类主数据维护集合
     */
    public List<DocumenCosttype> selectDocumenCosttypeList(DocumenCosttype documenCosttype);

    /**
     * 新增费用小类主数据维护
     * 
     * @param documenCosttype 费用小类主数据维护
     * @return 结果
     */
    public int insertDocumenCosttype(DocumenCosttype documenCosttype);

    /**
     * 修改费用小类主数据维护
     * 
     * @param documenCosttype 费用小类主数据维护
     * @return 结果
     */
    public int updateDocumenCosttype(DocumenCosttype documenCosttype);

    /**
     * 删除费用小类主数据维护
     * 
     * @param id 费用小类主数据维护主键
     * @return 结果
     */
    public int deleteDocumenCosttypeById(String id);

    /**
     * 批量删除费用小类主数据维护
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteDocumenCosttypeByIds(String[] ids);

    public List<DocumenCosttype> selectAllCo();
}
