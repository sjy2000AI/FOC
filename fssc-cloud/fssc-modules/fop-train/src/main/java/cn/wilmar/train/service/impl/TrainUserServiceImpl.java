package cn.wilmar.train.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import cn.wilmar.train.domain.TrainUser;
import cn.wilmar.train.mapper.TrainUserMapper;
import cn.wilmar.train.service.ITrainUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 人员管理Service业务层处理
 *
 * @author shijunyi
 * @date 2023-12-28
 */
@Service
public class TrainUserServiceImpl extends ServiceImpl<TrainUserMapper, TrainUser> implements ITrainUserService
{
    @Autowired
    private TrainUserMapper trainUserMapper;


    /**
     * 查询人员管理
     *
     * @param id 人员管理主键
     * @return 人员管理
     */
    @Slave
    @Override
    public TrainUser selectTrainUserById(Long id)
    {
        return trainUserMapper.selectTrainUserById(id);
    }

    /**
     * 查询人员管理列表
     *
     * @param trainUser 人员管理
     * @return 人员管理
     */
    @Slave
    @Override
    public List<TrainUser> selectTrainUserList(TrainUser trainUser)
    {
        return trainUserMapper.selectTrainUserList(trainUser);
    }

    /**
     * 新增人员管理
     *
     * @param trainUser 人员管理
     * @return 结果
     */
    @Override
    public int insertTrainUser(TrainUser trainUser)
    {
        trainUser.setCreateTime(DateUtils.getNowDate());
        return trainUserMapper.insertTrainUser(trainUser);
    }

    /**
     * 修改人员管理
     *
     * @param trainUser 人员管理
     * @return 结果
     */
    @Override
    public int updateTrainUser(TrainUser trainUser)
    {
        trainUser.setUpdateTime(DateUtils.getNowDate());
        return trainUserMapper.updateTrainUser(trainUser);
    }

    /**
     * 批量删除人员管理
     *
     * @param ids 需要删除的人员管理主键
     * @return 结果
     */
    @Override
    public int deleteTrainUserByIds(Long[] ids)
    {
        return trainUserMapper.deleteTrainUserByIds(ids);
    }

    /**
     * 删除人员管理信息
     *
     * @param id 人员管理主键
     * @return 结果
     */
    @Override
    public int deleteTrainUserById(Long id)
    {
        return trainUserMapper.deleteTrainUserById(id);
    }

    /**
     * 导入人员管理数据
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Override
    public String importTrainUser(List<TrainUser> dataList, boolean updateSupport, String operName)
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
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }

    @Override
    public boolean addUsers(List<TrainUser> trainUser) {
        for (TrainUser user : trainUser) {
            String courseLabel = user.getCourseLabel();
            String[] split = courseLabel.split(",");
            for (String s : split) {
                user.setCourseLabel(s);
                trainUserMapper.insertTrainUser(user);
            }
        }
        return true;
    }


}
