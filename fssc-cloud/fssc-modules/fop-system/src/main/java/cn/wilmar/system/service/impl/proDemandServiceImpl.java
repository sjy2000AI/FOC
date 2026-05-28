package cn.wilmar.system.service.impl;

import cn.wilmar.system.domain.ProDemandInfo;
import cn.wilmar.system.domain.ProInfo;
import cn.wilmar.system.domain.ProjectInfoFile;
import cn.wilmar.system.domain.proDemand;
import cn.wilmar.system.mapper.proDemandMapper;
import cn.wilmar.system.service.IproDemandService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.Arrays;
import java.util.List;

/**
 * 业务需求Service业务层处理
 *
 * @author lujunda
 * @date 2024-11-18
 */
@Service
public class proDemandServiceImpl extends ServiceImpl<proDemandMapper, proDemand> implements IproDemandService
{
    @Autowired
    private proDemandMapper proDemandMapper;

    private static final Logger log = LoggerFactory.getLogger(proDemandServiceImpl.class);

    /**
     * 根据id查询
     *
     * @param id 业务需求主键
     * @return 业务需求
     */
    @Override
    public proDemand selectproDemandById(String id) {
        //MybitsPlus的LambdaQueryWrapper查询
//        LambdaQueryWrapper<proDemand> wrapper = new LambdaQueryWrapper<>();
//        wrapper.eq(proDemand::getId, id)
//            .orderByDesc(proDemand::getCreateTime)
//            .last("limit 1");
//        return proDemandMapper.selectOne(wrapper);
        proDemand prodemand = proDemandMapper.selectproDemandById(id);
        String prodemand2=prodemand.getId();
        prodemand.setProDemandInfos(proDemandMapper.getFileDates(prodemand2));
        return prodemand;
    }

    /**
     * 查询列表
     *
     * @param proDemand 业务需求
     * @return 业务需求
     */
    @Override
    public List<proDemand> selectproDemandList(proDemand proDemand) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<proDemand> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(proDemand.getXxx()), proDemand::getXxx, proDemand.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return proDemandMapper.selectproDemandList(proDemand);
    }

    /**
     * 新增
     *
     * @param proDemand 业务需求
     * @return 结果
     */
    @Override
    public int insertproDemand(proDemand proDemand) {
        proDemand.setCreateTime(DateUtils.getNowDate());
        proDemand.setCreateBy(SecurityUtils.getUsername());
        int rows=proDemandMapper.insertproDemand(proDemand);
        //把数据插到数据库内（id已经生成）,取出id插入Pro_Demand_Info表中
        String id = proDemand.getId();
        List<ProDemandInfo> ProDemandInfos= proDemand.getProDemandInfos();
        for (ProDemandInfo proDemandInfo : ProDemandInfos) {
            proDemandInfo.setId(id);
            proDemandMapper.addFile(proDemandInfo);
        }
        return rows;
//        return super.saveOrUpdate(proDemand);
    }

    /**
     * 修改
     *
     * @param proDemand 业务需求
     * @return 结果
     */
    @Override
    public boolean updateproDemand(proDemand proDemand)
    {
        proDemand.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(proDemand);
    }

    /**
     * 批量删除
     *
     * @param ids 需要删除的业务需求主键
     * @return 结果
     */
    @Override
    public int deleteproDemandByIds(Long[] ids)
    {
        return proDemandMapper.deleteproDemandByIds(ids);
    }

    /**
     * 删除单个
     *
     * @param id 业务需求主键
     * @return 结果
     */
    @Override
    public boolean deleteproDemandById(Long id)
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
    public String importproDemand(List<proDemand> dataList, boolean updateSupport, String operName)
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
    public int updateProjectCode(String idList, String code) {
        return proDemandMapper.updateProjectCode(idList,code);
    }

    @Override
    public void addFile(List<ProDemandInfo> proDemandInfos) {
        for (ProDemandInfo proDemand : proDemandInfos) {
            proDemand.setCreateTime(DateUtils.getNowDate());
            proDemand.setCreateBy(FopSecurityUtils.getLoginUser().getSysUser().getNickName());
            proDemandMapper.addFile(proDemand);
        }
    }


    /**
     * 文件删除
     *
     * @param id 主表的projectId
     * @return 空值
     */
    @Override
    public void delFile(String id) {
        proDemandMapper.delFile(id);
    }

    @Override
    public List<ProInfo> getProjectListInfos() {

        return proDemandMapper.getProjectListInfos();
    }


}
