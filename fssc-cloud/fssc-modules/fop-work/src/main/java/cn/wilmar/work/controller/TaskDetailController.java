package cn.wilmar.work.controller;

import cn.wilmar.work.domain.PositionPermit;
import cn.wilmar.work.service.TaskDetailService;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import cn.wilmar.work.service.user.FocUserService;

import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import static org.apache.commons.collections4.MapUtils.getDoubleValue;

@RestController
@RequestMapping("/task")
public class TaskDetailController  extends BaseController {

    @Autowired
    private TaskDetailService taskDetailService;

    @Autowired
    private FocUserService focUserService;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    @GetMapping("getTask")
    public AjaxResult getTask() {
        //获取当前用户的一级部门
        String userCode = focUserService.getCurrentUsrCode();
        FopSysUser user = remoteFopSystemService.getUserByUserCode(userCode, SecurityConstants.INNER).getData();
        String dept = user.getMyDept();
        List<LinkedHashMap<String,Object>> datas = taskDetailService.getTask(dept);
        return success(datas);
    }

    @FopLog(title = "任务池明细报表-明细", businessType = BusinessType.DELETE)
    @PostMapping("/down")
    @RequiresPermissions("work:task:down")
    public ResponseEntity<byte[]> down(HttpServletResponse response, PositionPermit positionPermit) {
        //获取当前用户的一级部门
        String userCode = focUserService.getCurrentUsrCode();
        FopSysUser user = remoteFopSystemService.getUserByUserCode(userCode, SecurityConstants.INNER).getData();
        String dept = user.getMyDept();
        List<LinkedHashMap<String, Object>> data = taskDetailService.getTask(dept);
        byte[] excelBytes;
        try {
            excelBytes = exportToExcel(data);
        } catch (IOException e) {
            logger.error("错误：",e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", "data.xlsx");

        return new ResponseEntity<>(excelBytes, headers, HttpStatus.OK);
    }
    private byte[] exportToExcel(List<LinkedHashMap<String, Object>> data) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sheet1");

        Row headerRow = sheet.createRow(0);
        String[] headers = {"部门名称", "组别名称", "单据类型", "单据节点", "一天", "二天", "三天(含以上)","合计", "一天", "二天", "两天以上", "合计"};
        int colNum = 0;
        for (String header : headers) {
            Cell cell = headerRow.createCell(colNum++);
            cell.setCellValue(header);
        }
        int rowNum = 1;
        for (LinkedHashMap<String, Object> map : data) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(getStringValue(map, "document_dept"));
            row.createCell(1).setCellValue(getStringValue(map, "document_team"));
            row.createCell(2).setCellValue(getStringValue(map, "document_type_desc"));
            row.createCell(3).setCellValue(getStringValue(map, "current_node"));

            double tone = getDoubleValue(map, "tone");
            double ttwo = getDoubleValue(map, "ttwo");
            double tthress = getDoubleValue(map, "tthress");

            row.createCell(4).setCellValue(tone);
            row.createCell(5).setCellValue(ttwo);
            row.createCell(6).setCellValue(tthress);
            row.createCell(7).setCellValue(tone + ttwo + tthress);

            double pone = getDoubleValue(map, "pone");
            double ptwo = getDoubleValue(map, "ptwo");
            double pthree = getDoubleValue(map, "pthree");

            row.createCell(8).setCellValue(pone);
            row.createCell(9).setCellValue(ptwo);
            row.createCell(10).setCellValue(pthree);
            row.createCell(11).setCellValue(pone + ptwo + pthree);
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        return outputStream.toByteArray();
    }

    private String getStringValue(LinkedHashMap<String, Object> map, String key) {
        Object value = map.get(key);
        return value != null ? value.toString() : "";
    }

}
