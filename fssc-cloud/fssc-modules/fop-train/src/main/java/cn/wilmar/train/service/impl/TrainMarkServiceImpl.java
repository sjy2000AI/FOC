package cn.wilmar.train.service.impl;

import cn.wilmar.train.domain.TrainMark;
import cn.wilmar.train.mapper.TrainMarkMapper;
import cn.wilmar.train.service.ITrainMarkService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datascope.annotation.FopDataScope;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * 员工积分档案Service业务层处理
 * 
 * @author shijunyi
 * @date 2024-05-17
 */
@Service
public class TrainMarkServiceImpl extends ServiceImpl<TrainMarkMapper, TrainMark> implements ITrainMarkService
{
    @Autowired
    private TrainMarkMapper trainMarkMapper;

    @Value("${schema.fop.system}")
    private String fopSystemSchema;
    @Resource
    private RemoteFopSystemService remoteFopSystemService;

    private static final Logger log = LoggerFactory.getLogger(TrainMarkServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 员工积分档案主键
     * @return 员工积分档案
     */
    @Slave
    @Override
    public TrainMark selectTrainMarkById(String id) {
       return trainMarkMapper.selectTrainMarkById(id);
    }

    /**
     * 查询列表
     * 
     * @param trainMark 员工积分档案
     * @return 员工积分档案
     */
    @Slave
    @Override
    @FopDataScope(deptAlias = "d", userAlias = "u",model="train")
    public List<TrainMark> selectTrainMarkList(TrainMark trainMark) {
        return trainMarkMapper.selectTrainMarkList(trainMark,fopSystemSchema);
    }

    /**
     * 查询积分
     *
     * @param
     * @return 员工积分档案
     */
    @Slave
    @Override
    public List<LinkedHashMap<String,Object>> getMark(String nickName) {
        List<LinkedHashMap<String,Object>> datas = trainMarkMapper.getMark(nickName);
        return datas;
    }
    /**
     * 新增
     * 
     * @param trainMark 员工积分档案
     * @return 结果
     */
    @Override
    public int insertTrainMark(TrainMark trainMark) {
        trainMark.setCreateTime(DateUtils.getNowDate());
        R<FopSysUser> wuxSysUser =remoteFopSystemService.findByNickName(trainMark.getUserName(), SecurityConstants.INNER);
        trainMark.setUserId(wuxSysUser.getData().getUserId());
        trainMark.setDeptId(wuxSysUser.getData().getDeptId());
        trainMark.setMydept(wuxSysUser.getData().getMyDept());
        trainMark.setMyteam(wuxSysUser.getData().getMyTeam());
        return trainMarkMapper.insertTrainMark(trainMark);
    }

    /**
     * 修改
     * 
     * @param trainMark 员工积分档案
     * @return 结果
     */
    @Override
    public int updateTrainMark(TrainMark trainMark)
    {
        trainMark.setUpdateTime(DateUtils.getNowDate());
        R<FopSysUser> wuxSysUser =remoteFopSystemService.findByNickName(trainMark.getUserName(), SecurityConstants.INNER);
        trainMark.setUserId(wuxSysUser.getData().getUserId());
        trainMark.setDeptId(wuxSysUser.getData().getDeptId());
        trainMark.setMydept(wuxSysUser.getData().getMyDept());
        trainMark.setMyteam(wuxSysUser.getData().getMyTeam());
        return trainMarkMapper.updateTrainMark(trainMark);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的员工积分档案主键
     * @return 结果
     */
    @Override
    public boolean deleteTrainMarkByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 员工积分档案主键
     * @return 结果
     */
    @Override
    public boolean deleteTrainMarkById(Long id)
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
    public String importTrainMark(List<TrainMark> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //mp批量插入，使用事务
        try{
            for(TrainMark trainMark :dataList){
                R<FopSysUser> wuxSysUser =remoteFopSystemService.findByNickName(trainMark.getUserName(), SecurityConstants.INNER);
                trainMark.setUserId(wuxSysUser.getData().getUserId());
                trainMark.setDeptId(wuxSysUser.getData().getDeptId());
                trainMark.setMydept(wuxSysUser.getData().getMyDept());
                trainMark.setMyteam(wuxSysUser.getData().getMyTeam());
                trainMark.setPerson(FopSecurityUtils.getLoginUser().getSysUser().getNickName());
                super.saveOrUpdate(trainMark);
            }
            return "excel导入成功！";
        }catch(Exception e){
            log.error("问题",e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }


}
