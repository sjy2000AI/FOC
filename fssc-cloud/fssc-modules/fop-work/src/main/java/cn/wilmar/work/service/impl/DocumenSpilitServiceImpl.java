package cn.wilmar.work.service.impl;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

import cn.wilmar.work.domain.DocumenSpilitCopy;
import cn.wilmar.work.domain.Epmpending;
import cn.wilmar.work.mapper.EpmpendingMapper;
import cn.wilmar.work.util.EmptyUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.DocumenSpilitMapper;
import cn.wilmar.work.domain.DocumenSpilit;
import cn.wilmar.work.service.IDocumenSpilitService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

import static com.baomidou.mybatisplus.extension.toolkit.Db.getOne;

/**
 * 分单规则Service业务层处理
 *
 * @author kongjie
 * @date 2024-01-14
 */
@Service
public class DocumenSpilitServiceImpl extends ServiceImpl<DocumenSpilitMapper, DocumenSpilit> implements IDocumenSpilitService
{
    @Autowired
    private DocumenSpilitMapper documenSpilitMapper;

    @Autowired
    private EpmpendingMapper epmpendingMapper;

    private final RedissonClient redissonClient;

    // 超时施放时间
    private static final long LOCK_KEY_TIME = 10L;
    // 等待时间
    private static final long LOCK_WAIT_TIME = 0L;
    @Autowired
    public DocumenSpilitServiceImpl(RedissonClient redissonClient) {
        this.redissonClient = redissonClient;
    }

    private static final Logger log = LoggerFactory.getLogger(DocumenSpilitServiceImpl.class);

    /**
     * 查询分单规则
     *
     * @param id 分单规则主键
     * @return 分单规则
     */
    @Slave
    @Override
    public DocumenSpilit selectDocumenSpilitById(String id) {
        LambdaQueryWrapper<DocumenSpilit> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumenSpilit::getId,id);
        return documenSpilitMapper.selectOne(wrapper);
    }

    /**
     * 查询分单规则列表
     *
     * @param documenSpilit 分单规则
     * @return 分单规则
     */
    @Slave
    @Override
    public List<DocumenSpilit> selectDocumenSpilitList(DocumenSpilit documenSpilit) {
        LambdaQueryWrapper<DocumenSpilit> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(documenSpilit.getFlowtype()), DocumenSpilit::getFlowtype, documenSpilit.getFlowtype())
                .like(EmptyUtil.isNotEmpty(documenSpilit.getBusinesstype()), DocumenSpilit::getBusinesstype, documenSpilit.getBusinesstype())
                .like(EmptyUtil.isNotEmpty(documenSpilit.getCostClass()), DocumenSpilit::getCostClass, documenSpilit.getCostClass())
                .like(EmptyUtil.isNotEmpty(documenSpilit.getSellOrg()),DocumenSpilit::getSellOrg,documenSpilit.getSellOrg())
                .like(EmptyUtil.isNotEmpty(documenSpilit.getGroupName()),DocumenSpilit::getGroupName,documenSpilit.getGroupName())
                .like(EmptyUtil.isNotEmpty(documenSpilit.getSystemCode()),DocumenSpilit::getSystemCode,documenSpilit.getSystemCode())
                .like(EmptyUtil.isNotEmpty(documenSpilit.getClient()),DocumenSpilit::getClient,documenSpilit.getClient())
                .like(EmptyUtil.isNotEmpty(documenSpilit.getInvoiceMethodTxt()),DocumenSpilit::getInvoiceMethodTxt,documenSpilit.getInvoiceMethodTxt())
                .like(EmptyUtil.isNotEmpty(documenSpilit.getDocumentRisk()), DocumenSpilit::getDocumentRisk, documenSpilit.getDocumentRisk())
                .like(EmptyUtil.isNotEmpty(documenSpilit.getApplicantCredit()), DocumenSpilit::getApplicantCredit, documenSpilit.getApplicantCredit())
                .like(EmptyUtil.isNotEmpty(documenSpilit.getAuditResultCvm()), DocumenSpilit::getAuditResultCvm, documenSpilit.getAuditResultCvm())
                .like(EmptyUtil.isNotEmpty(documenSpilit.getAuditIsPerson()), DocumenSpilit::getAuditIsPerson, documenSpilit.getAuditIsPerson())
                .like(EmptyUtil.isNotEmpty(documenSpilit.getDocumentLevel()), DocumenSpilit::getDocumentLevel, documenSpilit.getDocumentLevel())
                .like(EmptyUtil.isNotEmpty(documenSpilit.getDocumentTypeCode()), DocumenSpilit::getDocumentTypeCode, documenSpilit.getDocumentTypeCode())
                .like(EmptyUtil.isNotEmpty(documenSpilit.getDocumentTypeDesc()), DocumenSpilit::getDocumentTypeDesc, documenSpilit.getDocumentTypeDesc())
                .like(EmptyUtil.isNotEmpty(documenSpilit.getAuditPostFirst()), DocumenSpilit::getAuditPostFirst, documenSpilit.getAuditPostFirst())
                .like(EmptyUtil.isNotEmpty(documenSpilit.getAuditPostSecond()), DocumenSpilit::getAuditPostSecond, documenSpilit.getAuditPostSecond())
                .like(EmptyUtil.isNotEmpty(documenSpilit.getAuditPostReject()), DocumenSpilit::getAuditPostReject, documenSpilit.getAuditPostReject())
                .groupBy(DocumenSpilit::getSecondId)
                .orderByDesc(DocumenSpilit::getCreateTime)
        ;
        return documenSpilitMapper.selectList(wrapper);
    }

    @Slave
    @Override
    public List<String> getCost(String secondId){
        return  documenSpilitMapper.getCost(secondId);
    }
    /**
     * 新增分单规则
     *
     * @param documenSpilit 分单规则
     * @return 结果
     */
    @Override
    public int insertDocumenSpilit(DocumenSpilit documenSpilit) {
        documenSpilit.setCreateTime(DateUtils.getNowDate());
        return documenSpilitMapper.insertDocumenSpilit(documenSpilit);
    }

    /**
     * 修改分单规则
     *
     * @param documenSpilit 分单规则
     * @return 结果
     */
    @Override
    public int updateDocumenSpilit(DocumenSpilit documenSpilit,String s)
    {
        documenSpilit.setUpdateTime(DateUtils.getNowDate());
        documenSpilit.setUpdateBy(FopSecurityUtils.getLoginUser().getSysUser().getUserName());
        return documenSpilitMapper.updateDocumenSpilit(documenSpilit,s);
    }

    /**
     * 批量删除分单规则
     *
     * @param ids 需要删除的分单规则主键
     * @return 结果
     */
    @Override
    public int deleteDocumenSpilitByIds(String[] ids,String username)
    {
        return documenSpilitMapper.deleteDocumenSpilitByIds(ids,username);
    }


    /**
     * 删除分单规则信息
     *
     * @param id 分单规则主键
     * @return 结果
     */
    @Override
    public int deleteDocumenSpilitById(String id)
    {
        return documenSpilitMapper.deleteDocumenSpilitById(id);
    }

    @Override
    public int deleteDocumenSpilitByCo(String secondId, String s,String username)
    {
        return documenSpilitMapper.deleteDocumenSpilitByCo(secondId,s,username);
    }

    @Override
    public int updateIsDeletedByUserCode(String userCode) {
        return documenSpilitMapper.updateIsDeletedByUserCode(userCode);
    }

    @Override
    public int updateBackIsDeletedByUserCode(String userCode) {
        return documenSpilitMapper.updateBackIsDeletedByUserCode(userCode);
    }

    @Override
    public void updateDocumentTypeDesc(String documentTypeCode, String documentTypeDesc) {
        LambdaQueryWrapper<DocumenSpilit> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumenSpilit::getDocumentTypeCode, documentTypeCode);

        DocumenSpilit documenSpilit = new DocumenSpilit();
        documenSpilit.setDocumentTypeDesc(documentTypeDesc);

        int updatedRows = documenSpilitMapper.update(documenSpilit, wrapper);
        if (updatedRows == 0) {
            log.warn("当前分单规则配置表内没有documentTypeCode: {}的数据", documentTypeCode);
        }
    }

    @Override
    public DocumenSpilit getBySecondIdAndCostClass(String secondId, String costClass) {
        QueryWrapper<DocumenSpilit> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("second_id", secondId)
                .eq("cost_class", costClass);
        return getOne(queryWrapper);
    }


    /**
     * 导入分单规则数据
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    public String importDocumenSpilit(List<DocumenSpilit> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        //mp批量插入，使用事务
        try{
            super.saveBatch(dataList);
            return "excel导入成功！";
        }catch(Exception e){
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }

    /**
     * 执行分单逻辑，对于任务池的单据循环跑一遍
     * @author kongjie
     */
    @Override
    public String doSplit(String ids) throws Exception{
        // 分割
        List<String> idList = Arrays.asList(ids.split(","));

        LambdaQueryWrapper<Epmpending> epmpendingWrapper = new LambdaQueryWrapper<>();
        epmpendingWrapper.in(Epmpending::getId, idList);
        List<Epmpending> epmpendingList = epmpendingMapper.selectList(epmpendingWrapper);
        StringBuffer resStr = new StringBuffer();
        // 循环调用分单存储过程
        epmpendingList.forEach(item -> {
            doSplitByDocumentNumber(item.getDocumentNumber(), item.getPushTimes());
            resStr.append("单据"+item.getDocumentNumber()+"分单成功\n");
        });
        return resStr.toString();
    }

    /**
     * 对单个单据执行分单
     */
//    @Transactional
    public String doSplitByDocumentNumber(String documentNumber, Integer pushTimes) {
        // 分布式锁 根据单据号+轮次加锁（在数据库也是uk）
        String lockKey = documentNumber + "-" + pushTimes;
        RLock lock = redissonClient.getLock(lockKey);
        try{
            boolean acquired = lock.tryLock(LOCK_WAIT_TIME, LOCK_KEY_TIME, TimeUnit.SECONDS);
            // 获取到锁了
            if (acquired) {
                documenSpilitMapper.doSplit(documentNumber, pushTimes);
            }
            else {
                String errorMsg = String.format("分布式锁提示：\"%s\"单据正在被其他业务操作占用，请稍后重试", documentNumber);
                log.error(errorMsg);
                throw new RuntimeException(errorMsg);
            }
            return "单据分单成功";
        }catch (Exception e){
            return "分单失败，"+e.getMessage();
        }finally {
            //释放锁
            if (lock != null && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }

    }

    @Override
    public String getColum(String data) {
        return documenSpilitMapper.getColum(data);
    }
}
