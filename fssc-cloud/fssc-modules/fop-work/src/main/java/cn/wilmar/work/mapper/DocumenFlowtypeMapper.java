package cn.wilmar.work.mapper;

import cn.wilmar.work.domain.DocumenFlowtype;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * 流程类型主数据维护Mapper接口
 * 
 * @author shijunyi
 * @date 2024-12-23
 */
public interface DocumenFlowtypeMapper extends BaseMapper<DocumenFlowtype>
{
    /**
     * 查询流程类型主数据维护
     * 
     * @param id 流程类型主数据维护主键
     * @return 流程类型主数据维护
     */
    public DocumenFlowtype selectDocumenFlowtypeById(String id);

    /**
     * 查询流程类型主数据维护列表
     * 
     * @param documenFlowtype 流程类型主数据维护
     * @return 流程类型主数据维护集合
     */
    public List<DocumenFlowtype> selectDocumenFlowtypeList(DocumenFlowtype documenFlowtype);

    /**
     * 新增流程类型主数据维护
     * 
     * @param documenFlowtype 流程类型主数据维护
     * @return 结果
     */
    public int insertDocumenFlowtype(DocumenFlowtype documenFlowtype);

    /**
     * 修改流程类型主数据维护
     * 
     * @param documenFlowtype 流程类型主数据维护
     * @return 结果
     */
    public int updateDocumenFlowtype(DocumenFlowtype documenFlowtype);

    /**
     * 删除流程类型主数据维护
     * 
     * @param id 流程类型主数据维护主键
     * @return 结果
     */
    public int deleteDocumenFlowtypeById(String id);

    /**
     * 批量删除流程类型主数据维护
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteDocumenFlowtypeByIds(String[] ids);

    public List<DocumenFlowtype> selectAllFl();
}
