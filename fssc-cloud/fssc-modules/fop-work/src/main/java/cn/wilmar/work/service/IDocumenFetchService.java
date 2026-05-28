package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.DocumenFetch;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 分单规则Service接口
 * 
 * @author kongjie
 * @date 2024-01-14
 */
public interface IDocumenFetchService extends IService<DocumenFetch>
{
    /**
     * 查询分单规则
     * 
     * @param id 分单规则主键
     * @return 分单规则
     */
    public DocumenFetch selectDocumenFetchById(String id);


    /**
     * 查询号码
     *
     * @param Cont 分单规则主键
     * @return 分单规则
     */
    public DocumenFetch selectDocumenFetchByContent(String Cont);

    /**
     * 查询分单规则列表
     * 
     * @param documenFetch 分单规则
     * @return 分单规则集合
     */
    public List<DocumenFetch> selectDocumenFetchList(DocumenFetch documenFetch);

    /**
     * 新增分单规则
     * 
     * @param documenFetch 分单规则
     * @return 结果
     */
    public int insertDocumenFetch(DocumenFetch documenFetch);

    /**
     * 修改分单规则
     * 
     * @param documenFetch 分单规则
     * @return 结果
     */
    public int updateDocumenFetch(DocumenFetch documenFetch);

    /**
     * 批量删除分单规则
     * 
     * @param ids 需要删除的分单规则主键集合
     * @return 结果
     */
    public int deleteDocumenFetchByIds(String[] ids);

    /**
     * 删除分单规则信息
     * 
     * @param id 分单规则主键
     * @return 结果
     */
    public int deleteDocumenFetchById(String id);

    /**
     * 导入分单规则
     *
     */
    public String importDocumenFetch(List<DocumenFetch> dataList, boolean updateSupport, String operName);
}
