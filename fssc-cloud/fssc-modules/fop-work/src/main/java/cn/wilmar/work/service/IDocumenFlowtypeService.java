package cn.wilmar.work.service;

import cn.wilmar.work.domain.DocumenFlowtype;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 流程类型主数据维护Service接口
 * 
 * @author shijunyi
 * @date 2024-12-23
 */
public interface IDocumenFlowtypeService extends IService<DocumenFlowtype>
{
    /**
     * 查询
     * 
     * @param id 流程类型主数据维护主键
     * @return 流程类型主数据维护
     */
    public DocumenFlowtype selectDocumenFlowtypeById(String id);

    /**
     * 查询列表
     * 
     * @param documenFlowtype 流程类型主数据维护
     * @return 流程类型主数据维护集合
     */
    public List<DocumenFlowtype> selectDocumenFlowtypeList(DocumenFlowtype documenFlowtype);

    /**
     * 新增
     * 
     * @param documenFlowtype 流程类型主数据维护
     * @return 结果
     */
    public boolean insertDocumenFlowtype(DocumenFlowtype documenFlowtype);

    /**
     * 修改
     * 
     * @param documenFlowtype 流程类型主数据维护
     * @return 结果
     */
    public boolean updateDocumenFlowtype(DocumenFlowtype documenFlowtype);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的流程类型主数据维护主键集合
     * @return 结果
     */
    public boolean deleteDocumenFlowtypeByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 流程类型主数据维护主键
     * @return 结果
     */
    public boolean deleteDocumenFlowtypeById(String id);

    /**
     * 导入
     *
     */
    public String importDocumenFlowtype(List<DocumenFlowtype> dataList, boolean updateSupport, String operName);

    public List<DocumenFlowtype> selectAllFl();
}
