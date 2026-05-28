package cn.wilmar.work.service.impl;

import cn.wilmar.work.domain.DocumenCosttype;
import cn.wilmar.work.mapper.DocumenCosttypeMapper;
import cn.wilmar.work.service.IDocumenCosttypeService;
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
 * 费用小类主数据维护Service业务层处理
 * 
 * @author shijunyi
 * @date 2024-12-23
 */
@Service
public class DocumenCosttypeServiceImpl extends ServiceImpl<DocumenCosttypeMapper, DocumenCosttype> implements IDocumenCosttypeService
{
    @Autowired
    private DocumenCosttypeMapper documenCosttypeMapper;

    private static final Logger log = LoggerFactory.getLogger(DocumenCosttypeServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 费用小类主数据维护主键
     * @return 费用小类主数据维护
     */
    @Slave
    @Override
    public DocumenCosttype selectDocumenCosttypeById(String id) {
        LambdaQueryWrapper<DocumenCosttype> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumenCosttype::getId, id)
            .orderByDesc(DocumenCosttype::getCreateTime)
            .last("limit 1");
        return documenCosttypeMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param documenCosttype 费用小类主数据维护
     * @return 费用小类主数据维护
     */
    @Slave
    @Override
    public List<DocumenCosttype> selectDocumenCosttypeList(DocumenCosttype documenCosttype) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<DocumenCosttype> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(documenCosttype.getXxx()), DocumenCosttype::getXxx, documenCosttype.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return documenCosttypeMapper.selectDocumenCosttypeList(documenCosttype);
    }

    /**
     * 新增
     * 
     * @param documenCosttype 费用小类主数据维护
     * @return 结果
     */
    @Override
    public boolean insertDocumenCosttype(DocumenCosttype documenCosttype) {
        documenCosttype.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(documenCosttype);
    }

    /**
     * 修改
     * 
     * @param documenCosttype 费用小类主数据维护
     * @return 结果
     */
    @Override
    public boolean updateDocumenCosttype(DocumenCosttype documenCosttype)
    {
        documenCosttype.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(documenCosttype);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的费用小类主数据维护主键
     * @return 结果
     */
    @Override
    public boolean deleteDocumenCosttypeByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 费用小类主数据维护主键
     * @return 结果
     */
    @Override
    public boolean deleteDocumenCosttypeById(String id)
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
    public String importDocumenCosttype(List<DocumenCosttype> dataList, boolean updateSupport, String operName)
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

    @Slave
    @Override
    public List<DocumenCosttype> selectAllCo()
    {
        return documenCosttypeMapper.selectAllCo();
    }
}
