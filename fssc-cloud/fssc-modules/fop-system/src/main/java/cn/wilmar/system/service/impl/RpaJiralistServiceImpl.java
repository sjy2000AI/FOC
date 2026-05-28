package cn.wilmar.system.service.impl;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

import cn.hutool.json.JSONException;
import cn.hutool.json.JSONObject;
import cn.wilmar.system.service.IRpaJiralistService;
import com.atlassian.jira.rest.client.api.AuthenticationHandler;
import com.atlassian.jira.rest.client.api.JiraRestClientFactory;
import com.atlassian.jira.rest.client.api.domain.Operations;
import com.atlassian.jira.rest.client.api.domain.SearchResult;
import com.atlassian.httpclient.api.HttpClient;
import com.atlassian.jira.rest.client.auth.BasicHttpAuthenticationHandler;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.atlassian.util.concurrent.Promise;
import org.apache.http.impl.client.HttpClientBuilder;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.system.mapper.RpaJiralistMapper;
import cn.wilmar.system.domain.RpaJiralist;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.atlassian.jira.rest.client.api.JiraRestClient;
import com.atlassian.jira.rest.client.api.domain.Issue;
import com.atlassian.jira.rest.client.api.domain.input.FieldInput;
import com.atlassian.jira.rest.client.api.domain.input.IssueInput;
import com.atlassian.jira.rest.client.api.domain.input.IssueInputBuilder;
import com.atlassian.jira.rest.client.internal.async.AsynchronousJiraRestClientFactory;
import java.time.ZoneId;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.Credentials;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.client.CredentialsProvider;
import org.springframework.beans.factory.annotation.Value;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * 问题分析Service业务层处理
 *
 * @author kongjie  11
 * @date 2024-12-17
 */
@Service
public class RpaJiralistServiceImpl extends ServiceImpl<RpaJiralistMapper, RpaJiralist> implements IRpaJiralistService
{
    @Autowired
    private RpaJiralistMapper rpaJiralistMapper;

//    @Value("${rpa.url}")
//    private URI jiraServerUri;

//    @Value("${rpa.username}")
//    private String username;

    @Value("${rpajira.password}")
    private String password;

    private static final Logger log = LoggerFactory.getLogger(RpaJiralistServiceImpl.class);
    //根据单号是否存在决定是更新还是新增
    @Override
    public void judgeJiraNumber(Issue issue, RpaJiralist rpaJiralist) {
        QueryWrapper<RpaJiralist> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("jira_number", issue.getKey());

        // 使用list查询替代getOne，避免TooManyResultsException异常
        List<RpaJiralist> existingList = this.list(queryWrapper);
        RpaJiralist existingRpaJiralist = existingList.isEmpty() ? null : existingList.get(0);

        if (existingRpaJiralist == null) {
            rpaJiralist.setUpdateBy(null);
            rpaJiralist.setUpdateTime(null);
            insertRpaJiralist(rpaJiralist);
        } else {
            rpaJiralist.setId(existingRpaJiralist.getId());
            rpaJiralist.setUpdateBy("FOC_SYSTEM");
            updateRpaJiralist(rpaJiralist);
        }
    }


    // 从页面获取jira数据
    public void syncJiraIssues(String  jql) {
        try {
            URI jiraServerUri = new URI("https://jira.wilmarapps.com/");
            String username = "liwanfeng@wilmar.cn";

            // 使用 AsynchronousJiraRestClientFactory 和 BasicHttpAuthenticationHandler 创建 JiraRestClient
            AuthenticationHandler authenticationHandler = new BasicHttpAuthenticationHandler(username, password);
            JiraRestClientFactory factory = new AsynchronousJiraRestClientFactory();
            JiraRestClient restClient = factory.create(jiraServerUri, authenticationHandler);
            jql=jql.toString();
            // 调整时间范围条件
            if(jql == null) {
                jql = "project = CNEPM \n" +
                        "AND assignee in (currentUser(),  \"wangyiting1@cn.wilmar-intl.com\", \"zhangchuncheng@cn.wilmar-intl.com\")\n" +
                        "AND (created   >= 2025-02-01 and  created  <= 2025-02-28 or (resolved >= 2025-02-01 and resolved <= 2025-02-28))\n" +
                        " ORDER BY summary ASC, updated DESC";
            }
            int startAt = 0;
            int maxResults = 30; // 减少每次请求的数据量
            boolean hasMoreResults = true;

            while (hasMoreResults) {
                try {
                    Promise<SearchResult> searchResultPromise = restClient.getSearchClient().searchJql(jql, maxResults, startAt, null);
                    SearchResult searchResult = searchResultPromise.claim();
                    Iterable<Issue> issues = searchResult.getIssues();

                    // 将 Iterable 转换为 List
                    List<Issue> issueList = StreamSupport.stream(issues.spliterator(), false).collect(Collectors.toList());

//                    log.info("Fetched {} issues starting from index {}", issueList.size(), startAt);

                    for (Issue issue : issues) {
                        RpaJiralist rpaJiralist = new RpaJiralist();

                        // 截断 module_desc 的长度
                        String moduleDesc = issue.getDescription();
                        if (moduleDesc != null && moduleDesc.length() > 255) {
                            moduleDesc = StringUtils.substring(moduleDesc, 0, 255);
                        }
                        rpaJiralist.setModuleDesc(moduleDesc);

                        // 检查 resolution 是否为 null
                        String resolutionString = (issue.getResolution() != null) ? issue.getResolution().toString() : "No resolution available";
                        rpaJiralist.setSolutionAnalysis(resolutionString);

                        Operations operations = issue.getOperations();
                        if (operations != null) {
                            String operationsString = operations.toString();
                            // 使用 operationsString 进行后续操作
                        } else {
                            // 处理 operations 为 null 的情况
                            String operationsString = "No operations available";
                            // 使用 operationsString 进行后续操作
                        }
                        rpaJiralist.setRemark(issue.getPriority().getName());
                        rpaJiralist.setReasonOverview(issue.getSummary());
                        rpaJiralist.setFollowUper(issue.getAssignee() != null ? issue.getAssignee().getDisplayName() : null);
                        rpaJiralist.setJiraCreateBy(issue.getReporter().getDisplayName());
                        rpaJiralist.setJiraState(issue.getStatus().getName());
                        rpaJiralist.setJiraNumber(issue.getKey());
                        rpaJiralist.setProjectName(issue.getProject().getName());
                        rpaJiralist.setIssueType(issue.getIssueType().getName());
                        rpaJiralist.setCreateBy("FOC_SYSTEM");
//                        rpaJiralist.setSystemModule(issue.getField("customfield_10405").toString());
                        // 获取字段的字符串表示
                        String fieldValue = issue.getField("customfield_10405").toString();
                        // 提取出实际的 JSON 部分（去掉外层的键值对）
                        int startIndex = fieldValue.indexOf("{\"self");
                        if (startIndex != -1) {
                            String jsonString = fieldValue.substring(startIndex);
                            // 解析 JSON 字符串
                            JSONObject jsonObject = new JSONObject(jsonString);
                            String systemModuleValue = jsonObject.getStr("value");
                            // 设置值到 rpaJiralist 中
                            rpaJiralist.setSystemModule(systemModuleValue);
                        } else {
                            //不符合则赋空值
                            rpaJiralist.setSystemModule(null);
                        }
                        //人名
                        rpaJiralist.setAssigneeName(issue.getAssignee() != null ? issue.getAssignee().getDisplayName() : null);
                        //将邮箱
                        rpaJiralist.setAssignee(issue.getAssignee() != null ? issue.getAssignee().getName() : null);
                        rpaJiralist.setJiraStartTime(LocalDateTime.ofInstant(Instant.ofEpochMilli(issue.getCreationDate().getMillis()), ZoneId.systemDefault()));

                        // endtime 判断是否为空
                        DateTime dueDate = issue.getDueDate();
                        if (dueDate != null) {
                            rpaJiralist.setJiraCloseTime(LocalDateTime.ofInstant(Instant.ofEpochMilli(dueDate.getMillis()), ZoneId.systemDefault()));
                            rpaJiralist.setJiraEndTime(LocalDateTime.ofInstant(Instant.ofEpochMilli(dueDate.getMillis()), ZoneId.systemDefault()));
                        } else {
                            rpaJiralist.setJiraCloseTime(null);
                            rpaJiralist.setJiraEndTime(null);
                        }

                        // 将 DateTime 转化成 LocalDateTime
                        rpaJiralist.setJiraCreateTime(LocalDateTime.ofInstant(Instant.ofEpochMilli(issue.getCreationDate().getMillis()), ZoneId.systemDefault()));

                        // Check if the issue already exists in the database
                        judgeJiraNumber(issue, rpaJiralist);
                    }

                    // 检查是否还有更多结果
                    if (searchResult.getTotal() > startAt + maxResults) {
                        startAt += maxResults;
                    } else {
                        hasMoreResults = false;
                    }
                } catch (Exception e) {
                    log.error("Unexpected error: ", e);
                    // Handle other exceptions as needed
                }
            }

            restClient.close();
        } catch (URISyntaxException e) {
            log.error("URI syntax error: ", e);
        } catch (Exception e) {
            log.error("Unexpected error: ", e);
        }
    }



    /**
     * 根据id查询
     *
     * @param id 问题分析主键
     * @return 问题分析
     */
    @Override
    public RpaJiralist selectRpaJiralistById(String id) {
//        LambdaQueryWrapper<RpaJiralist> wrapper = new LambdaQueryWrapper<>();
//        wrapper.eq(RpaJiralist::getId, id)
//            .orderByDesc(RpaJiralist::getCreateTime)
//            .last("limit 1");
//        return rpaJiralistMapper.selectOne(wrapper);
        RpaJiralist rpaJiralist = rpaJiralistMapper.selectRpaJiralistById(id);
        return rpaJiralist;
    }

    /**
     * 查询列表
     *
     * @param rpaJiralist 问题分析
     * @return 问题分析
     */
    @Override
    public List<RpaJiralist> selectRpaJiralistList(RpaJiralist rpaJiralist) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<RpaJiralist> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(rpaJiralist.getXxx()), RpaJiralist::getXxx, rpaJiralist.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return rpaJiralistMapper.selectRpaJiralistList(rpaJiralist);
    }

    /**
     * 新增
     *
     * @param rpaJiralist 问题分析
     * @return 结果
     */
    @Override
    public boolean insertRpaJiralist(RpaJiralist rpaJiralist) {
        return super.saveOrUpdate(rpaJiralist);
    }

    /**
     * 修改
     *
     * @param rpaJiralist 问题分析
     * @return 结果
     */
    @Override
    public boolean updateRpaJiralist(RpaJiralist rpaJiralist)
    {
        return super.saveOrUpdate(rpaJiralist);
    }

    /**
     * 批量删除
     *
     * @param ids 需要删除的问题分析主键
     * @return 结果
     */
    @Override
    public int deleteRpaJiralistByIds(Long[] ids)
    {
//        return super.removeBatchByIds(Arrays.asList(ids));
        return rpaJiralistMapper.deleteRpaJiralistByIds(ids);
    }

    /**
     * 删除单个
     *
     * @param id 问题分析主键
     * @return 结果
     */
    @Override
    public boolean deleteRpaJiralistById(Long id)
    {
        return super.removeById(id);
    }

    /**
     * 导入
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Transactional
    public String importRpaJiralist(List<RpaJiralist> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //mp批量插入，使用事务
        try{
            super.saveBatch(dataList);
            return "excel导入成功！";
        }catch(Exception e){
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }

    /**
     * 批量归档
     *
     * @param ids 需要归档的问题分析主键
     * @return 结果
     */
    @Override
    public int pigeonholeRpaJiralistByIds(String[] ids) {
        return rpaJiralistMapper.pigeonholeRpaJiralistByIds(ids);
    }

//    /**
//     * 根据查询条件检索数据
//     *
//     * @param
//     * @return 结果
//     */
//    @Override
//    public List<RpaJiralist> getRpaJiralistForUpdate() {
//        // 这里可以根据需要添加查询条件，例如只获取状态为“待更新”的数据
//        QueryWrapper<RpaJiralist> queryWrapper = new QueryWrapper<>();
//        // queryWrapper.eq("status", "待更新");
//        return rpaJiralistMapper.selectList(queryWrapper);
//    }
}
