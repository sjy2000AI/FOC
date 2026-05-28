package cn.wilmar.work.service.impl;

import java.util.*;
import java.util.stream.Collectors;

import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import com.ruoyi.system.api.domain.fop.SendDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.PositionUserMapper;
import cn.wilmar.work.domain.PositionUser;
import cn.wilmar.work.service.IPositionUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.ruoyi.common.datasource.annotation.Slave;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * 支付安全用户Service业务层处理
 * 
 * @author kongjie
 * @date 2025-05-19
 */
@Service
public class PositionUserServiceImpl extends ServiceImpl<PositionUserMapper, PositionUser> implements IPositionUserService
{
    @Autowired
    private PositionUserMapper positionUserMapper;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    private static final Logger log = LoggerFactory.getLogger(PositionUserServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 支付安全用户主键
     * @return 支付安全用户
     */
    @Slave
    @Override
    public PositionUser selectPositionUserById(String id) {
        LambdaQueryWrapper<PositionUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PositionUser::getId, id)
            .orderByDesc(PositionUser::getCreateTime)
            .last("limit 1");
        return positionUserMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param positionUser 支付安全用户
     * @return 支付安全用户
     */
    @Slave
    @Override
    public List<PositionUser> selectPositionUserList(PositionUser positionUser) {
        List<PositionUser> positionUserList=positionUserMapper.selectPositionUserList(positionUser);
        for(PositionUser item: positionUserList){
            fullfillUsers(item);
        }
        return positionUserList;
    }


    public PositionUser fullfillUsers(PositionUser positionUser) {
        FopSysUser user = remoteFopSystemService.getUserByUserCode(positionUser.getUserCode(), SecurityConstants.INNER).getData();
        positionUser.setUserName(user.getUserName());
        positionUser.setNickName(user.getNickName());
        return positionUser;
    }
    /**
     * 新增
     * 
     * @param positionUser 支付安全用户
     * @return 结果
     */
    @Override
    public boolean insertPositionUser(PositionUser positionUser) {
        positionUser.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(positionUser);
    }

    /**
     * 修改
     * 
     * @param positionUser 支付安全用户
     * @return 结果
     */
    @Override
    public boolean updatePositionUser(PositionUser positionUser)
    {
        positionUser.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(positionUser);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的支付安全用户主键
     * @return 结果
     */
    @Override
    public boolean deletePositionUserByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 支付安全用户主键
     * @return 结果
     */
    @Override
    public boolean deletePositionUserById(String id)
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
    public String importPositionUser(List<PositionUser> dataList, boolean updateSupport, String operName)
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
    public String updateDataList() {
       List<String> userCodes = positionUserMapper.selectPositionUser();
       List<String> userCodesNew=positionUserMapper.selectPositionUserNew();

        Set<String> newSet = userCodes.stream().collect(Collectors.toSet());
        Set<String> oldSet= userCodesNew.stream().collect(Collectors.toSet());

        // 找出新增的元素
        List<String> added = new ArrayList<>(newSet);
        added.removeAll(oldSet);

        // 找出删除的元素
        List<String> removed = new ArrayList<>(oldSet);
        removed.removeAll(newSet);

        try{
            if (!added.isEmpty()) {
                SendDate sendDate =new SendDate();
                sendDate.setUsercodes(added);
                remoteFopSystemService.sendCfca(sendDate,SecurityConstants.INNER);
                List<PositionUser> userList =new ArrayList<>();
                for(String userCode :added){
                    PositionUser user =new PositionUser();
                    user.setUserCode(userCode);
                    user.setCreateBy(FopSecurityUtils.getLoginUser().getSysUser().getUserName());
                    userList.add(user);
                }
                positionUserMapper.batchInsert(userList);
            } if (!removed.isEmpty()) {
                SendDate sendDateRe =new SendDate();
                sendDateRe.setUsercodes(removed);
                remoteFopSystemService.sendCfcaDelete(sendDateRe,SecurityConstants.INNER);
                positionUserMapper.batchDeleteByUserCodes(removed);
            }
            return "比较成功！";
        }catch (Exception e) {
            log.error("比较失败", e);
            return "比较失败"; // 失败
        }
    }
}
