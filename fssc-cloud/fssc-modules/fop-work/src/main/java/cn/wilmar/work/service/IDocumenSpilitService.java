package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.DocumenSpilit;
import cn.wilmar.work.domain.DocumenSpilitCopy;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.web.domain.AjaxResult;

/**
 * 分单规则Service接口
 *
 * @author kongjie
 * @date 2024-01-14
 */
public interface IDocumenSpilitService extends IService<DocumenSpilit>
{
    /**
     * 查询分单规则
     *
     * @param id 分单规则主键
     * @return 分单规则
     */
    public DocumenSpilit selectDocumenSpilitById(String id);

    /**
     * 查询分单规则列表
     *
     * @param documenSpilit 分单规则
     * @return 分单规则集合
     */
    public List<DocumenSpilit> selectDocumenSpilitList(DocumenSpilit documenSpilit);

    /**
     * 新增分单规则
     *
     * @param documenSpilit 分单规则
     * @return 结果
     */
    public int insertDocumenSpilit(DocumenSpilit documenSpilit);

    /**
     * 修改分单规则
     *
     * @param documenSpilit 分单规则
     * @return 结果
     */
    public int updateDocumenSpilit(DocumenSpilit documenSpilit,String s);

    /**
     * 批量删除分单规则
     *
     * @param ids 需要删除的分单规则主键集合
     * @return 结果
     */
    public int deleteDocumenSpilitByIds(String[] ids,String username);

    /**
     * 删除分单规则信息
     *
     * @param id 分单规则主键
     * @return 结果
     */
    public int deleteDocumenSpilitById(String id);

    /**
     * 导入分单规则
     *
     */
    public String importDocumenSpilit(List<DocumenSpilit> dataList, boolean updateSupport, String operName);

    String doSplit(String ids) throws Exception;

    List<String> getCost(String secondId);

    public int deleteDocumenSpilitByCo(String secondId, String s,String username);

    int updateIsDeletedByUserCode(String userCode);

    int updateBackIsDeletedByUserCode(String userCode);

    void updateDocumentTypeDesc(String documentTypeCode, String documentTypeDesc);

    DocumenSpilit getBySecondIdAndCostClass(String secondId, String s);

    String getColum(String data);

}
