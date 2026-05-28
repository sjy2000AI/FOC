package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.FlawpendingInput;
import cn.wilmar.work.domain.dto.FlawpendingInputDTO;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 瑕疵导入Service接口
 * 
 * @author lujunda
 * @date 2025-05-28
 */
public interface IFlawpendingInputService extends IService<FlawpendingInput>
{
    /**
     * 查询
     * 
     * @param id 瑕疵导入主键
     * @return 瑕疵导入
     */
    public FlawpendingInput selectFlawpendingInputById(String id);

    /**
     * 查询列表
     * 
     * @param flawpendingInput 瑕疵导入
     * @return 瑕疵导入集合
     */
    public List<FlawpendingInput> selectFlawpendingInputList(FlawpendingInput flawpendingInput);

    /**
     * 查询列表(导出）
     *
     * @param flawpendingInput 瑕疵导入
     * @return 瑕疵导入集合
     */
    public List<FlawpendingInput> selectFlawpendingInputListEx(FlawpendingInput flawpendingInput);

    /**
     * 新增
     * 
     * @param flawpendingInput 瑕疵导入
     * @return 结果
     */
    public boolean insertFlawpendingInput(FlawpendingInput flawpendingInput);

    /**
     * 修改
     * 
     * @param flawpendingInput 瑕疵导入
     * @return 结果
     */
    public boolean updateFlawpendingInput(FlawpendingInput flawpendingInput);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的瑕疵导入主键集合
     * @return 结果
     */
    public boolean deleteFlawpendingInputByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 瑕疵导入主键
     * @return 结果
     */
    public boolean deleteFlawpendingInputById(String id);

    /**
     * 导入
     *
     */
    public String importFlawpendingInput(List<FlawpendingInput> dataList, boolean updateSupport, String operName);

    int countByDocumentNumbers(List<String> excelDocNumbers);

    /**
     * 提交瑕疵数据进入流程
     *
     * @param list 数据列表
     * @return 结果
     */
    boolean submitFlaw(List<FlawpendingInput> list);


    int batchUpdateFlawpendingInputsFromDTO(List<FlawpendingInputDTO> dtoList);

    boolean removeByDocumentNumbers(List<String> documentNumbers);

    /**
     * 验证瑕疵导入数据
     *
     * @param dataList 需要验证的数据列表
     */
    public void validateFlawpendingInputData(List<FlawpendingInput> dataList);

    /**
     * 检查是否存在已完结的瑕疵
     * @param documentNumber 业务单据号
     * @param currentNodeId 当前节点ID
     * @return 是否存在已完结的瑕疵
     */
    boolean checkFinishedFlaw(String documentNumber, String currentNodeId, String flawPushTimes);

    /**
     * 提交瑕疵数据进入流程(新)
     *
     * @param list 数据列表
     * @return 结果
     */
    boolean submitFlawNew(List<FlawpendingInput> list);
}
