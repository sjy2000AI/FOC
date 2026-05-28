package cn.wilmar.acrc.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.MessageConstant;
import cn.wilmar.acrc.domain.CfgConfirmationContact;
import cn.wilmar.acrc.domain.dto.ConfirmationContactTemplate;
import cn.wilmar.acrc.service.ICfgConfirmationContactService;
import cn.wilmar.acrc.util.ConfirmationUtils;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.controller
 * @ClassName: ConfirmationConfigController
 * @Description: 询证函配置服务Controller
 * @Author: yangmingrui
 * @CreateAt: 2025-04-21 14:15
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-21 14:15
 * @Comments: 询证函配置服务Controller
 * @version: V1.0
 */
@Api(tags = "询证函配置接口服务")
@Slf4j
@RestController
@RequestMapping("/confirmation/cfg")
public class ConfirmationConfigController extends BaseController {

    private final ICfgConfirmationContactService cfgConfirmationContactService;

    @Autowired
    public ConfirmationConfigController(
            ICfgConfirmationContactService cfgConfirmationContactService) {
        this.cfgConfirmationContactService = cfgConfirmationContactService;
    }

    /**
     * @MethodName: getConfigData
     * @Description: 获取询证对接人配置信息
     * @Author: yangmingrui
     * @Date: 2025/4/21 15:03
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.acrc.domain.CfgConfirmationContact>>
     */
    @ApiOperation(value = "获取询证对接人配置信息", notes = "获取询证对接人配置信息（全部）", httpMethod = "GET")
    @GetMapping("/list")
    public R<List<CfgConfirmationContact>> getConfigData() {
        return R.ok(cfgConfirmationContactService.queryAllCfg());
    }

    /**
     * @MethodName: saveOrUpdateConfig
     * @Description: 保存询证对接人配置信息
     * @Author: yangmingrui
     * @Date: 2025/4/21 15:05
     * @param: input
     * @return: com.ruoyi.common.core.domain.R<java.lang.Boolean>
     */
    @ApiOperation(value = "保存询证对接人配置信息", notes = "保存询证对接人配置信息(自动判断更新和保存)", httpMethod = "POST")
    @PostMapping("/list")
    public R<Boolean> saveOrUpdateConfig(@ApiParam(name = "input", value = "配置信息", required = true)
                                         @RequestBody List<CfgConfirmationContact> input) {
        // 先对数据进行校验
        String checkStr = cfgConfirmationContactService.checkData(input, false);
        if (StringUtils.isNotEmpty(checkStr)) {
            return R.fail(checkStr);
        }
        //保存数据
        if(cfgConfirmationContactService.saveOrUpdateBatch(input)){
            return R.ok(null, MessageUtil.getMessage(MessageConstant.SAVE_SUCCESS));
        }
        return R.fail(MessageUtil.getMessage(MessageConstant.SAVE_FAILED));
    }

    /**
     * @MethodName: deleteConfig
     * @Description: 删除询证对接人配置信息
     * @Author: yangmingrui
     * @Date: 2025/4/21 15:10
     * @param: idList
     * @return: com.ruoyi.common.core.domain.R<java.lang.Boolean>
     */
    @ApiOperation(value = "删除询证对接人配置信息", notes = "删除询证对接人配置信息", httpMethod = "POST")
    @DeleteMapping("/list")
    public R<Boolean> deleteConfig(@ApiParam(name = "idList", value = "配置id清单", required = true)
                                   @RequestBody List<Long> idList) {
        if(cfgConfirmationContactService.removeBatchByIds(idList)){
            return R.ok(null, MessageUtil.getMessage(MessageConstant.DELETE_SUCCESS));
        }
        return R.fail(MessageUtil.getMessage(MessageConstant.DELETE_FAILED));
    }

    /**
     * @MethodName: exportConfig
     * @Description: 导出询证对接人配置信息
     * @Author: yangmingrui
     * @Date: 2025/4/21 15:31
     * @param: response
     */
    @ApiOperation(value = "导出询证对接人配置信息", notes = "导出询证对接人配置信息（全部）", httpMethod = "POST")
    @PostMapping("/list/excel")
    public void exportConfig(HttpServletResponse response) {
        ExcelUtil<CfgConfirmationContact> util = new ExcelUtil<>(CfgConfirmationContact.class);
        List<CfgConfirmationContact> data = cfgConfirmationContactService.queryAllCfg();
        //处理描述字段
        ConfirmationUtils.convertDescField(data);
        util.exportExcel(response, getDataTable(data).getRows(), "sheet1");
    }

    /**
     * @MethodName: downloadTemplate
     * @Description: 下载上传模板
     * @Author: yangmingrui
     * @Date: 2025/4/21 15:31
     * @param: response
     */
    @ApiOperation(value = "下载上传模板", notes = "下载上传模板", httpMethod = "POST")
    @PostMapping("/template")
    public void custDataTemplate(HttpServletResponse response) {
        ExcelUtil<ConfirmationContactTemplate> util = new ExcelUtil<>(ConfirmationContactTemplate.class);
        //获取示例数据
        List<ConfirmationContactTemplate> data = cfgConfirmationContactService.getTemplateDemoData();
        util.exportExcel(response, getDataTable(data).getRows(), "sheet1");
    }

    @ApiOperation(value = "上传询证对接人配置信息", httpMethod = "POST")
    @PostMapping("/upload")
    public R<String> uploadCfg(@ApiParam(name = "file", value = "询证对接人配置模板", required = true)
                                   @RequestParam("file") MultipartFile file) {
        try {
            ExcelUtil<ConfirmationContactTemplate> util = new ExcelUtil<>(ConfirmationContactTemplate.class);
            //从第二行开始读取数据
            List<ConfirmationContactTemplate> excelList = util.importExcel(file.getInputStream(), 0);
            if (CollUtil.isNotEmpty(excelList)) {
                List<CfgConfirmationContact> list = excelList.stream()
                        .map(excelItem -> {
                            CfgConfirmationContact bean = new CfgConfirmationContact();
                            BeanUtil.copyProperties(excelItem, bean, true);
                            return bean;
                        }).toList();

                String checkStr = cfgConfirmationContactService.checkData(list, true);
                if (StringUtils.isNotEmpty(checkStr)) {
                    return R.fail(checkStr);
                } else {
                    if (cfgConfirmationContactService.saveOrUpdateBatch(list)) {
                        return R.ok(null, MessageUtil.getMessage(MessageConstant.SAVE_SUCCESS));
                    }
                    return R.fail(MessageUtil.getMessage(MessageConstant.SAVE_FAILED));
                }
            } else {
                return R.fail(MessageUtil.getMessage(MessageConstant.EXCEL_EMPTY));
            }

        } catch (Exception e) {
            log.error("导入询证对接人配置数据异常：" + e.getMessage());
            return R.fail(MessageUtil.getMessageParam(AcrcRuleConstant.IMPORT_EXCEL_EXCETIPON, e.getMessage()));
        }
    }

}
