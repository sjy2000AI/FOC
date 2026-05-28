package cn.wilmar.work.mapper;

import cn.wilmar.work.domain.DocumenBusinesstype;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * 业务类型主数据维护Mapper接口
 * 
 * @author shijunyi
 * @date 2024-12-23
 */
public interface DocumenBusinesstypeMapper extends BaseMapper<DocumenBusinesstype>
{
    /**
     * 查询业务类型主数据维护
     * 
     * @param id 业务类型主数据维护主键
     * @return 业务类型主数据维护
     */
    public DocumenBusinesstype selectDocumenBusinesstypeById(String id);

    /**
     * 查询业务类型主数据维护列表
     * 
     * @param documenBusinesstype 业务类型主数据维护
     * @return 业务类型主数据维护集合
     */
    public List<DocumenBusinesstype> selectDocumenBusinesstypeList(DocumenBusinesstype documenBusinesstype);

    /**
     * 新增业务类型主数据维护
     * 
     * @param documenBusinesstype 业务类型主数据维护
     * @return 结果
     */
    public int insertDocumenBusinesstype(DocumenBusinesstype documenBusinesstype);

    /**
     * 修改业务类型主数据维护
     * 
     * @param documenBusinesstype 业务类型主数据维护
     * @return 结果
     */
    public int updateDocumenBusinesstype(DocumenBusinesstype documenBusinesstype);

    /**
     * 删除业务类型主数据维护
     * 
     * @param id 业务类型主数据维护主键
     * @return 结果
     */
    public int deleteDocumenBusinesstypeById(String id);

    /**
     * 批量删除业务类型主数据维护
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteDocumenBusinesstypeByIds(String[] ids);

    public List<DocumenBusinesstype> selectAllBu();
}
