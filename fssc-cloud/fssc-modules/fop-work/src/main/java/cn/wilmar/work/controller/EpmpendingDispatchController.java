package cn.wilmar.work.controller;

import java.util.*;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.work.constant.WorkCommonConstants;
import cn.wilmar.work.domain.*;
import cn.wilmar.work.service.IEpmpendingService;
import cn.wilmar.work.service.IPositionPermitService;
import cn.wilmar.work.service.impl.EpmpendingFlowServiceImpl;
import cn.wilmar.work.service.user.FocUserService;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import cn.wilmar.work.service.IEpmpendingDispatchService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * EPM作业代办派单记录Controller
 *
 * @author kongjie
 * @date 2024-01-10
 */
@Slf4j
@RestController
@RequestMapping("/EpmpendingDispatch")
public class EpmpendingDispatchController extends BaseController
{
    @Autowired
    private IEpmpendingDispatchService epmpendingDispatchService;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    @Autowired
    private IEpmpendingService epmpendingService;

    @Autowired
    private EpmpendingFlowServiceImpl epmpendingFlowService;

    @Autowired
    private IPositionPermitService positionPermitService;

    @Autowired
    private FocUserService focUserService;

    private final RedissonClient redissonClient;

    // 超时施放时间
    private static final long LOCK_KEY_TIME = 10L;
    // 等待时间
    private static final long LOCK_WAIT_TIME = 0L;

    @Autowired
    public EpmpendingDispatchController(RedissonClient redissonClient) {
        this.redissonClient = redissonClient;
    }


    /**
     * 根据userCode取出username
     * 返回: 如果能查到用户，则返回姓名；否则返回员工号
     * @author kongjie
     */
    public String getNameByCode(String userCode){
        if ("-".equals(userCode)){
            return userCode;
        }
        if (StringUtils.isNotEmpty(userCode)) {
            FopSysUser sysUser = remoteFopSystemService.getUserByUserCode(userCode, SecurityConstants.INNER).getData();
            if (sysUser!=null){
                return sysUser.getNickName();
            }else{
                return userCode;
            }
        }else {
            return userCode;
        }
    }

    /**
     * 查询EPM作业代办派单记录列表
     */
//    @RequiresPermissions("work:EpmpendingDispatch:list")
    @GetMapping("/list")
    public TableDataInfo list(EpmpendingDispatch epmpendingDispatch)
    {
        startPage();
        List<EpmpendingDispatch> list = epmpendingDispatchService.selectEpmpendingDispatchList(epmpendingDispatch);
        for (EpmpendingDispatch item : list) {
            item.setUserNameOwnerDesc(getNameByCode(item.getUserNameOwner()));
            item.setUserNameDispatchDesc(getNameByCode(item.getUserNameDispatch()));
            item.setCreateByDesc(getNameByCode(item.getCreateBy()));
        }
        return getDataTable(list);
    }

    /**
     * 导出EPM作业代办派单记录列表
     */
    @RequiresPermissions("work:EpmpendingDispatch:export")
    @FopLog(title = "派单记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, EpmpendingDispatch epmpendingDispatch)
    {
        long count = epmpendingDispatchService.selectEpmpendingDispatchCount(epmpendingDispatch);
        if (count > WorkCommonConstants.MAX_EXPORT_ROW_COUNT) {
            throw new ServiceException(StringUtils.format("导出数据不能超过{}条，请缩小查询范围！", WorkCommonConstants.MAX_EXPORT_ROW_COUNT));
        }
        List<EpmpendingDispatch> list = epmpendingDispatchService.selectEpmpendingDispatchList(epmpendingDispatch);
        ExcelUtil<EpmpendingDispatch> util = new ExcelUtil<EpmpendingDispatch>(EpmpendingDispatch.class);
        util.exportExcel(response, list, "派单记录");
    }

    /**
     * 获取EPM作业代办派单记录详细信息
     */
//    @RequiresPermissions("work:EpmpendingDispatch:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(epmpendingDispatchService.selectEpmpendingDispatchById(id));
    }


    /**
     * 根据指定的岗位类别查询有权限的员工 1
     */
    @PostMapping("/filter/user")
    public R filterUser(@RequestBody List<String> epmpendingIdList){
        List<Epmpending> epmpendingList = epmpendingService.listByDocumentIds(epmpendingIdList);
        Set<String> nodeSet = new HashSet<>();
        for (Epmpending item : epmpendingList) {
            nodeSet.add(item.getCurrentNode());
        }
        List<PositionPermit> positionPermitList = positionPermitService.listByPostDescs(nodeSet.stream().toList());
        Set<String> userCodeSet = new HashSet<>();
        for (PositionPermit item : positionPermitList) {
            userCodeSet.add(item.getUserCode());
        }
        List<FopSysUser> fopSysUsers = remoteFopSystemService.listBatchByUsercode(userCodeSet.stream().toList()).getData();
        return R.ok(fopSysUsers);
    }

    /**
     * 派单（使用存储过程）
     * ps. userNameOwner实际上存储的是userCode
     */
    @RequiresPermissions("work:EpmpendingDispatch:add")
    @FopLog(title = "派单操作", businessType = BusinessType.UPDATE)
    @PostMapping
    @Transactional
    public AjaxResult add(@RequestBody EpmpendingDispatch epmpendingDispatch) {
        String userName = SecurityContextHolder.getUserName();

        List<EpmpendingDispatch> eList = new ArrayList<>();
        StringBuffer returnMsg = new StringBuffer();

        // 注意，这里的documentList实际上是 idList
        for (String id : epmpendingDispatch.getDocuMentList()) {
            // 根据id查询epmpending
            Epmpending epmpending = epmpendingService.getById(id);
            // 分布式锁 根据单据号+轮次加锁（在数据库也是uk）
            String lockKey = epmpending.getDocumentNumber() + "-" + epmpending.getPushTimes();
            RLock lock = redissonClient.getLock(lockKey);
            try {
                boolean acquired = lock.tryLock(LOCK_WAIT_TIME, LOCK_KEY_TIME, TimeUnit.SECONDS);
                if (acquired) {
                    // 检查该单据的bill_flag, 如果!=3则不允许派单
                    if ("3".equals(epmpending.getBillFlag())) {
                        // 领单人usercode
                        String userCodeOwner = epmpendingDispatch.getUserNameOwner();
                        Map<String, Object> paramMap = new HashMap<>();
                        paramMap.put("document_number", epmpending.getDocumentNumber());
                        paramMap.put("document_pushtimes", epmpending.getPushTimes());
                        paramMap.put("user_name", userCodeOwner);
                        FopSysUser sysUser =remoteFopSystemService.getUserByUserCode(userCodeOwner,SecurityConstants.INNER).getData();
                        String ownerName = sysUser.getNickName();
                        paramMap.put("owner_name", ownerName);
                        paramMap.put("oper_name", focUserService.getCurrentUsrCode());
                        Integer urgentNum = 0;
                        //优先级增加的天数
                        if (epmpendingDispatch.getIsUrgent() != null && epmpendingDispatch.getIsUrgent().equals("1")) {
                            urgentNum = 2;
                        }
                        paramMap.put("is_urgent", urgentNum);
                        paramMap.put("urgent_reason", epmpendingDispatch.getUrgentReason());
                        epmpendingDispatchService.dispatchFlowDocumentNumber(paramMap);
                        // 是否派单成功，1：成功，0：失败。
                        String dispatchFlag = (String) paramMap.get("dispatchFlag");
                        // 派单错误信息
                        String errorMsg = (String) paramMap.get("errorMsg");
                        returnMsg.append(epmpending.getDocumentNumber() + ":" + (("1".equals(dispatchFlag) ? "派单成功" : "派单失败")) + (("1".equals(dispatchFlag) ? "" : "，原因：" + errorMsg)) + "\n");

                        if ("1".equals(dispatchFlag)) {
                            // 派单成功，将对应epmpendingFlow的start_time置为“-”
                            LambdaUpdateWrapper<EpmpendingFlow> flowLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                            flowLambdaUpdateWrapper.eq(EpmpendingFlow::getDocumentNumber, epmpending.getDocumentNumber())
                                    .eq(EpmpendingFlow::getPushTimes, epmpending.getPushTimes())
                                    .set(EpmpendingFlow::getStartTime, "-");
                            epmpendingFlowService.update(null, flowLambdaUpdateWrapper);
                        }
                    }
                    // bill_flag!=3不允许派单
                    else {
                        returnMsg.append(epmpending.getDocumentNumber() + ": 派单失败，原因：单据状态不为3，不允许派单\n");
                    }
                }else{
                    returnMsg.append(epmpending.getDocumentNumber() + ": 派单失败，原因：系统繁忙，请稍后重试\n");
                }
            }catch (Exception e){
                String errorMsg = String.format("分布式锁报错：\"%s\"单据正在被其他业务操作占用，请稍后重试", epmpending.getDocumentNumber());
                log.error(errorMsg);
                return AjaxResult.error(e.getMessage());
            }finally {
                //释放锁
                if (lock != null && lock.isHeldByCurrentThread()) {
                    lock.unlock();
                }
            }
        }
        //插入派单记录表
        epmpendingDispatchService.saveBatch(eList);
        return AjaxResult.success(returnMsg);
    }

    /**
     * 修改EPM作业代办派单记录
     */
    @RequiresPermissions("work:EpmpendingDispatch:edit")
    @FopLog(title = "派单记录", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EpmpendingDispatch epmpendingDispatch)
    {
        return toAjax(epmpendingDispatchService.saveOrUpdate(epmpendingDispatch));
    }

    /**
     * 删除EPM作业代办派单记录
     */
    @RequiresPermissions("work:EpmpendingDispatch:remove")
    @FopLog(title = "派单记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(epmpendingDispatchService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 下载导入模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<EpmpendingDispatch> util = new ExcelUtil<>(EpmpendingDispatch.class);
        util.importTemplateExcel(response, "EPM作业代办派单记录数据模板");
    }

    /**
     * 导入EPM作业代办派单记录
     */
    @FopLog(title = "派单记录", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:EpmpendingDispatch:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<EpmpendingDispatch> util = new ExcelUtil<>(EpmpendingDispatch.class);
        List<EpmpendingDispatch> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = epmpendingDispatchService.importEpmpendingDispatch(dataList, updateSupport, operName);
        return success(message);
    }

}
