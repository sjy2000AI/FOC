package cn.wilmar.system.service.impl;

import cn.wilmar.system.domain.SysSerialNumber;
import cn.wilmar.system.mapper.SysSerialNumberMapper;
import cn.wilmar.system.service.ISysCodeService;
import cn.wilmar.system.service.ISysSerialNumberService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.Arrays;
import java.util.List;

/**
 * 流水号生成器Service业务层处理
 *
 * @author shijunyi
 * @date 2024-06-03
 */
@Service
public class SysSerialNumberServiceImpl extends ServiceImpl<SysSerialNumberMapper, SysSerialNumber> implements ISysSerialNumberService
{
    @Autowired
    private SysSerialNumberMapper sysSerialNumberMapper;

    @Autowired
    private ISysCodeService sysCodeService;

    private static final Logger log = LoggerFactory.getLogger(SysSerialNumberServiceImpl.class);

    /**
     * 根据id查询
     *
     * @param id 流水号生成器主键
     * @return 流水号生成器
     */
    @Slave
    @Override
    public SysSerialNumber selectSysSerialNumberById(String id) {
        LambdaQueryWrapper<SysSerialNumber> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysSerialNumber::getId, id)
                .orderByDesc(SysSerialNumber::getCreateTime)
                .last("limit 1");
        return sysSerialNumberMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     *
     * @param sysSerialNumber 流水号生成器
     * @return 流水号生成器
     */
    @Slave
    @Override
    public List<SysSerialNumber> selectSysSerialNumberList(SysSerialNumber sysSerialNumber) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<SysSerialNumber> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(sysSerialNumber.getXxx()), SysSerialNumber::getXxx, sysSerialNumber.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return sysSerialNumberMapper.selectSysSerialNumberList(sysSerialNumber);
    }

    /**
     * 新增
     *
     * @param sysSerialNumber 流水号生成器
     * @return 结果
     */
    @Override
    public boolean insertSysSerialNumber(SysSerialNumber sysSerialNumber) {
        sysSerialNumber.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(sysSerialNumber);
    }

    /**
     * 修改
     *
     * @param sysSerialNumber 流水号生成器
     * @return 结果
     */
    @Override
    public boolean updateSysSerialNumber(SysSerialNumber sysSerialNumber)
    {
        sysSerialNumber.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(sysSerialNumber);
    }

    /**
     * 批量删除
     *
     * @param ids 需要删除的流水号生成器主键
     * @return 结果
     */
    @Override
    public boolean deleteSysSerialNumberByIds(Long[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     *
     * @param id 流水号生成器主键
     * @return 结果
     */
    @Override
    public boolean deleteSysSerialNumberById(Long id)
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
    public String importSysSerialNumber(List<SysSerialNumber> dataList, boolean updateSupport, String operName)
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
    public String getCode(String modle) throws Exception {
        SysSerialNumber number = lambdaQuery()
                .eq(SysSerialNumber::getRuleModle, modle)
                .eq(SysSerialNumber::getIsDeleted, 0)
                .one();
        String codePrefix = number.getCodePrefix();
        String dateFormat = number.getDateFormat();
        Long initNumber = number.getInitNumber();
        Long serialNumber = number.getSerialNumber();
        String codes = sysCodeService.generateBusinessId(codePrefix,initNumber,serialNumber);
        return codes;
    }


}
