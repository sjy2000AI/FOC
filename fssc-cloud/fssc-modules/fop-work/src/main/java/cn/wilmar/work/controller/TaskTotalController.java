package cn.wilmar.work.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.work.domain.PositionPermit;
import cn.wilmar.work.domain.vo.TaskTotalVo;
import cn.wilmar.work.service.TaskTotalService;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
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
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

@RestController
@RequestMapping("/taskTotal")
public class TaskTotalController extends BaseController {

    @Autowired
    private TaskTotalService taskTotalService;

    @GetMapping("getTotal")
    public AjaxResult getTotal(TaskTotalVo taskTotalVo) {
        List<LinkedHashMap<String,Object>> datas = taskTotalService.getTotal(taskTotalVo);
        return success(datas);
    }

    @FopLog(title = "任务池明细报表-总量", businessType = BusinessType.DELETE)
    @PostMapping("/downTotal")
    @RequiresPermissions("work:taskTotal:downTotal")
    public ResponseEntity<byte[]> down(HttpServletResponse response, PositionPermit positionPermit,TaskTotalVo taskTotalVo) {
        List<LinkedHashMap<String, Object>> data = taskTotalService.getTotal(taskTotalVo);
        if (data.size()==1) {
            LinkedHashMap<String, Object> map = data.get(0);
            if (map==null) {
                throw new CustomException("无数据导出");
            }
            Object nickName = map.get("nick_name");
            Object userCode = map.get("user_code");
            Object myTeam = map.get("my_team");
            Object documentTypeDesc = map.get("document_type_desc");
            Object tui = map.get("tui");
            Object toal = map.get("toal");
            if (
                    ObjectUtil.isEmpty(nickName) &&
                    ObjectUtil.isEmpty(userCode) &&
                    ObjectUtil.isEmpty(myTeam) &&
                    ObjectUtil.isEmpty(documentTypeDesc) &&
                    ObjectUtil.isEmpty(tui) &&
                    ObjectUtil.isEmpty(toal)

            ) {
                throw new CustomException("无数据导出");
            }
        }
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
        String[] headers = {"姓名", "员工号", "HR组别", "单据类型", "审单数量", "退单数量","标准单处理量"};
        int colNum = 0;
        for (String header : headers) {
            Cell cell = headerRow.createCell(colNum++);
            cell.setCellValue(header);
        }
        int rowNum = 1;
        for (HashMap<String, Object> map : data) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue((String) map.get("nick_name"));
            row.createCell(1).setCellValue((String) map.get("user_code"));
            row.createCell(2).setCellValue((String) map.get("my_team"));
            row.createCell(3).setCellValue((String) map.get("document_type_desc"));
            String b = map.get("tui").toString();
            String a = map.get("toal").toString();
            String c = map.get("suan").toString();
            row.createCell(4).setCellValue(a);
            row.createCell(5).setCellValue(b);
            row.createCell(6).setCellValue(c);
        }
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        return outputStream.toByteArray();
    }

}
