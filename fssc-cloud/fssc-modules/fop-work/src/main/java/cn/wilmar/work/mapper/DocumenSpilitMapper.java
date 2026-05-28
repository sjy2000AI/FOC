package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.DocumenSpilit;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.common.core.web.domain.AjaxResult;
import org.apache.ibatis.annotations.Param;

/**
 * 分单规则Mapper接口
 *
 * @author kongjie
 * @date 2024-01-14
 */
public interface DocumenSpilitMapper extends BaseMapper<DocumenSpilit>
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
    public int updateDocumenSpilit(@Param("documenSpilit")DocumenSpilit documenSpilit, @Param("costClass")String costClass);

    /**
     * 删除分单规则
     *
     * @param id 分单规则主键
     * @return 结果
     */
    public int deleteDocumenSpilitById(String id);

    /**
     * 批量删除分单规则
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteDocumenSpilitByIds(@Param("id") String[] ids,@Param("username") String username);

    int doSplit(@Param("documentNumber") String documentNumber, @Param("pushTimes") Integer pushTimes);

    List<String> selectDistinctDocuNumber();

    List<String> selectDocuNumberByIds(String ids);

    List<String> getCost(String secondId);

    public int deleteDocumenSpilitByCo(@Param("secondId") String secondId, @Param("costClass") String costClass,@Param("username") String username);

    int updateIsDeletedByUserCode(@Param("userCode") String userCode);

    int updateBackIsDeletedByUserCode(@Param("userCode")String userCode);

    String getColum(@Param("data")String data);
}
