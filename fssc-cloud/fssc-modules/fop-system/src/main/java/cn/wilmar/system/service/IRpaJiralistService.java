package cn.wilmar.system.service;

import java.util.List;
import cn.wilmar.system.domain.RpaJiralist;
import com.atlassian.jira.rest.client.api.domain.Issue;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.datasource.annotation.RPA;

@RPA
/**
 * 问题分析Service接口
 *
 * @author kongjie
 * @date 2024-12-17
 */
public interface IRpaJiralistService extends IService<RpaJiralist>
{
    /**
     * 查询
     *
     * @param id 问题分析主键
     * @return 问题分析
     */
    public RpaJiralist selectRpaJiralistById(String id);

    /**
     * 查询列表
     *
     * @param rpaJiralist 问题分析
     * @return 问题分析集合
     */
    public List<RpaJiralist> selectRpaJiralistList(RpaJiralist rpaJiralist);

    /**
     * 新增
     *
     * @param rpaJiralist 问题分析
     * @return 结果
     */
    public boolean insertRpaJiralist(RpaJiralist rpaJiralist);

    /**
     * 修改
     *
     * @param rpaJiralist 问题分析
     * @return 结果
     */
    public boolean updateRpaJiralist(RpaJiralist rpaJiralist);

    /**
     * 批量删除
     *
     * @param ids 需要删除的问题分析主键集合
     * @return 结果
     */
    public int deleteRpaJiralistByIds(Long[] ids);

    /**
     * 删除信息
     *
     * @param id 问题分析主键
     * @return 结果
     */
    public boolean deleteRpaJiralistById(Long id);

    /**
     * 导入
     *
     */
    public String importRpaJiralist(List<RpaJiralist> dataList, boolean updateSupport, String operName);

    /**
     * 批量归档信息
     *
     * @param ids 需要归档的问题分析主键集合
     * @return 结果
     */
    public int pigeonholeRpaJiralistByIds(String[] ids);

    /**
     * 同步Jira数据
     */
    public void syncJiraIssues(String jql);


    public void judgeJiraNumber(Issue issue, RpaJiralist rpaJiralist);

//    /**
//     * 获取需要更新的数据
//     *
//     * @return 需要更新的 RpaJiralist 列表
//     */
//    List<RpaJiralist> getRpaJiralistForUpdate();
//
//    /**
//     * 更新 JIRA issues
//     */
//    void updateJiraIssues();
}
