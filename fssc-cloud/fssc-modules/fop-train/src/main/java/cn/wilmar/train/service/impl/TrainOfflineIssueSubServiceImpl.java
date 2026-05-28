package cn.wilmar.train.service.impl;

import cn.wilmar.train.domain.SendDate;
import cn.wilmar.train.domain.TrainOfflineIssue;
import cn.wilmar.train.domain.TrainOfflineIssueSub;
import cn.wilmar.train.mapper.TrainOfflineIssueMapper;
import cn.wilmar.train.mapper.TrainOfflineIssueSubMapper;
import cn.wilmar.train.service.ITrainOfflineIssueSubService;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

/**
 * 我的培训通知Service业务层处理
 *
 * @author shijunyi
 * @date 2024-07-15
 */
@Service
public class TrainOfflineIssueSubServiceImpl extends ServiceImpl<TrainOfflineIssueSubMapper, TrainOfflineIssueSub> implements ITrainOfflineIssueSubService
{
    @Autowired
    private TrainOfflineIssueSubMapper trainOfflineIssueSubMapper;

    @Autowired
    private TrainOfflineIssueMapper trainOfflineIssueMapper;
    @Resource
    private RemoteFopSystemService remoteFopSystemService;
    private static final Logger log = LoggerFactory.getLogger(TrainOfflineIssueSubServiceImpl.class);

    /**
     * 根据id查询
     *
     * @param id 我的培训通知主键
     * @return 我的培训通知
     */
    @Slave
    @Override
    public TrainOfflineIssueSub selectTrainOfflineIssueSubById(String id) {
        TrainOfflineIssueSub trainOfflineIssueSub =trainOfflineIssueSubMapper.selectTrainOfflineIssueSubById(id);
        if (trainOfflineIssueSub !=null){
            String tranid =trainOfflineIssueSub.getTrainId();
            if(tranid !=null){
                TrainOfflineIssue trainOfflineIssue =trainOfflineIssueMapper.selectTrainOfflineIssueByTrainId(tranid);
                String idtrain =trainOfflineIssue.getId();
                if(idtrain != null){
                    trainOfflineIssueSub.setTrainOfflineIssueInfos(trainOfflineIssueMapper.getFileDatas(idtrain));
                }
            }
        }
        return trainOfflineIssueSub;
    }

    /**
     * 查询列表
     *
     * @param trainOfflineIssueSub 我的培训通知
     * @return 我的培训通知
     */
    @Slave
    @Override
    public List<TrainOfflineIssueSub> selectTrainOfflineIssueSubList(TrainOfflineIssueSub trainOfflineIssueSub) {
        if (FopSecurityUtils.isAdmin(FopSecurityUtils.getUserId())) {
            return trainOfflineIssueSubMapper.selectTrainOfflineIssueSubList(trainOfflineIssueSub);
        }else {
            String username = FopSecurityUtils.getUsername();
            FopSysUser sysUser = remoteFopSystemService.getUserByUsername(username, SecurityConstants.INNER).getData();
            String userCode =sysUser.getUserCode();
            trainOfflineIssueSub.setUserCode(userCode);
            return trainOfflineIssueSubMapper.selectNoticeListByUser(trainOfflineIssueSub);
        }
    }

    /**
     * 新增
     *
     * @param trainOfflineIssueSub 我的培训通知
     * @return 结果
     */
    @Override
    public boolean insertTrainOfflineIssueSub(TrainOfflineIssueSub trainOfflineIssueSub) {
        trainOfflineIssueSub.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(trainOfflineIssueSub);
    }

    /**
     * 修改
     *
     * @param trainOfflineIssueSub 我的培训通知
     * @return 结果
     */
    @Override
    public boolean updateTrainOfflineIssueSub(TrainOfflineIssueSub trainOfflineIssueSub)
    {
        trainOfflineIssueSub.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(trainOfflineIssueSub);
    }

    /**
     * 批量删除
     *
     * @param ids 需要删除的我的培训通知主键
     * @return 结果
     */
    @Override
    public boolean deleteTrainOfflineIssueSubByIds(Long[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     *
     * @param id 我的培训通知主键
     * @return 结果
     */
    @Override
    public boolean deleteTrainOfflineIssueSubById(Long id)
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
    public String importTrainOfflineIssueSub(List<TrainOfflineIssueSub> dataList, boolean updateSupport, String operName)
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
     * 发布培训至个人
     *
     */
    @Override
    public void sendDatas(String trainId, String lecturer, String names) {
        JSONArray objects = JSONObject.parseArray(names);
        for (int i = 0; i < objects.size(); i++) {
            Object o = objects.get(i);
            String string = o.toString();
            TrainOfflineIssueSub trainOfflineIssueSub = new TrainOfflineIssueSub();
            trainOfflineIssueSub.setUserCode(string);
            R<FopSysUser> wuxSysUser = remoteFopSystemService.getUserByUserCode(string, SecurityConstants.INNER);
            String nickname =wuxSysUser.getData().getNickName();
            if(nickname.equals(lecturer)){
                trainOfflineIssueSub.setRole("讲师");
                trainOfflineIssueSub.setSubState("3");
                trainOfflineIssueSub.setAttendName(nickname);
            }else{
                trainOfflineIssueSub.setRole("参训人");
                trainOfflineIssueSub.setSubState("1");
                trainOfflineIssueSub.setAttendName(nickname);
            }
            trainOfflineIssueSub.setTrainId(trainId);
            insertTrainOfflineIssueSub(trainOfflineIssueSub);
        }
    }

    /**
     * 参与培训
     *
     */
    @Override
    public void sendDate(SendDate sendDate) {
        List<String> ids = sendDate.getIds();
        for (String id : ids) {
            TrainOfflineIssueSub issueSub =trainOfflineIssueSubMapper.selectTrainOfflineIssueSubById(id);
            String state =issueSub.getSubState();
            if(state.equals("1")){
                issueSub.setSubState("2");
            }else if(state.equals("3")){
                issueSub.setSubState("4");
            }else{
                continue;
            }
            updateById(issueSub);
        }
    }
}
