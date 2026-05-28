package cn.wilmar.work.service.impl;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.math.BigDecimal;
import java.math.RoundingMode;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.PerformanceStdMapper;
import cn.wilmar.work.domain.PerformanceStd;
import cn.wilmar.work.service.IPerformanceStdService;
import cn.wilmar.work.domain.PerformanceTarget;
import cn.wilmar.work.mapper.PerformanceTargetMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Arrays;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.ruoyi.common.datasource.annotation.Slave;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.springframework.beans.BeanUtils;

/**
 * 标准单设置Service业务层处理
 * 
 * @author lujunda
 * @date 2026-04-16
 */
@Service
public class PerformanceStdServiceImpl extends ServiceImpl<PerformanceStdMapper, PerformanceStd> implements IPerformanceStdService
{
    @Autowired
    private PerformanceStdMapper performanceStdMapper;

    @Autowired
    private PerformanceTargetMapper performanceTargetMapper;

    private static final Logger log = LoggerFactory.getLogger(PerformanceStdServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 标准单设置主键
     * @return 标准单设置
     */
    @Slave
    @Override
    public PerformanceStd selectPerformanceStdById(String id) {
        LambdaQueryWrapper<PerformanceStd> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PerformanceStd::getId, id)
            .orderByDesc(PerformanceStd::getCreateTime)
            .last("limit 1");
        return performanceStdMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param performanceStd 标准单设置
     * @return 标准单设置
     */
    @Slave
    @Override
    public List<PerformanceStd> selectPerformanceStdList(PerformanceStd performanceStd) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<PerformanceStd> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(performanceStd.getXxx()), PerformanceStd::getXxx, performanceStd.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return performanceStdMapper.selectPerformanceStdList(performanceStd);
    }

    /**
     * 新增
     * 
     * @param performanceStd 标准单设置
     * @return 结果
     */
    @Override
    public boolean insertPerformanceStd(PerformanceStd performanceStd) {
        performanceStd.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(performanceStd);
    }

    /**
     * 修改
     * 
     * @param performanceStd 标准单设置
     * @return 结果
     */
    @Override
    public boolean updatePerformanceStd(PerformanceStd performanceStd)
    {
        performanceStd.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(performanceStd);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的标准单设置主键
     * @return 结果
     */
    @Override
    public boolean deletePerformanceStdByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 标准单设置主键
     * @return 结果
     */
    @Override
    public boolean deletePerformanceStdById(String id)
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
    public String importPerformanceStd(List<PerformanceStd> dataList, boolean updateSupport, String operName)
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
     * 提交标准单和绩效目标数据：
     * - 将选中数据 status 更新为 1（生效）
     * - 标准单发布后，同步更新关联绩效目标折算系数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String submitPerformanceData(List<PerformanceStd> stdList, List<PerformanceTarget> targetList) {
        boolean hasStd = stdList != null && !stdList.isEmpty();
        boolean hasTarget = targetList != null && !targetList.isEmpty();
        if (!hasStd && !hasTarget) {
            return "没有数据需要处理";
        }

        Date now = DateUtils.getNowDate();

        int stdCount = 0;
        int targetCount = 0;
        int coefUpdatedCount = 0;

        // 1) 先发布阶段绩效目标（选中目标 status -> 1）
        if (hasTarget) {
            for (PerformanceTarget t : targetList) {
                if (t == null || StringUtils.isEmpty(t.getId())) {
                    continue;
                }
                // 前端限制只提交 status=0，这里后端也做保护
                if (!"0".equals(String.valueOf(t.getStatus()))) {
                    throw new ServiceException("只能提交状态为\"未生效\"的绩效目标");
                }

                PerformanceTarget upd = new PerformanceTarget();
                upd.setId(t.getId());
                upd.setStatus("1");
                upd.setUpdateTime(now);
                int rows = performanceTargetMapper.updateById(upd);
                if (rows <= 0) {
                    throw new ServiceException("提交绩效目标失败，id=" + t.getId());
                }
                targetCount++;
            }
        }

        // 2) 发布标准单（选中标准单 status -> 1），并联动更新折算系数
        if (hasStd) {
            for (PerformanceStd s : stdList) {
                if (s == null || StringUtils.isEmpty(s.getId())) {
                    continue;
                }
                if (!"0".equals(String.valueOf(s.getStatus()))) {
                    throw new ServiceException("只能提交状态为\"未生效\"的标准单");
                }

                PerformanceStd upd = new PerformanceStd();
                upd.setId(s.getId());
                upd.setStatus("1");
                upd.setUpdateTime(now);
                int rows = performanceStdMapper.updateById(upd);
                if (rows <= 0) {
                    throw new ServiceException("提交标准单失败，id=" + s.getId());
                }
                stdCount++;

                // 用当前选择行的字段做匹配（前端 submitData 里会带全字段）
                coefUpdatedCount += syncTargetsKpiCoefByStdOnSubmit(s, now);
            }
        }

        return "提交成功：标准单" + stdCount + "条，绩效目标" + targetCount + "条，折算系数更新" + coefUpdatedCount + "条";
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveOrUpdateWithDateSplit(PerformanceStd performanceStd) {
        if (performanceStd == null) {
            throw new ServiceException("参数不能为空");
        }
        if (performanceStd.getEffectiveDate() == null) {
            throw new ServiceException("生效日期不能为空");
        }

        // 默认失效日期：2099-12-31 23:59:59
        if (performanceStd.getExpireDate() == null) {
            performanceStd.setExpireDate(defaultFarFuture());
        }

        String originalId = performanceStd.getId();

        List<String> billTypes = splitSemicolon(performanceStd.getApplyBillType());
        if (billTypes.isEmpty()) {
            throw new ServiceException("适用单据类型不能为空");
        }
        List<String> billTypeCodes = splitSemicolon(performanceStd.getApplyBillTypeCode());
        List<String> nodes = splitSemicolon(performanceStd.getCurrentNode());
        if (nodes.isEmpty()) {
            throw new ServiceException("审核节点不能为空");
        }

        // 1) 先判断：所有“单据类型+节点”组合在该时间段内是否存在冲突
        boolean hasAnyConflict = false;
        for (int i = 0; i < billTypes.size(); i++) {
            String billType = billTypes.get(i);
            for (String node : nodes) {
                if (existsConflictForPair(billType, node, performanceStd.getEffectiveDate(), performanceStd.getExpireDate(), originalId)) {
                    hasAnyConflict = true;
                    break;
                }
            }
            if (hasAnyConflict) break;
        }

        // 2) 若完全不冲突：尽量不拆分，直接保存/更新一条记录（保持 ; 组合）
        if (!hasAnyConflict) {
            PerformanceStd merged = new PerformanceStd();
            BeanUtils.copyProperties(performanceStd, merged);
            merged.setIsDeleted("0");

            // 修改：直接 updateById（不再逻辑删除重建，避免“吞掉”其他区间）
            if (StringUtils.isNotEmpty(originalId)) {
                merged.setUpdateTime(DateUtils.getNowDate());
                boolean ok = this.updateById(merged);
                if (!ok) {
                    throw new ServiceException("修改失败, 原因：并发限制");
                }
                // 标准单变动：联动更新同生效期间的绩效目标折算系数
                syncTargetsKpiCoefByStd(merged);
                return true;
            }

            merged.setId(null);
            merged.setCreateTime(DateUtils.getNowDate());
            boolean ok = this.save(merged);
            if (!ok) {
                throw new ServiceException("新增失败");
            }
            // 标准单新增：联动更新同生效期间的绩效目标折算系数
            syncTargetsKpiCoefByStd(merged);
            return true;
        }

        // 3) 有冲突：对冲突的组合按原子拆分处理（保证同一单据类型+节点+时间段只能存在一条）
        // 修改：如果是编辑，为避免主键复用带来的覆盖/吞掉，先逻辑删除原记录，再生成原子记录
        if (StringUtils.isNotEmpty(originalId)) {
            PerformanceStd old = this.getById(originalId);
            if (old != null && "0".equals(old.getIsDeleted())) {
                PerformanceStd toDelete = new PerformanceStd();
                toDelete.setId(originalId);
                toDelete.setIsDeleted("1");
                toDelete.setUpdateTime(DateUtils.getNowDate());
                boolean deleted = this.updateById(toDelete);
                if (!deleted) {
                    throw new ServiceException("修改失败, 原因：并发限制");
                }
            }
        }

        for (int i = 0; i < billTypes.size(); i++) {
            String billType = billTypes.get(i);
            String billTypeCode = billTypeCodes.size() == billTypes.size() ? billTypeCodes.get(i) : null;
            for (String node : nodes) {
                PerformanceStd single = new PerformanceStd();
                BeanUtils.copyProperties(performanceStd, single);
                single.setId(null);
                single.setApplyBillType(billType);
                single.setApplyBillTypeCode(billTypeCode);
                single.setCurrentNode(node);
                single.setIsDeleted("0");
                single.setCreateTime(DateUtils.getNowDate());

                adjustExistingRangesForNewSingle(single, originalId);
                boolean saved = this.save(single);
                if (!saved) {
                    throw new ServiceException("新增失败");
                }

                // 每条原子标准单变动：联动更新同生效期间的绩效目标折算系数
                syncTargetsKpiCoefByStd(single);
            }
        }

        return true;
    }

    /**
     * 标准单设置变动后，联动更新阶段绩效目标折算系数：
     * - 仅更新 status=0/1 且 is_deleted=0
     * - 生效区间与标准单有交集
     * - 折算系数 = 标准单量目标值 / 日处理量目标，保留2位小数
     */
    private void syncTargetsKpiCoefByStd(PerformanceStd std) {
        try {
            if (std == null || std.getEffectiveDate() == null || std.getExpireDate() == null) {
                return;
            }
            if (std.getStdOrderQtyTarget() == null) {
                return;
            }
            BigDecimal stdQty = std.getStdOrderQtyTarget();
            if (stdQty.compareTo(BigDecimal.ZERO) <= 0) {
                return;
            }

            Date now = DateUtils.getNowDate();
            // 仅当主数据处于生效期间内才联动更新
            if (std.getEffectiveDate().after(now) || std.getExpireDate().before(now)) {
                return;
            }

            List<String> stdBillTypeCodes = splitSemicolon(std.getApplyBillTypeCode());
            List<String> stdNodes = splitSemicolon(std.getCurrentNode());

            LambdaQueryWrapper<PerformanceTarget> qw = new LambdaQueryWrapper<>();
            qw.eq(PerformanceTarget::getIsDeleted, "0")
              .in(PerformanceTarget::getStatus, Arrays.asList("0", "1"));

            List<PerformanceTarget> targets = performanceTargetMapper.selectList(qw);
            if (targets == null || targets.isEmpty()) {
                return;
            }

            for (PerformanceTarget t : targets) {
                // 仅更新该标准单可覆盖的目标：单据类型 + 审核节点命中
                boolean docOk = false;
                // 单据类型仅用 code 判断（不使用名称兜底）
                if (StringUtils.isNotEmpty(t.getDocumentTypeCode()) && !stdBillTypeCodes.isEmpty()) {
                    docOk = stdBillTypeCodes.contains(t.getDocumentTypeCode());
                }
                if (!docOk) {
                    continue;
                }

                List<String> targetNodes = splitSemicolon(t.getCurrentNode());
                boolean nodeOk = !stdNodes.isEmpty() && !targetNodes.isEmpty() && stdNodes.stream().anyMatch(targetNodes::contains);
                if (!nodeOk) {
                    continue;
                }

                // 生效区间需要与标准单有交集
                if (!hasDateOverlap(std.getEffectiveDate(), std.getExpireDate(), t.getEffectiveDate(), t.getExpireDate())) {
                    continue;
                }
                
                BigDecimal daily = t.getDailyProcessingTarget();
                if (daily == null || daily.compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }
                BigDecimal coef = stdQty.divide(daily, 2, RoundingMode.HALF_UP);
                PerformanceTarget upd = new PerformanceTarget();
                upd.setId(t.getId());
                upd.setKpiProcConvCoef(coef);
                upd.setUpdateTime(now);
                performanceTargetMapper.updateById(upd);
            }
        } catch (Exception e) {
            // 联动失败不影响主流程，但记录日志便于排查
            log.warn("syncTargetsKpiCoefByStd failed, stdId={}", std == null ? null : std.getId(), e);
        }
    }

    /**
     * 标准单发布时联动更新阶段绩效目标折算系数：
     * - 关联条件：单据类型编码命中 + 审核节点命中 + 生效区间有交集
     * - 折算系数 = 标准单量目标值 / 日处理量目标（保留2位小数）
     * - 仅更新 status=0/1 且 is_deleted=0 的目标
     */
    private int syncTargetsKpiCoefByStdOnSubmit(PerformanceStd std, Date now) {
        if (std == null || std.getStdOrderQtyTarget() == null) {
            return 0;
        }
        if (std.getStdOrderQtyTarget().compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }

        List<String> stdBillTypeCodes = splitSemicolon(std.getApplyBillTypeCode());
        List<String> stdNodes = splitSemicolon(std.getCurrentNode());
        if (stdBillTypeCodes.isEmpty() || stdNodes.isEmpty()) {
            return 0;
        }

        LambdaQueryWrapper<PerformanceTarget> qw = new LambdaQueryWrapper<>();
        qw.eq(PerformanceTarget::getIsDeleted, "0")
            .in(PerformanceTarget::getStatus, Arrays.asList("0", "1"));

        List<PerformanceTarget> targets = performanceTargetMapper.selectList(qw);
        if (targets == null || targets.isEmpty()) {
            return 0;
        }

        int updated = 0;
        for (PerformanceTarget t : targets) {
            if (!isRelatedTarget(stdBillTypeCodes, stdNodes, std, t)) {
                continue;
            }
            BigDecimal daily = t.getDailyProcessingTarget();
            if (daily == null || daily.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            BigDecimal coef = std.getStdOrderQtyTarget().divide(daily, 2, RoundingMode.HALF_UP);

            PerformanceTarget upd = new PerformanceTarget();
            upd.setId(t.getId());
            upd.setKpiProcConvCoef(coef);
            upd.setUpdateTime(now);
            int rows = performanceTargetMapper.updateById(upd);
            if (rows > 0) {
                updated++;
            }
        }
        return updated;
    }

    private boolean isRelatedTarget(List<String> stdBillTypeCodes, List<String> stdNodes, PerformanceStd std, PerformanceTarget t) {
        if (t == null || std == null) {
            return false;
        }
        if (StringUtils.isEmpty(t.getDocumentTypeCode()) || !stdBillTypeCodes.contains(t.getDocumentTypeCode())) {
            return false;
        }
        List<String> targetNodes = splitSemicolon(t.getCurrentNode());
        boolean nodeMatched = !targetNodes.isEmpty() && stdNodes.stream().anyMatch(targetNodes::contains);
        if (!nodeMatched) {
            return false;
        }
        return hasDateOverlap(std.getEffectiveDate(), std.getExpireDate(), t.getEffectiveDate(), t.getExpireDate());
    }

    private boolean hasDateOverlap(Date startA, Date endA, Date startB, Date endB) {
        if (startA == null || endA == null || startB == null || endB == null) {
            return true;
        }
        return !startA.after(endB) && !endA.before(startB);
    }

    /**
     * 判断某个“单据类型 + 审核节点”在给定时间段内是否已存在冲突记录。
     * 兼容历史数据 applyBillType/currentNode 使用 ; 存多值，因此使用 like 检索。
     */
    private boolean existsConflictForPair(String billType, String node, Date effectiveDate, Date expireDate, String excludeId) {
        LambdaQueryWrapper<PerformanceStd> query = new LambdaQueryWrapper<>();
        query.eq(PerformanceStd::getIsDeleted, "0")
                .like(PerformanceStd::getApplyBillType, billType)
                .like(PerformanceStd::getCurrentNode, node)
                .le(PerformanceStd::getEffectiveDate, expireDate)
                .ge(PerformanceStd::getExpireDate, effectiveDate)
                .last("limit 1");
        if (StringUtils.isNotEmpty(excludeId)) {
            query.ne(PerformanceStd::getId, excludeId);
        }
        return this.getOne(query) != null;
    }

    /**
     * 当新增一个“单据类型+节点”的新记录时：
     * - 找出历史记录中包含该单据类型/节点且时间区间冲突的记录
     * - 如果历史记录的 applyBillType 是多值（;），先把“其他单据类型”拆成新记录保留
     * - 再把冲突记录的 expireDate 切到新生效日前一秒（只处理“新记录更晚生效”的切割场景）
     */
    private void adjustExistingRangesForNewSingle(PerformanceStd incomingSingle, String excludeId) {
        Date newEffective = incomingSingle.getEffectiveDate();
        Date newExpire = incomingSingle.getExpireDate();
        Date now = DateUtils.getNowDate();

        LambdaQueryWrapper<PerformanceStd> query = new LambdaQueryWrapper<>();
        query.eq(PerformanceStd::getIsDeleted, "0")
                .like(PerformanceStd::getApplyBillType, incomingSingle.getApplyBillType())
                .like(PerformanceStd::getCurrentNode, incomingSingle.getCurrentNode());
        if (StringUtils.isNotEmpty(excludeId)) {
            query.ne(PerformanceStd::getId, excludeId);
        }

        // 只处理与新记录区间相交的旧记录
        query.le(PerformanceStd::getEffectiveDate, newExpire)
                .ge(PerformanceStd::getExpireDate, newEffective)
                .orderByAsc(PerformanceStd::getEffectiveDate);

        List<PerformanceStd> conflicts = this.list(query);
        if (conflicts.isEmpty()) {
            return;
        }

        for (PerformanceStd conflict : conflicts) {
            // 状态校正：已发布(status=1)且已过失效日期 -> 置为已失效(status=2)。未发布(status=0)不处理。
            normalizeStatusIfExpired(conflict, now);

            // 先把冲突记录的 applyBillType 拆分，把“其他单据类型”留存为新记录
            List<String> existingBillTypes = splitSemicolon(conflict.getApplyBillType());
            List<String> existingBillTypeCodes = splitSemicolon(conflict.getApplyBillTypeCode());
            if (existingBillTypes.size() > 1 && existingBillTypes.contains(incomingSingle.getApplyBillType())) {
                List<String> remaining = existingBillTypes.stream()
                        .filter(t -> !t.equals(incomingSingle.getApplyBillType()))
                        .toList();
                List<String> remainingCodes = buildRemainingCodes(existingBillTypes, existingBillTypeCodes, incomingSingle.getApplyBillType());

                // 保留剩余单据类型：复制一条记录
                if (!remaining.isEmpty()) {
                    PerformanceStd remainingRecord = new PerformanceStd();
                    BeanUtils.copyProperties(conflict, remainingRecord);
                    remainingRecord.setId(null);
                    remainingRecord.setApplyBillType(String.join(";", remaining));
                    if (!remainingCodes.isEmpty()) {
                        remainingRecord.setApplyBillTypeCode(String.join(";", remainingCodes));
                    }
                    remainingRecord.setCreateTime(DateUtils.getNowDate());
                    remainingRecord.setUpdateTime(null);
                    boolean saved = this.save(remainingRecord);
                    if (!saved) {
                        throw new ServiceException("拆分历史记录失败");
                    }
                }

                // 原冲突记录只保留当前单据类型
                conflict.setApplyBillType(incomingSingle.getApplyBillType());
                // 同步保留编码（若历史数据缺失或不齐则允许为空）
                if (existingBillTypeCodes.size() == existingBillTypes.size()) {
                    int idx = existingBillTypes.indexOf(incomingSingle.getApplyBillType());
                    if (idx >= 0) {
                        conflict.setApplyBillTypeCode(existingBillTypeCodes.get(idx));
                    }
                }
                conflict.setUpdateTime(DateUtils.getNowDate());
                boolean updated = this.updateById(conflict);
                if (!updated) {
                    throw new ServiceException("拆分历史记录失败");
                }
            }

            // 再把冲突记录的 currentNode 拆分：只让“命中的节点”参与时间切割，其他节点保持原区间不变
            List<String> existingNodes = splitSemicolon(conflict.getCurrentNode());
            if (existingNodes.size() > 1 && existingNodes.contains(incomingSingle.getCurrentNode())) {
                List<String> remainingNodes = existingNodes.stream()
                        .filter(n -> !n.equals(incomingSingle.getCurrentNode()))
                        .toList();

                if (!remainingNodes.isEmpty()) {
                    PerformanceStd remainingNodeRecord = new PerformanceStd();
                    BeanUtils.copyProperties(conflict, remainingNodeRecord);
                    remainingNodeRecord.setId(null);
                    remainingNodeRecord.setCurrentNode(String.join(";", remainingNodes));
                    remainingNodeRecord.setCreateTime(DateUtils.getNowDate());
                    remainingNodeRecord.setUpdateTime(null);
                    boolean saved = this.save(remainingNodeRecord);
                    if (!saved) {
                        throw new ServiceException("拆分历史记录审核节点失败");
                    }
                }

                conflict.setCurrentNode(incomingSingle.getCurrentNode());
                conflict.setUpdateTime(DateUtils.getNowDate());
                boolean updated = this.updateById(conflict);
                if (!updated) {
                    throw new ServiceException("拆分历史记录审核节点失败");
                }
            }

            // 切割时间：仅当冲突记录在新生效日期之前已经生效（即“旧记录 -> 新记录”按时间顺延）
            if (conflict.getEffectiveDate() != null
                    && conflict.getExpireDate() != null
                    && conflict.getEffectiveDate().before(newEffective)
                    && !conflict.getExpireDate().before(newEffective)) {

                Date newConflictExpire = minusOneSecond(newEffective);
                LambdaUpdateWrapper<PerformanceStd> update = new LambdaUpdateWrapper<>();
                update.eq(PerformanceStd::getId, conflict.getId())
                        .eq(PerformanceStd::getIsDeleted, "0")
                        .set(PerformanceStd::getExpireDate, newConflictExpire)
                        .set(PerformanceStd::getUpdateTime, DateUtils.getNowDate());

                // 若原本已发布(status=1)且切割后已过期，则状态置为2
                if ("1".equals(conflict.getStatus()) && newConflictExpire.before(now)) {
                    update.set(PerformanceStd::getStatus, "2");
                }

                boolean ok = this.update(update);
                if (!ok) {
                    throw new ServiceException("切割历史记录失效日期失败, 原因：并发限制");
                }
            }
        }
    }

    /**
     * 仅处理“已发布(status=1)”的记录：若已过失效日期则置为已失效(status=2)。
     * status=0(未发布)不做任何变更。
     */
    private void normalizeStatusIfExpired(PerformanceStd record, Date now) {
        if (record == null || now == null) {
            return;
        }
        if (!"1".equals(record.getStatus())) {
            return;
        }
        Date expire = record.getExpireDate();
        if (expire == null || !expire.before(now)) {
            return;
        }

        LambdaUpdateWrapper<PerformanceStd> update = new LambdaUpdateWrapper<>();
        update.eq(PerformanceStd::getId, record.getId())
                .eq(PerformanceStd::getIsDeleted, "0")
                .eq(PerformanceStd::getStatus, "1")
                .set(PerformanceStd::getStatus, "2")
                .set(PerformanceStd::getUpdateTime, DateUtils.getNowDate());
        this.update(update);
    }

    private List<String> splitSemicolon(String raw) {
        if (StringUtils.isEmpty(raw)) {
            return List.of();
        }
        String normalized = raw.replace("；", ";");
        String[] parts = normalized.split(";");
        List<String> res = new ArrayList<>();
        for (String p : parts) {
            String v = p == null ? "" : p.trim();
            if (!v.isEmpty()) {
                res.add(v);
            }
        }
        return res;
    }

    /**
     * 从“原单据类型列表 + 原编码列表”中，构造去掉 removedBillType 后的编码列表。
     * 若编码列表缺失或长度不一致，则返回空列表（表示不处理编码拆分）。
     */
    private List<String> buildRemainingCodes(List<String> billTypes, List<String> billTypeCodes, String removedBillType) {
        if (billTypes == null || billTypeCodes == null) {
            return List.of();
        }
        if (billTypeCodes.size() != billTypes.size()) {
            return List.of();
        }
        List<String> res = new ArrayList<>();
        for (int i = 0; i < billTypes.size(); i++) {
            if (!billTypes.get(i).equals(removedBillType)) {
                String code = billTypeCodes.get(i);
                if (StringUtils.isNotEmpty(code)) {
                    res.add(code);
                } else {
                    res.add("");
                }
            }
        }
        return res;
    }

    private Date minusOneSecond(Date date) {
        return new Date(date.getTime() - 1000L);
    }

    private Date defaultFarFuture() {
        LocalDateTime dt = LocalDateTime.of(2099, 12, 31, 23, 59, 59);
        Instant instant = dt.atZone(ZoneId.systemDefault()).toInstant();
        return Date.from(instant);
    }

}
