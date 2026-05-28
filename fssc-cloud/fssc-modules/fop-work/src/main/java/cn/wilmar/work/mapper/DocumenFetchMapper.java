package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.DocumenFetch;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 分单规则Mapper接口
 * 
 * @author kongjie
 * @date 2024-01-14
 */
public interface DocumenFetchMapper extends BaseMapper<DocumenFetch>
{
    /**
     * 查询分单规则
     * 
     * @param id 分单规则主键
     * @return 分单规则
     */
    public DocumenFetch selectDocumenFetchById(String id);


    /**
     * 查询工号
     *
     * @param cont 分单规则主键
     * @return 分单规则
     */
    public DocumenFetch selectDocumenFetchByContent(String cont);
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
     * 删除分单规则
     * 
     * @param id 分单规则主键
     * @return 结果
     */
    public int deleteDocumenFetchById(String id);

    /**
     * 批量删除分单规则
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteDocumenFetchByIds(String[] ids);

}
