package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.DocumenSpilitTurnover;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 分单日志Service接口
 * 
 * @author shijunyi
 * @date 2025-05-13
 */
public interface IDocumenSpilitTurnoverService extends IService<DocumenSpilitTurnover>
{
    /**
     * 查询
     * 
     * @param id 分单日志主键
     * @return 分单日志
     */
    public DocumenSpilitTurnover selectDocumenSpilitTurnoverById(Long id);

    /**
     * 查询列表
     * 
     * @param documenSpilitTurnover 分单日志
     * @return 分单日志集合
     */
    public List<DocumenSpilitTurnover> selectDocumenSpilitTurnoverList(DocumenSpilitTurnover documenSpilitTurnover);

    /**
     * 新增
     * 
     * @param documenSpilitTurnover 分单日志
     * @return 结果
     */
    public boolean insertDocumenSpilitTurnover(DocumenSpilitTurnover documenSpilitTurnover);

    /**
     * 修改
     * 
     * @param documenSpilitTurnover 分单日志
     * @return 结果
     */
    public boolean updateDocumenSpilitTurnover(DocumenSpilitTurnover documenSpilitTurnover);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的分单日志主键集合
     * @return 结果
     */
    public boolean deleteDocumenSpilitTurnoverByIds(Long[] ids);

    /**
     * 删除信息
     * 
     * @param id 分单日志主键
     * @return 结果
     */
    public boolean deleteDocumenSpilitTurnoverById(Long id);

    /**
     * 导入
     *
     */
    public String importDocumenSpilitTurnover(List<DocumenSpilitTurnover> dataList, boolean updateSupport, String operName);
}
