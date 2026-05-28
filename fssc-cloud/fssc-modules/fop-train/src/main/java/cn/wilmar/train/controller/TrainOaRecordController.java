package cn.wilmar.train.controller;

import cn.wilmar.train.domain.TrainOaRecord;
import cn.wilmar.train.domain.TrainOaRecordTurnover;
import cn.wilmar.train.service.ITrainOaRecordService;
import cn.wilmar.train.service.ITrainOaRecordTurnoverService;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.*;

/**
 * 考勤结算Controller
 *
 * @author shijunyi
 * @date 2024-07-02
 */
@Api("考勤结算")
@RestController
@RequestMapping("/OaRecord")
public class TrainOaRecordController extends BaseController
{
    @Autowired
    private ITrainOaRecordService trainOaRecordService;
    @Autowired
    private ITrainOaRecordTurnoverService trainOaRecordTurnoverService;

    @Resource
    private RemoteFopSystemService remoteFopSystemService;
    @GetMapping("getMonthData")
    public void getMonthData(String year,String month,String dateString) {
        new Thread(()-> trainOaRecordService.getMonthData(year,month,dateString)).start();
    }

    @GetMapping("getinterfile")
    public R getinterfile(String dateString) {
       return trainOaRecordService.getinterfile(dateString);
    }

    @GetMapping("getunfile")
    public R getunfile(String dateString) {
        return trainOaRecordService.getunfile(dateString);
    }

    @ApiOperation("查询列表")
    @RequiresPermissions("train:OaRecord:list")
    @GetMapping("/list")
    public TableDataInfo list(TrainOaRecord trainOaRecord)
    {
        startPage();
        List<TrainOaRecord> list = trainOaRecordService.selectTrainOaRecordList(trainOaRecord);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("train:OaRecord:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(trainOaRecordService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("train:OaRecord:export")
    @FopLog(title = "考勤结算", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, TrainOaRecord trainOaRecord)
    {
        List<TrainOaRecord> list = trainOaRecordService.selectTrainOaRecordList(trainOaRecord);
        ExcelUtil<TrainOaRecord> util = new ExcelUtil<TrainOaRecord>(TrainOaRecord.class);
        util.exportExcel(response, list, "考勤结算数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("train:OaRecord:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(trainOaRecordService.selectTrainOaRecordById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("train:OaRecord:add")
    @FopLog(title = "考勤结算", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody TrainOaRecord trainOaRecord)
    {
        return toAjax(trainOaRecordService.saveOrUpdate(trainOaRecord));
    }

    @ApiOperation("修改")
    @RequiresPermissions("train:OaRecord:edit")
    @FopLog(title = "考勤结算", businessType = BusinessType.UPDATE)
    @PutMapping
    @Transactional
    public AjaxResult edit(@RequestBody TrainOaRecord trainOaRecord)
    {
        try{
            String id = trainOaRecord.getId();
            TrainOaRecord record = trainOaRecordService.getById(id);
            Map<String, String[]> chages = getChages(record, trainOaRecord);
            chages.forEach((k,v)-> {
                TrainOaRecordTurnover trainOaRecordTurnover = new TrainOaRecordTurnover();
                trainOaRecordTurnover.setRecordId(record.getId());
                String data = getData(k);
                String colum = trainOaRecordService.getColum(data);
                trainOaRecordTurnover.setChangeType(k);
                trainOaRecordTurnover.setChangeName(colum);
                trainOaRecordTurnover.setNewValue(v[1]);
                trainOaRecordTurnover.setOldValue(v[0]);
                trainOaRecordTurnover.setCreateBy(SecurityUtils.getUsername());
                String username =FopSecurityUtils.getUsername();
                R<FopSysUser> wuxSysUser =remoteFopSystemService.getUserByUsername(username, SecurityConstants.INNER);
                String nickname =wuxSysUser.getData().getNickName();
                trainOaRecordTurnover.setCreateName(nickname);
                trainOaRecordTurnover.setCreateTime(new Date());
                trainOaRecordTurnoverService.save(trainOaRecordTurnover);
            });

            boolean b = trainOaRecordService.updateById(trainOaRecord);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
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


    public static Map<String,String[]> getChages(TrainOaRecord trainOaRecord1,TrainOaRecord trainOaRecord2) throws Exception {
        HashMap<String, String[]> map = new HashMap<>();
        Class<TrainOaRecord> trainOaRecordTurnoverClass = TrainOaRecord.class;
        Field[] declaredFields = trainOaRecordTurnoverClass.getDeclaredFields();
        for (Field declaredField : declaredFields) {
            declaredField.setAccessible(true);
            Object object1 = declaredField.get(trainOaRecord1);
            Object object2 = declaredField.get(trainOaRecord2);
            if (object1!=null && !object1.equals(object2)) {
                String name = declaredField.getName();
                String[] data = {object1.toString(),object2.toString()};
                map.put(name,data);
            }
        }
        return map;
    }

    @ApiOperation("删除")
    @RequiresPermissions("train:OaRecord:remove")
    @FopLog(title = "考勤结算", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(trainOaRecordService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<TrainOaRecord> util = new ExcelUtil<>(TrainOaRecord.class);
        util.importTemplateExcel(response, "考勤结算数据模板");
    }

    @ApiOperation("导入excel")
    @FopLog(title = "考勤结算", businessType = BusinessType.IMPORT)
    @RequiresPermissions("train:OaRecord:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<TrainOaRecord> util = new ExcelUtil<>(TrainOaRecord.class);
        List<TrainOaRecord> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = trainOaRecordService.importTrainOaRecord(dataList, updateSupport, operName);
        return success(message);
    }
}
