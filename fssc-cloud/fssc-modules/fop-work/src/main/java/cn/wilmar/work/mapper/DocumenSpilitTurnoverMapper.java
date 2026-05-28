package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.DocumenSpilitTurnover;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 分单日志Mapper接口
 * 
 * @author shijunyi
 * @date 2025-05-13
 */
public interface DocumenSpilitTurnoverMapper extends BaseMapper<DocumenSpilitTurnover>
{
    /**
     * 查询分单日志
     * 
     * @param id 分单日志主键
     * @return 分单日志
     */
    public DocumenSpilitTurnover selectDocumenSpilitTurnoverById(Long id);

    /**
     * 查询分单日志列表
     * 
     * @param documenSpilitTurnover 分单日志
     * @return 分单日志集合
     */
    public List<DocumenSpilitTurnover> selectDocumenSpilitTurnoverList(DocumenSpilitTurnover documenSpilitTurnover);

    /**
     * 新增分单日志
     * 
     * @param documenSpilitTurnover 分单日志
     * @return 结果
     */
    public int insertDocumenSpilitTurnover(DocumenSpilitTurnover documenSpilitTurnover);

    /**
     * 修改分单日志
     * 
     * @param documenSpilitTurnover 分单日志
     * @return 结果
     */
    public int updateDocumenSpilitTurnover(DocumenSpilitTurnover documenSpilitTurnover);

    /**
     * 删除分单日志
     * 
     * @param id 分单日志主键
     * @return 结果
     */
    public int deleteDocumenSpilitTurnoverById(Long id);

    /**
     * 批量删除分单日志
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteDocumenSpilitTurnoverByIds(Long[] ids);
}
