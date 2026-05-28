package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.Suggestion;
import cn.wilmar.work.domain.SuggestionInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 我的申请Mapper接口
 * 
 * @author shijunyi
 * @date 2025-09-18
 */
public interface SuggestionMapper extends BaseMapper<Suggestion>
{
    /**
     * 查询我的申请
     * 
     * @param id 我的申请主键
     * @return 我的申请
     */
    public Suggestion selectSuggestionById(String id);

    /**
     * 查询我的申请列表
     * 
     * @param suggestion 我的申请
     * @return 我的申请集合
     */
    public List<Suggestion> selectSuggestionList(Suggestion suggestion);

    /**
     * 查询我的申请列表(瑕疵）
     *
     * @param suggestion 我的申请
     * @return 我的申请集合
     */
    public List<Suggestion> selectSuggestionListFlaw(Suggestion suggestion);

    /**
     * 新增我的申请
     * 
     * @param suggestion 我的申请
     * @return 结果
     */
    public int insertSuggestion(Suggestion suggestion);

    /**
     * 修改我的申请
     * 
     * @param suggestion 我的申请
     * @return 结果
     */
    public int updateSuggestion(Suggestion suggestion);

    /**
     * 删除我的申请
     * 
     * @param id 我的申请主键
     * @return 结果
     */
    public int deleteSuggestionById(String id);

    /**
     * 批量删除我的申请
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteSuggestionByIds(String[] ids);

    void addFile(SuggestionInfo suggestion);

    List<SuggestionInfo> getInfos(String suggestionNumber);

    void delFile(String id);

    //计数
    int selectSuggestionListCount(Suggestion suggestion);

    //
    List<Suggestion> selectSuggestionListDept(Suggestion suggestion);

    List<Suggestion> selectSuggestionListNon(Suggestion suggestion);
}
