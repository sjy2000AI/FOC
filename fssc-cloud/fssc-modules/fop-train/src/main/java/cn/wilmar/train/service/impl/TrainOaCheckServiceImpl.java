package cn.wilmar.train.service.impl;

import cn.wilmar.train.domain.TrainOaCheck;
import cn.wilmar.train.domain.TrainOaCheckInfo;
import cn.wilmar.train.domain.TrainOaRecord;
import cn.wilmar.train.mapper.TrainOaCheckMapper;
import cn.wilmar.train.service.ITrainOaCheckService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 考勤记录Service业务层处理
 *
 * @author shijunyi
 * @date 2024-06-20
 */
@Service
public class TrainOaCheckServiceImpl extends ServiceImpl<TrainOaCheckMapper, TrainOaCheck> implements ITrainOaCheckService
{
    @Autowired
    private TrainOaCheckMapper trainOaCheckMapper;

    private static final Logger log = LoggerFactory.getLogger(TrainOaCheckServiceImpl.class);

    /**
     * 根据id查询
     *
     * @param id 考勤记录主键
     * @return 考勤记录
     */
    @Slave
    @Override
    public TrainOaCheck selectTrainOaCheckById(String id) {
        TrainOaCheck trainOaCheck =trainOaCheckMapper.selectTrainOaCheckById(id);
        if(trainOaCheck!=null){
            String Id1= trainOaCheck.getId();
            if(Id1 !=null){
                trainOaCheck.setTrainOaCheckInfos(trainOaCheckMapper.getFileDatas(Id1));
            }
        }
        return trainOaCheck;
    }

    /**
     * 查询列表
     *
     * @param trainOaCheck 考勤记录
     * @return 考勤记录
     */
    @Slave
    @Override
    public List<TrainOaCheck> selectTrainOaCheckList(TrainOaCheck trainOaCheck) {
        return trainOaCheckMapper.selectTrainOaCheckList(trainOaCheck);
    }

    /**
     * 新增
     *
     * @param trainOaCheck 考勤记录
     * @return 结果
     */
    @Override
    public int insertTrainOaCheck(TrainOaCheck trainOaCheck) {
        trainOaCheck.setCreateTime(DateUtils.getNowDate());
        int i =trainOaCheckMapper.insertTrainOaCheck(trainOaCheck);
        List<TrainOaCheckInfo> trainOaCheckInfos = trainOaCheck.getTrainOaCheckInfos();
        for(TrainOaCheckInfo trainOaCheckInfo : trainOaCheckInfos){
            trainOaCheckInfo.setSubId(trainOaCheck.getId());
            String nickName = FopSecurityUtils.getLoginUser().getSysUser().getNickName();
            trainOaCheckInfo.setCreateBy(nickName);
            trainOaCheckMapper.addFile(trainOaCheckInfo);
        }
        return i;
    }

    /**
     * 修改
     *
     * @param trainOaCheck 考勤记录
     * @return 结果
     */
    @Override
    public int updateTrainOaCheck(TrainOaCheck trainOaCheck)
    {
        trainOaCheck.setUpdateTime(DateUtils.getNowDate());
        int i =trainOaCheckMapper.updateTrainOaCheck(trainOaCheck);
        List<TrainOaCheckInfo> trainOaCheckInfos = trainOaCheck.getTrainOaCheckInfos();
        for(TrainOaCheckInfo trainOaCheckInfo : trainOaCheckInfos){
            trainOaCheckInfo.setSubId(trainOaCheck.getId());
            String nickName = FopSecurityUtils.getLoginUser().getSysUser().getNickName();
            trainOaCheckInfo.setCreateBy(nickName);
            trainOaCheckMapper.addFile(trainOaCheckInfo);
        }
        return i;
    }

    /**
     * 批量删除
     *
     * @param ids 需要删除的考勤记录主键
     * @return 结果
     */
    @Override
    public boolean deleteTrainOaCheckByIds(Long[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     *
     * @param id 考勤记录主键
     * @return 结果
     */
    @Override
    public boolean deleteTrainOaCheckById(Long id)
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
    public String importTrainOaCheck(List<TrainOaCheck> dataList, boolean updateSupport, String operName)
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

    @Override
    public Long getProc(String  oaSystemName,String oaDate,String oaTimeFlag,String id,String nickName) {
        if ("null".equals(oaSystemName)) {
            oaSystemName = "";
        }
        Long procs = trainOaCheckMapper.getProcs(oaSystemName, nickName,oaDate, oaTimeFlag, id);
        return procs;
    }

    @Override
    public Long getMyProc(String  oaSystemName,String oaDate,String oaTimeFlag,String id) {
        if ("null".equals(oaSystemName)) {
            oaSystemName = "";
        }
        String nickName = SecurityUtils.getLoginUser().getSysUser().getNickName();
        Long procs = trainOaCheckMapper.getProcs(oaSystemName, nickName,oaDate, oaTimeFlag, id);
        return procs;
    }

    @Override
    public List<LinkedHashMap<String, Object>> getList(String startDate, String endDate) {
        return trainOaCheckMapper.getMyList(startDate, endDate);
    }

    @Override
    public void addFile(List<TrainOaCheckInfo> trainOaCheckInfos) {
        for(TrainOaCheckInfo trainOaCheckInfo : trainOaCheckInfos){
            String username = SecurityUtils.getUsername();
            trainOaCheckInfo.setCreateBy(username);
            trainOaCheckMapper.addFile(trainOaCheckInfo);
        }
    }

    @Override
    public void delFile(String id) {
        trainOaCheckMapper.delFile(id);
    }

    @Override
    public List<LinkedHashMap<String, Object>> getList(String startDate, String endDate, String userName) {
        return trainOaCheckMapper.getList(startDate,endDate,userName);
    }

    @Override
    public R getinterfile(String startDate, String endDate) {
        List<TrainOaCheck> trainOaChecks = trainOaCheckMapper.getCheck(startDate,endDate);
        List<String> ids = new ArrayList<>();
        for (TrainOaCheck trainOaCheck : trainOaChecks) {
            ids.add(trainOaCheck.getId()); // 添加ID到列表
        }
        if (!ids.isEmpty()) {
            trainOaCheckMapper.batchUpdateReportState(ids, 1);
        }
        return R.ok("归档成功，5s后刷新");
    }

    @Override
    public R getunfile(String startDate, String endDate) {
        List<TrainOaCheck> trainOaChecks = trainOaCheckMapper.getCheck(startDate,endDate);
        boolean foundOne = false;
        for (TrainOaCheck trainOaCheck : trainOaChecks) {
            Integer rights = trainOaCheck.getIsReportState();
            if (rights != null && rights == 1) {
                foundOne = true;
            }
        }
        if (!foundOne) {
            return R.fail("没有需要解档的数据");
        }
        List<String> ids = new ArrayList<>();
        for (TrainOaCheck trainOaCheck : trainOaChecks) {
            ids.add(trainOaCheck.getId()); // 添加ID到列表
        }
        if (!ids.isEmpty()) {
            trainOaCheckMapper.batchUpdateReportState(ids, 0);
        }
        return R.ok("解档成功，5s后刷新");
    }

    @Override
    public List<TrainOaCheck> selectMyCheckList(TrainOaCheck trainOaCheck) {
        return trainOaCheckMapper.selectMyCheckList(trainOaCheck);
    }
}
