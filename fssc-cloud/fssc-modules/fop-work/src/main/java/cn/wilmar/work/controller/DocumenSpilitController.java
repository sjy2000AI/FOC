package cn.wilmar.work.controller;

import java.lang.reflect.Field;
import java.util.*;
import java.io.IOException;
import java.util.stream.Collectors;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.work.domain.*;
import cn.wilmar.work.service.*;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.aspectj.weaver.loadtime.Aj;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;

import com.ruoyi.common.core.web.page.TableDataInfo;

import static com.baomidou.mybatisplus.extension.toolkit.Db.getOne;

/**
 * 分单规则Controller
 *
 * @author kongjie
 * @date 2024-01-14
 */
@RestController
@RequestMapping("/DocumenSpilit")
public class DocumenSpilitController extends BaseController
{
    @Autowired
    private IDocumenSpilitService documenSpilitService;

    @Autowired
    private IDocumenSpilitTurnoverService documenSpilitTurnoverService;

    @Autowired
    private IPositionDescService positionDescService;

    @Autowired
    private IWorkDocumenMdataService workDocumenMdataService;

    @Autowired
    private IDocumenBusinesstypeService documenBusinesstypeService;

    @Autowired
    private IDocumenCosttypeService costtypeService;

    @Autowired
    private IDocumenFlowtypeService flowtypeService;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;
    /**
     * 查询分单规则列表
     */
//    @RequiresPermissions("work:DocumenSpilit:list")
    @GetMapping("/list")
    public TableDataInfo list(DocumenSpilit documenSpilit)
    {
        startPage();
        List<DocumenSpilit> list = documenSpilitService.selectDocumenSpilitList(documenSpilit);

        if (CollUtil.isNotEmpty(list)){
            // 装配一审、二审、退单的岗位描述
            // 用hashset去重（减少查询量）
            Set<String> postCodeSet = new HashSet<>();
            for (DocumenSpilit item : list) {
                String secondId = item.getSecondId();
                if (!StringUtils.isEmpty(secondId)) {
                    List<DocumenSpilit> spilits = documenSpilitService.list(new QueryWrapper<DocumenSpilit>().lambda().eq(DocumenSpilit::getSecondId,secondId).eq(DocumenSpilit::getIsDeleted,0));
                    if (!CollectionUtils.isEmpty(spilits)) {
                        String res = spilits.stream().map(DocumenSpilit::getCostClass).collect(Collectors.joining(","));
                        item.setCostClass(res);
                    }
                }
                if(!("-".equals(item.getAuditPostFirst()))){
                    postCodeSet.add(item.getAuditPostFirst());
                }
                if(!("-".equals(item.getAuditPostSecond()))) {
                    postCodeSet.add(item.getAuditPostSecond());
                }
                if(!("-".equals(item.getAuditPostReject()))) {
                    postCodeSet.add(item.getAuditPostReject());
                }
            }
            List<String> postCodeList = postCodeSet.stream().toList();
            List<PositionDesc> positionDescList = positionDescService.listByPostCodes(postCodeList);
            Map<String, List<PositionDesc>> positionDescMap =
                    positionDescList.stream().collect(Collectors.groupingBy(PositionDesc::getPostDesc));

            for (DocumenSpilit item : list) {
                // 一审
                List<PositionDesc> positionDescList1 = positionDescMap.get(item.getAuditPostFirst());
                if (CollUtil.isNotEmpty(positionDescList1)){
                    item.setAuditPostFirstDesc(positionDescList1.get(0).getPostName());
                }
                // 二审
                List<PositionDesc> positionDescList2 = positionDescMap.get(item.getAuditPostSecond());
                if (CollUtil.isNotEmpty(positionDescList2)){
                    item.setAuditPostSecondDesc(positionDescList2.get(0).getPostName());
                }
                // 退单
                List<PositionDesc> positionDescList3 = positionDescMap.get(item.getAuditPostReject());
                if (CollUtil.isNotEmpty(positionDescList3)){
                    item.setAuditPostRejectDesc(positionDescList3.get(0).getPostName());
                }
            }
        }
        return getDataTable(list);
    }

    /**
     * 导出分单规则列表
     */
    @RequiresPermissions("work:DocumenSpilit:export")
    @FopLog(title = "分单规则", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DocumenSpilit documenSpilit)
    {
        List<DocumenSpilit> list = documenSpilitService.selectDocumenSpilitList(documenSpilit);
        if (CollUtil.isNotEmpty(list)){
            // 装配一审、二审、退单的岗位描述
            // 用hashset去重（减少查询量）
            Set<String> postCodeSet = new HashSet<>();
            for (DocumenSpilit item : list) {
                String secondId = item.getSecondId();
                if (!StringUtils.isEmpty(secondId)) {
                    List<DocumenSpilit> spilits = documenSpilitService.list(new QueryWrapper<DocumenSpilit>().lambda().eq(DocumenSpilit::getSecondId,secondId).eq(DocumenSpilit::getIsDeleted,0));
                    if (!CollectionUtils.isEmpty(spilits)) {
                        String res = spilits.stream().map(DocumenSpilit::getCostClass).collect(Collectors.joining(","));
                        item.setCostClass(res);
                    }
                }
                if(!("-".equals(item.getAuditPostFirst()))){
                    postCodeSet.add(item.getAuditPostFirst());
                }
                if(!("-".equals(item.getAuditPostSecond()))) {
                    postCodeSet.add(item.getAuditPostSecond());
                }
                if(!("-".equals(item.getAuditPostReject()))) {
                    postCodeSet.add(item.getAuditPostReject());
                }
            }
            List<String> postCodeList = postCodeSet.stream().toList();
            List<PositionDesc> positionDescList = positionDescService.listByPostCodes(postCodeList);
            Map<String, List<PositionDesc>> positionDescMap =
                    positionDescList.stream().collect(Collectors.groupingBy(PositionDesc::getPostDesc));

            for (DocumenSpilit item : list) {
                // 一审
                List<PositionDesc> positionDescList1 = positionDescMap.get(item.getAuditPostFirst());
                if (CollUtil.isNotEmpty(positionDescList1)){
                    item.setAuditPostFirstDesc(positionDescList1.get(0).getPostName());
                }
                // 二审
                List<PositionDesc> positionDescList2 = positionDescMap.get(item.getAuditPostSecond());
                if (CollUtil.isNotEmpty(positionDescList2)){
                    item.setAuditPostSecondDesc(positionDescList2.get(0).getPostName());
                }
                // 退单
                List<PositionDesc> positionDescList3 = positionDescMap.get(item.getAuditPostReject());
                if (CollUtil.isNotEmpty(positionDescList3)){
                    item.setAuditPostRejectDesc(positionDescList3.get(0).getPostName());
                }
            }
        }
        ExcelUtil<DocumenSpilit> util = new ExcelUtil<DocumenSpilit>(DocumenSpilit.class);
        util.exportExcel(response, list, "分单规则数据");
    }

    /**
     * 获取分单规则详细信息
     */
    @GetMapping(value ={"/","/{id}"} )
    public AjaxResult getInfo(@PathVariable(value = "id", required = false) String id)
    {
        AjaxResult ajax = AjaxResult.success();
        ajax.put("businesstypes",documenBusinesstypeService.selectAllBu());
        ajax.put("costtypes",costtypeService.selectAllCo());
        ajax.put("flowtypes",flowtypeService.selectAllFl());
        DocumenSpilit documenSpilit =documenSpilitService.selectDocumenSpilitById(id);
        if (documenSpilit!= null){
            String secondId = documenSpilit.getSecondId();
            if (!StringUtils.isEmpty(secondId)) {
                List<DocumenSpilit> spilits = documenSpilitService.list(new QueryWrapper<DocumenSpilit>().lambda().eq(DocumenSpilit::getSecondId,secondId).eq(DocumenSpilit::getIsDeleted,0));
                if (!CollectionUtils.isEmpty(spilits)) {
                    List<String> costClassList = spilits.stream()
                            .map(DocumenSpilit::getCostClass)
                            .collect(Collectors.toList());
                    ajax.put("costClassList",costClassList);
                }
            }
        }
        ajax.put(AjaxResult.DATA_TAG,documenSpilit);
        return ajax;
    }

    /**
     * 新增分单规则
     */
    @RequiresPermissions("work:DocumenSpilit:add")
    @FopLog(title = "分单规则", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody DocumenSpilitReq documenSpilitReq)
    {
        DocumenSpilit documenSpilit = new DocumenSpilit();
        BeanUtils.copyProperties(documenSpilitReq,documenSpilit);
        List<String> costClassList = documenSpilitReq.getCostClass();

        // 一审、二审、退单岗位为null时设置为"-"
        if (StringUtils.isEmpty(documenSpilit.getAuditPostFirst())){
            documenSpilit.setAuditPostFirst("-");
        }
        if (StringUtils.isEmpty(documenSpilit.getAuditPostSecond())){
            documenSpilit.setAuditPostSecond("-");
        }
        if (StringUtils.isEmpty(documenSpilit.getAuditPostReject())){
            documenSpilit.setAuditPostReject("-");
        }
        // 二审生效条件
        if ("1".equals(documenSpilit.getPostSecondActiveCondition())){
            documenSpilit.setIsPostSecondActive(true);
        }else{
            documenSpilit.setIsPostSecondActive(false);
        }
        documenSpilit.setCreateBy(SecurityContextHolder.getUserName());
        documenSpilit.setCreateTime(new Date());

        String uuid = UUID.randomUUID().toString();
        for (String s : costClassList) {
            documenSpilit.setCostClass(s);
            documenSpilit.setSecondId(uuid);

            // 数据库检测是否已经存在
            QueryWrapper<DocumenSpilit> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("flowtype", documenSpilit.getFlowtype())
                    .eq("cost_class", s)
                    .eq("businesstype", documenSpilit.getBusinesstype())
                    .eq("audit_result_cvm", documenSpilit.getAuditResultCvm())
                    .eq("applicant_credit", documenSpilit.getApplicantCredit())
                    .eq("sell_org", documenSpilit.getSellOrg())
                    .eq("group_name", documenSpilit.getGroupName())
                    .eq("system_code", documenSpilit.getSystemCode())
                    .eq("client", documenSpilit.getClient())
                    .eq("invoice_method_txt", documenSpilit.getInvoiceMethodTxt())
                    .eq("level_min_score", documenSpilit.getLevelMinScore())
                    .eq("level_max_score", documenSpilit.getLevelMaxScore());
            if (documenSpilitService.count(queryWrapper) > 0) {
                return error("(ﾟДﾟ)ﾉ已经存在新增数据项相同的数据，添加失败");
            }
            boolean b = documenSpilitService.save(documenSpilit);
            documenSpilit.setId(null);
            if (!b){
                return error("添加失败");
            }
        }
        return success("添加成功");
    }


    /**
     * 修改分单规则
     */
    @RequiresPermissions("work:DocumenSpilit:edit")
    @FopLog(title = "分单规则", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody DocumenSpilitReq documenSpilitReq) throws Exception {
        DocumenSpilit documenSpilit = new DocumenSpilit();
        BeanUtils.copyProperties(documenSpilitReq,documenSpilit);
        DocumenSpilitCopy documenSpilitCopy =new DocumenSpilitCopy();
        BeanUtils.copyProperties(documenSpilitReq,documenSpilitCopy);
        List<String> costClassList = documenSpilitReq.getCostClass();
        List<String> oldCostClassList= documenSpilitService.getCost(documenSpilitReq.getSecondId());
        //新增的
        List<String> added = new ArrayList<>(costClassList);
        added.removeAll(oldCostClassList);
        //减少的
        List<String> removed = new ArrayList<>(oldCostClassList);
        removed.removeAll(costClassList);
        //不变的
        List<String> unchanged = new ArrayList<>(costClassList);
        unchanged.retainAll(oldCostClassList);
        // 一审、二审、退单岗位为null时设置为"-"
        if (StringUtils.isEmpty(documenSpilit.getAuditPostFirst())){
            documenSpilit.setAuditPostFirst("-");
        }
        if (StringUtils.isEmpty(documenSpilit.getAuditPostSecond())){
            documenSpilit.setAuditPostSecond("-");
        }
        if (StringUtils.isEmpty(documenSpilit.getAuditPostReject())){
            documenSpilit.setAuditPostReject("-");
        }
        // 二审生效条件
        if ("1".equals(documenSpilit.getPostSecondActiveCondition())){
            documenSpilit.setIsPostSecondActive(true);
        }else{
            documenSpilit.setIsPostSecondActive(false);
        }

        for (String s : added) {
            documenSpilit.setCostClass(s);
            documenSpilit.setSecondId(documenSpilitReq.getSecondId());
            documenSpilit.setId(null);
            documenSpilit.setCreateBy(SecurityContextHolder.getUserName());
            documenSpilit.setCreateTime(new Date());
            boolean b = documenSpilitService.save(documenSpilit);
            if (!b){
                return error("修改失败");
            }
            String username =SecurityContextHolder.getUserName();
            DocumenSpilitTurnover documenSpilitTurnover =new DocumenSpilitTurnover();
            documenSpilitTurnover.setRecordId(documenSpilitReq.getId());
            documenSpilitTurnover.setEvent("作业中心");
            documenSpilitTurnover.setFunctionModue("分单规则");
            documenSpilitTurnover.setChangeType("cost_class");
            documenSpilitTurnover.setChangeName("费用小类(新增)");
            documenSpilitTurnover.setOldValue("");
            documenSpilitTurnover.setNewValue(s);
            documenSpilitTurnover.setCreateBy(username);
            R<FopSysUser> wuxSysUser =remoteFopSystemService.getUserByUsername(username, SecurityConstants.INNER);
            String nickname =wuxSysUser.getData().getNickName();
            documenSpilitTurnover.setCreateName(nickname);
            documenSpilitTurnover.setCreateTime(new Date());
            documenSpilitTurnoverService.save(documenSpilitTurnover);
        }
        for (String s : removed) {
            String username =SecurityContextHolder.getUserName();
            DocumenSpilitTurnover documenSpilitTurnover =new DocumenSpilitTurnover();
            documenSpilitTurnover.setRecordId(documenSpilitReq.getId());
            documenSpilitTurnover.setEvent("作业中心");
            documenSpilitTurnover.setFunctionModue("分单规则");
            documenSpilitTurnover.setChangeType("cost_class");
            documenSpilitTurnover.setChangeName("费用小类(删除)");
            documenSpilitTurnover.setOldValue(s);
            documenSpilitTurnover.setNewValue("");
            documenSpilitTurnover.setCreateBy(username);
            R<FopSysUser> wuxSysUser =remoteFopSystemService.getUserByUsername(username, SecurityConstants.INNER);
            String nickname =wuxSysUser.getData().getNickName();
            documenSpilitTurnover.setCreateName(nickname);
            documenSpilitTurnover.setCreateTime(new Date());
            documenSpilitTurnoverService.save(documenSpilitTurnover);
            documenSpilitService.deleteDocumenSpilitByCo(documenSpilitReq.getSecondId(),s,username);
        }
        boolean isFirstLoop = true; // 添加标志变量
        for(String s :unchanged){
            // 获取当前记录的 id
            DocumenSpilit existingDocumenSpilit = documenSpilitService.getBySecondIdAndCostClass(documenSpilitReq.getSecondId(), s);
            DocumenSpilitCopy documenSpilitCopyAian =new DocumenSpilitCopy();
            BeanUtils.copyProperties(existingDocumenSpilit,documenSpilitCopyAian);
            if (existingDocumenSpilit != null) {
                // 数据库检测是否已经存在，排除自身
                QueryWrapper<DocumenSpilit> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("flowtype", documenSpilit.getFlowtype())
                        .eq("cost_class", s)
                        .eq("businesstype", documenSpilit.getBusinesstype())
                        .eq("audit_result_cvm", documenSpilit.getAuditResultCvm())
                        .eq("applicant_credit", documenSpilit.getApplicantCredit())
                        .eq("sell_org", documenSpilit.getSellOrg())
                        .eq("group_name", documenSpilit.getGroupName())
                        .eq("system_code", documenSpilit.getSystemCode())
                        .eq("client", documenSpilit.getClient())
                        .eq("invoice_method_txt", documenSpilit.getInvoiceMethodTxt())
                        .eq("level_min_score", documenSpilit.getLevelMinScore())
                        .eq("level_max_score", documenSpilit.getLevelMaxScore())
                        .ne("id", existingDocumenSpilit.getId());
                if (documenSpilitService.count(queryWrapper) > 0) {
                    return error("Σ(っ °Д °;)っ已经存在与修改后数据项相同的数据，修改失败");
                }
                documenSpilitService.updateDocumenSpilit(documenSpilit, s);
            }
            if (isFirstLoop) {
                Map<String, String[]> chages = getChages(documenSpilitCopyAian, documenSpilitCopy);
                chages.forEach((k, v) -> {
                    DocumenSpilitTurnover documenSpilitTurnover = new DocumenSpilitTurnover();
                    documenSpilitTurnover.setRecordId(documenSpilitReq.getId());
                    String data = getData(k);
                    String colum = documenSpilitService.getColum(data);
                    documenSpilitTurnover.setChangeType(k);
                    documenSpilitTurnover.setChangeName(colum);
                    documenSpilitTurnover.setNewValue(v[1]);
                    documenSpilitTurnover.setOldValue(v[0]);
                    String username = FopSecurityUtils.getUsername();
                    documenSpilitTurnover.setCreateBy(username);
                    R<FopSysUser> wuxSysUser = remoteFopSystemService.getUserByUsername(username, SecurityConstants.INNER);
                    String nickname = wuxSysUser.getData().getNickName();
                    documenSpilitTurnover.setCreateName(nickname);
                    documenSpilitTurnover.setCreateTime(new Date());
                    documenSpilitTurnover.setEvent("作业中心");
                    documenSpilitTurnover.setFunctionModue("分单规则");
                    documenSpilitTurnoverService.save(documenSpilitTurnover);
                });
                isFirstLoop = false; // 首轮比较并保存后，将标志设为 false
            }
        }
        return success("添加成功");
    }

    public static Map<String,String[]> getChages(DocumenSpilitCopy Record1,DocumenSpilitCopy Record2) throws Exception {
        HashMap<String, String[]> map = new HashMap<>();
        Class<DocumenSpilitCopy> documenSpilitClass = DocumenSpilitCopy.class;
        Field[] declaredFields = documenSpilitClass.getDeclaredFields();
        for (Field declaredField : declaredFields) {
            declaredField.setAccessible(true);
            Object value1  = declaredField.get(Record1);
            Object value2  = declaredField.get(Record2);
            // 完善条件判断：处理其中一个值为null的情况
            boolean areDifferent = false;
            if (value1 == null && value2 != null) {
                areDifferent = true;
            } else if (value1 != null && value2 == null) {
                areDifferent = true;
            } else if (value1 != null && !value1.equals(value2)) {
                areDifferent = true;
            }
            if (areDifferent) {
                String name = declaredField.getName();
                String val1Str = value1 != null ? value1.toString() : null;
                String val2Str = value2 != null ? value2.toString() : null;
                map.put(name, new String[]{val1Str, val2Str});
            }
        }
        return map;
    }

    public static String getData(String camelCase) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < camelCase.length(); i++) {
            char currentChar = camelCase.charAt(i);
            if (Character.isUpperCase(currentChar) && i > 0) {
                result.append('_');
            }
            result.append(Character.toLowerCase(currentChar));
        }
        return result.toString();
    }

    /**
     * 删除分单规则
     */
    @RequiresPermissions("work:DocumenSpilit:remove")
    @FopLog(title = "分单规则", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        String username=FopSecurityUtils.getLoginUser().getSysUser().getUserName();
        return toAjax(documenSpilitService.deleteDocumenSpilitByIds(ids,username));
    }

    /**
     * 根据员工号 userCode 更新 isDeleted 字段为2
     *
     * @param userCode 员工号
     * @return 更新结果
     */

    @PostMapping("/deleteStatus/{userCode}")
    public AjaxResult deleteStatus(@PathVariable("userCode")String userCode) {
        try {
            int result = documenSpilitService.updateIsDeletedByUserCode(userCode);
            if (result > 0) {
                return AjaxResult.success("更新成功");
            } else {
                return AjaxResult.error("该员工未持有其他岗位权限");
            }
        } catch (Exception e) {
            return AjaxResult.error("更新失败: " + e.getMessage());
        }
    }


    /**
     * 根据员工号 userCode 更新 isDeleted 字段为0
     *
     * @param userCode 员工号
     * @return 更新结果
     */

    @PostMapping("/revertStatus/{userCode}")
    public AjaxResult revertStatus(@PathVariable("userCode")String userCode) {
        try {
            int result = documenSpilitService.updateBackIsDeletedByUserCode(userCode);
            if (result > 0) {
                return AjaxResult.success("更新成功");
            } else {
                return AjaxResult.error("该员工未持有其他岗位权限");
            }
        } catch (Exception e) {
            return AjaxResult.error("更新失败: " + e.getMessage());
        }
    }
    /**
     * 下载导入模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<DocumenSpilit> util = new ExcelUtil<>(DocumenSpilit.class);
        util.importTemplateExcel(response, "分单规则数据模板");
    }

    /**
     * 导入分单规则
     */
    @FopLog(title = "分单规则", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:DocumenSpilit:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<DocumenSpilit> util = new ExcelUtil<>(DocumenSpilit.class);
        List<DocumenSpilit> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        List<DocumenSpilit> newDataList = new ArrayList<>();
        for (DocumenSpilit item : dataList) {
            String costClassStr=item.getCostClass();
            if(StringUtils.isNotEmpty(costClassStr)){
                String[] costClasses = costClassStr.split(",");
                String uuid = UUID.randomUUID().toString();
                for (String costClass : costClasses) {
                    // 创建新的 DocumenSpilit 对象
                    DocumenSpilit newItem = new DocumenSpilit();
                    BeanUtils.copyProperties(item,newItem);
                    WorkDocumenMdata workDocumenMdata= workDocumenMdataService.selectWorkDocumenMdataByCode(item.getDocumentTypeCode());
                    String DocumentDesc=workDocumenMdata.getDocumentTypeDesc();
                    newItem.setDocumentTypeDesc(DocumentDesc);
                    // 一审、二审、退单岗位为null时设置为"-"
                    if (StringUtils.isEmpty(item.getAuditPostFirst())){
                        newItem.setAuditPostFirst("-");
                    }
                    if (StringUtils.isEmpty(item.getAuditPostSecond())){
                        newItem.setAuditPostSecond("-");
                    }
                    if (StringUtils.isEmpty(item.getAuditPostReject())){
                        newItem.setAuditPostReject("-");
                    }
                    // 二审生效条件
                    if ("1".equals(item.getPostSecondActiveCondition())){
                        newItem.setIsPostSecondActive(true);
                    }else{
                        newItem.setIsPostSecondActive(false);
                    }
                    newItem.setSecondId(uuid);
                    newItem.setCreateBy(SecurityContextHolder.getUserName());
                    newItem.setCreateTime(new Date());
                    // 设置新的 costClass 值
                    newItem.setCostClass(costClass);
                    newDataList.add(newItem);
                }
            }
        }
        String message = documenSpilitService.importDocumenSpilit(newDataList, updateSupport, operName);
        return success(message);
    }

    /**
     * 执行分单逻辑
     * @author kongjie
     */
    @FopLog(title = "分单规则-手动执行分单", businessType = BusinessType.UPDATE)
    @GetMapping("/doSplit/{ids}")
    public AjaxResult doSplit(@PathVariable String ids){
        try {
            String res = documenSpilitService.doSplit(ids);
            return AjaxResult.success(res);
        }catch (Exception e){
            logger.error("分单执行存在失败, 原因："+e);
            return AjaxResult.error("分单执行存在失败, 原因："+e.getMessage());
        }
    }
}
