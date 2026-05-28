package cn.wilmar.acrc.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.DiffCfgMrtlMap;
import cn.wilmar.acrc.domain.dto.CfgMrtlMapExcelDTO;
import cn.wilmar.acrc.domain.dto.CfgMrtlMapTemplateDTO;
import cn.wilmar.acrc.domain.rfc.ReturnMsg;
import cn.wilmar.acrc.domain.vo.MrtlMapFilterVo;
import cn.wilmar.acrc.service.IDiffCfgMrtlMapService;
import cn.wilmar.acrc.util.BatchFormUtils;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.controller
 * @ClassName: CfgMrtlMappingController
 * @Description: 物料映射表Controller
 * @Author: yangmingrui
 * @CreateAt: 2025-06-25 13:02
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-06-25 13:02
 * @Comments: 物料映射表Controller
 * @version: V1.0
 */
@RestController
@RequestMapping("/cfgMrtlMapping")
@Api(tags = "物料映射关系")
@Slf4j
public class CfgMrtlMappingController {

    private final IDiffCfgMrtlMapService diffCfgMrtlMapService;

    @Autowired
    public CfgMrtlMappingController(IDiffCfgMrtlMapService diffCfgMrtlMapService) {
        this.diffCfgMrtlMapService = diffCfgMrtlMapService;
    }

    /**
     * @MethodName: getMrtlMapping
     * @Description: 查询物料映射关系
     * @Author: yangmingrui
     * @Date: 2025/6/25 16:10
     * @param: filter
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.acrc.domain.DiffCfgMrtlMap>>
     */
    @ApiOperation(value = "查询物料映射关系", httpMethod = "POST")
    @PostMapping("/list")
    public R<List<DiffCfgMrtlMap>> getMrtlMapping(
            @ApiParam(name = "filter", value = "查询条件", required = true)
            @RequestBody MrtlMapFilterVo filter) {
        return R.ok(diffCfgMrtlMapService.getMrtlMapList(filter));
    }

    /**
     * @MethodName: exportData
     * @Description: 导出物料映射关系Excel
     * @Author: yangmingrui
     * @Date: 2025/6/25 16:11
     * @param: response
     * @param: body
     */
    @ApiOperation(value = "导出物料映射关系Excel", httpMethod = "POST", notes = "导出物料映射关系Excel,勾选数据时，仅导出勾选数据，否则导出所有")
    @PostMapping("/excel")
    public void exportData(HttpServletResponse response) {
        ExcelUtil<CfgMrtlMapExcelDTO> util = new ExcelUtil<>(CfgMrtlMapExcelDTO.class);
        List<CfgMrtlMapExcelDTO> data = new ArrayList<>();
        String sheetName = "物料映射关系";
        MrtlMapFilterVo filter = new MrtlMapFilterVo();
        List<DiffCfgMrtlMap> list = diffCfgMrtlMapService.getMrtlMapList(filter);
        if (CollUtil.isNotEmpty(list)) {
            list.forEach(item -> {
                CfgMrtlMapExcelDTO dto = new CfgMrtlMapExcelDTO();
                BeanUtil.copyProperties(item, dto);
                dto.setVtext(BatchFormUtils.linkCodeDesc("-", item.getVkorg(), item.getVtext()));
                dto.setBuTxt(BatchFormUtils.linkCodeDesc("-", item.getBu(), item.getBuTxt()));
                dto.setKtext(BatchFormUtils.linkCodeDesc("-", item.getKunnr(), item.getKtext()));
                dto.setMidClssTxt(BatchFormUtils.linkCodeDesc("-", item.getMidClss(), item.getMidClssTxt()));
                dto.setXxtxt2(BatchFormUtils.linkCodeDesc("-", item.getXxlei2(), item.getXxtxt2()));
                data.add(dto);
            });
        }
        util.exportEasyExcel(response, data, sheetName);
    }


    /**
     * @MethodName: deleteMrtlMapping
     * @Description: 标记删除物料映射关系
     * @Author: yangmingrui
     * @Date: 2025/6/25 16:11
     * @param: data
     * @return: com.ruoyi.common.core.domain.R
     */
    @Log(title = "标记删除物料映射关系", businessType = BusinessType.DELETE)
    @ApiOperation(value = "标记删除物料映射关系", httpMethod = "DELETE")
    @DeleteMapping("/list")
    public R deleteMrtlMapping(@ApiParam(name = "data", value = "标记删除数据", required = true)
                               @RequestBody List<Integer> data) {
        diffCfgMrtlMapService.batchUpdateStatus(data, 1);
        return R.ok("标记删除物料映射关系成功！");
    }

    /**
     * @MethodName: updateMrtlMapping
     * @Description: 更新物料映射关系
     * @Author: yangmingrui
     * @Date: 2025/6/25 16:11
     * @param: data
     * @return: com.ruoyi.common.core.domain.R
     */
    @Log(title = "更新物料映射关系", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "更新物料映射关系", httpMethod = "PUT")
    @PutMapping("/list")
    public R updateMrtlMapping(@ApiParam(name = "data", value = "更新数据", required = true)
                               @RequestBody List<Integer> data) {
        diffCfgMrtlMapService.batchUpdateStatus(data, 0);
        return R.ok("恢复物料映射关系成功!");
    }

    /**
     * @MethodName: importData
     * @Description: 导入物料映射关系数据
     * @Author: yangmingrui
     * @Date: 2025/6/25 19:51
     * @param: file
     * @return: com.ruoyi.common.core.domain.R
     */
    @ApiOperation(value = "导入物料映射关系数据", httpMethod = "POST")
    @PostMapping("/import")
    public R importData(@ApiParam(name = "file", value = "上传的excel文件", required = true)
                        @RequestParam("file") MultipartFile file) {
        try {
            ExcelUtil<CfgMrtlMapTemplateDTO> util = new ExcelUtil<>(CfgMrtlMapTemplateDTO.class);
            //从第二行开始读取数据
            List<CfgMrtlMapTemplateDTO> dataList = util.importEasyExcel(file.getInputStream(), 0, 0);
            ReturnMsg returnMsg = diffCfgMrtlMapService.checkAndUpload(dataList);
            if (StacConstant.COMM_RESULT_S.equals(returnMsg.getEmType())) {
                return R.ok(null,"上传数据成功！");
            } else {
                return R.fail(MessageUtil.getMessageParam(AcrcRuleConstant.IMPORT_EXCEL_EXCETIPON, returnMsg.getEmMessage()));
            }
        }catch (Exception e) {
            log.error("导入数据异常：", e);
            return R.fail(MessageUtil.getMessageParam(AcrcRuleConstant.IMPORT_EXCEL_EXCETIPON, e.getMessage()));
        }
    }
}
