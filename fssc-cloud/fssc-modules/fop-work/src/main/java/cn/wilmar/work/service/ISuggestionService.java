package cn.wilmar.work.service;

import cn.wilmar.flowable.api.domain.vo.FlowTodoVo;
import cn.wilmar.work.domain.Suggestion;
import cn.wilmar.work.domain.vo.SuggestionVo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.web.page.TableDataInfo;

import java.util.List;
import java.util.Optional;

/**
 * 我的申请Service接口
 *
 * @author shijunyi
 * @date 2025-09-18
 */
public interface ISuggestionService extends IService<Suggestion> {
    /**
     * 查询
     *
     * @param id 我的申请主键
     * @return 我的申请
     */
    public Suggestion selectSuggestionById(String id);

    /**
     * 查询修改
     *
     * @param suggestionNumber 我的申请主键
     * @return 我的申请
     */
    public Suggestion selectSuggestionBySu(String suggestionNumber);

    /**
     * 查询列表
     *
     * @param suggestion 我的申请
     * @return 我的申请集合
     */
    public List<Suggestion> selectSuggestionList(Suggestion suggestion);

    /**
     * 查询列表（瑕疵）
     *
     * @param suggestion 我的申请
     * @return 我的申请集合
     */
    public List<Suggestion> selectSuggestionListFlaw(Suggestion suggestion);

    /**
     * 新增
     *
     * @param suggestion 我的申请
     * @return 结果
     */


    /**
     * 修改
     *
     * @param suggestion 我的申请
     * @return 结果
     */
    public boolean updateSuggestion(Suggestion suggestion);


    public boolean updateSuggestionDic(Suggestion suggestion);

    /**
     * 修改直接发起（带用户信息参数）
     *
     * @param suggestion          我的申请
     * @param actionDomainAccount 操作用户域账号
     * @return 结果
     */
    boolean updateSuggestionDic(Suggestion suggestion, String actionDomainAccount);

    /**
     * 删除信息
     *
     * @param id 我的申请主键
     * @return 结果
     */
    public boolean deleteSuggestionById(String id, String deletedReason);

    /**
     * 导入
     */
    public String importSuggestion(List<Suggestion> dataList, boolean updateSupport, String operName);

    /**
     * 删除附件
     */
    void delFile(String id);


    /**
     * 新增直接提交
     *
     * @param suggestion 我的申请
     * @return 结果
     */
    public boolean insertSuggestionTrue(Suggestion suggestion);

    /**
     * 新增直接提交（带用户信息参数）
     *
     * @param suggestion 我的申请
     * @param userHrId   用户域账号
     * @return 结果
     */
    boolean insertSuggestionTrue(Suggestion suggestion, String userHrId);

    TableDataInfo<FlowTodoVo> todoListByRequestId(String targetRequestId);

    boolean changeFocStatus(String flowInstanceId);

    Optional<Suggestion> queryFlowInstanceId(String flowInstanceId);

    /**
     * 查询我的申请列表(质量抽检)
     *
     * @param suggestion 建议对象
     * @return 建议集合
     */
    List<Suggestion> selectSuggestionListQua(Suggestion suggestion);


    /**
     * 查询改善建议报表列表
     *
     * @param suggestion 建议对象
     * @return 建议集合
     */
    List<Suggestion> selectSuggestionReportList(Suggestion suggestion);

    /**
     * 导出改善建议报表列表
     *
     * @param suggestion 建议对象
     * @return 建议 VO 集合
     */
    List<SuggestionVo> selectSuggestionReportListVo(Suggestion suggestion);

    Suggestion insertSuggestion(Suggestion suggestion);
}
