package cn.wilmar.system.service.impl;

import java.util.List;

import cn.wilmar.system.service.ISysUserService;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.model.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.system.mapper.MdataSuScheduleMapper;
import cn.wilmar.system.domain.MdataSuSchedule;
import cn.wilmar.system.service.IMdataSuScheduleService;
import com.ruoyi.system.api.RemoteFopSystemService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Arrays;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * SU客服排班Service业务层处理
 * 
 * @author lujunda
 * @date 2025-09-24
 */
@Service
public class MdataSuScheduleServiceImpl extends ServiceImpl<MdataSuScheduleMapper, MdataSuSchedule> implements IMdataSuScheduleService
{
    @Autowired
    private MdataSuScheduleMapper mdataSuScheduleMapper;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    @Autowired
    private ISysUserService sysUserService;

    private static final Logger log = LoggerFactory.getLogger(MdataSuScheduleServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id SU客服排班主键
     * @return SU客服排班
     */
    @Override
    public MdataSuSchedule selectMdataSuScheduleById(String id) {
        LambdaQueryWrapper<MdataSuSchedule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MdataSuSchedule::getId, id)
            .orderByDesc(MdataSuSchedule::getCreateTime)
            .last("limit 1");
        return mdataSuScheduleMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param mdataSuSchedule SU客服排班
     * @return SU客服排班
     */
    @Override
    public List<MdataSuSchedule> selectMdataSuScheduleList(MdataSuSchedule mdataSuSchedule) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<MdataSuSchedule> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(mdataSuSchedule.getXxx()), MdataSuSchedule::getXxx, mdataSuSchedule.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return mdataSuScheduleMapper.selectMdataSuScheduleList(mdataSuSchedule);
    }

    /**
     * 新增
     * 
     * @param mdataSuSchedule SU客服排班
     * @return 结果
     */
    @Override
    public boolean insertMdataSuSchedule(MdataSuSchedule mdataSuSchedule) {
        mdataSuSchedule.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(mdataSuSchedule);
    }

    /**
     * 修改
     * 
     * @param mdataSuSchedule SU客服排班
     * @return 结果
     */
    @Override
    public boolean updateMdataSuSchedule(MdataSuSchedule mdataSuSchedule)
    {
        mdataSuSchedule.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(mdataSuSchedule);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的SU客服排班主键
     * @return 结果
     */
    @Override
    public boolean deleteMdataSuScheduleByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id SU客服排班主键
     * @return 结果
     */
    @Override
    public boolean deleteMdataSuScheduleById(String id)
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
    public String importMdataSuSchedule(List<MdataSuSchedule> dataList, boolean updateSupport, String operName)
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
     * 调用存储过程GetAll_Suscedule
     *
     * @param ids ID数组
     * @return 结果
     */
    @Override
    public int planSuscedule(String[] ids) {
        // 获取当前的用户
        LoginUser loginUser = SecurityUtils.getLoginUser();
        String nickName = loginUser.getSysUser().getNickName();
        for (String id : ids) {
            // 调用存储过程，不处理返回值
            mdataSuScheduleMapper.planSuscedule(nickName, id);
        }
        // 由于存储过程不返回值，这里返回固定值0表示执行完成
        return 0;
    }


}
