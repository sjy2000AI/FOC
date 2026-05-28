package cn.wilmar.work.mapper;

import java.util.List;
import java.util.Map;

import cn.wilmar.work.domain.FlawpendingInput;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * 瑕疵导入Mapper接口
 * 
 * @author lujunda
 * @date 2025-05-28
 */
public interface FlawpendingInputMapper extends BaseMapper<FlawpendingInput>
{
    /**
     * 查询瑕疵导入
     * 
     * @param id 瑕疵导入主键
     * @return 瑕疵导入
     */
    public FlawpendingInput selectFlawpendingInputById(String id);

    /**
     * 查询瑕疵导入列表
     * 
     * @param flawpendingInput 瑕疵导入
     * @return 瑕疵导入集合
     */
    public List<FlawpendingInput> selectFlawpendingInputList(FlawpendingInput flawpendingInput);

    /**
     * 查询瑕疵导入列表（导出）
     *
     * @param flawpendingInput 瑕疵导入
     * @return 瑕疵导入集合
     */
    public List<FlawpendingInput> selectFlawpendingInputListEx(FlawpendingInput flawpendingInput);

    /**
     * 新增瑕疵导入
     * 
     * @param flawpendingInput 瑕疵导入
     * @return 结果
     */
    public int insertFlawpendingInput(FlawpendingInput flawpendingInput);

    /**
     * 修改瑕疵导入
     * 
     * @param flawpendingInput 瑕疵导入
     * @return 结果
     */
    public int updateFlawpendingInput(FlawpendingInput flawpendingInput);

    /**
     * 删除瑕疵导入
     * 
     * @param id 瑕疵导入主键
     * @return 结果
     */
    public int deleteFlawpendingInputById(String id);

    /**
     * 批量删除瑕疵导入
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteFlawpendingInputByIds(String[] ids);

    int countByDocumentNumbers(@Param("documentNumbers") List<String> excelDocNumbers);

    void callGetDocumentXC(@Param("documentNumber") String documentNumber,
                           @Param("currentNodeId") String currentNodeId, @Param("flawPushTimes") String flawPushTimes);

    Map<String, Object> callGetDocumentXCCommit(@Param("docNo") String docNo,@Param("currentUserCode") String currentUserCode,@Param("nodeId") String nodeId);

    int checkDocumentNumber(@Param("documentNumber")String documentNumber);

    int checkName(@Param("loopName")String loopName);

    int checkDetail(@Param("loopDetail")String loopDetail);

    void batchInsert(@Param("list")List<FlawpendingInput> processedList);

    void deleteFlawpendingInputByDo(String oldNum);

    List<String> getNode(String documentNumber);

    void deleteFlawpendingInputDo(@Param("documentNumber") String documentNumber,@Param("currentNodeId") String currentNodeId,@Param("username") String username);


    /**
     * 调用存储过程 getDocument_XC_commit_Cschma
     *
     * @param documentNumber 单据号
     * @param userCode 用户代码
     * @param currentNodeId 当前节点ID
     */
    void callGetDocumentXCCommitCschma(@Param("documentNumber") String documentNumber, @Param("userCode") String userCode, @Param("currentNodeId") String currentNodeId, @Param("flawPushTimes") String flawPushTimes);
}
