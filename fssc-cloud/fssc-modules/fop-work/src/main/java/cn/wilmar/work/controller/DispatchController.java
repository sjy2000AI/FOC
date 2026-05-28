package cn.wilmar.work.controller;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.work.constant.WorkCommonConstants;
import cn.wilmar.work.domain.PositionPermit;
import cn.wilmar.work.domain.vo.DispatchVo;
import cn.wilmar.work.service.DispatchService;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

@RestController
@RequestMapping("/dispatch")
public class DispatchController extends BaseController {

    @Autowired
    private DispatchService dispatchService;

    @GetMapping("getDispatch")
    public AjaxResult getDispatch(DispatchVo dispatchVo) {
        List<LinkedHashMap<String,Object>> datas = dispatchService.getDispatch(dispatchVo);
        return success(datas);
    }

    @PostMapping("/downDispatch")
    @RequiresPermissions("work:dispatch:downDispatch")
    public ResponseEntity<byte[]> down(HttpServletResponse response, PositionPermit positionPermit,DispatchVo dispatchVo) {
        List<LinkedHashMap<String, Object>> data = dispatchService.getDispatch(dispatchVo);
        if (data.size()==0){
            throw new CustomException("无数据导出");
        }
        if (data.size()==1) {
            HashMap<String, Object> map = data.get(0);
            if (map==null) {
                throw new CustomException("无数据导出");
            }
           Object documentTypeDesc=map.get("document_type_desc");
            Object applicant=map.get("applicant");
            Object reason=map.get("reason");
            Object documentLevel=map.get("document_level");
            Object urgentReason=map.get("urgent_reason");
            Object createTime=map.get("create_time");
            Object userNameDispatch=map.get("user_name_dispatch");
            Object companyCode=map.get("company_code");
            Object companyDesc=map.get("company_desc");
            Object documentNumber=map.get("document_number");
            Object pushTimes=map.get("push_times");
            Object businessTypeDesc=map.get("business_type_desc");
            Object peocessTypeDesc=map.get("peocess_type_desc");
            Object costTypeDesc=map.get("cost_type_desc");
            if (
                    ObjectUtil.isEmpty(documentTypeDesc) &&
                            ObjectUtil.isEmpty(applicant) &&
                            ObjectUtil.isEmpty(reason) &&
                            ObjectUtil.isEmpty(documentLevel) &&
                            ObjectUtil.isEmpty(urgentReason) &&
                            ObjectUtil.isEmpty(createTime) &&
                    ObjectUtil.isEmpty(userNameDispatch) &&
                    ObjectUtil.isEmpty(companyCode) &&
                    ObjectUtil.isEmpty(companyDesc) &&
                    ObjectUtil.isEmpty(documentNumber) &&
                    ObjectUtil.isEmpty(pushTimes) &&
            ObjectUtil.isEmpty(businessTypeDesc) &&
                    ObjectUtil.isEmpty(peocessTypeDesc) &&
                    ObjectUtil.isEmpty(costTypeDesc)

            ) {
                throw new CustomException("无数据导出");
            }
        }
        byte[] excelBytes;
        try {
            excelBytes = exportToExcel(data);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", "data.xlsx");

        return new ResponseEntity<>(excelBytes, headers, HttpStatus.OK);
    }

    @FopLog(title = "急单报表", businessType = BusinessType.EXPORT)
    private byte[] exportToExcel(List<LinkedHashMap<String, Object>> data) throws IOException {
        long count = data.size();
        if (count > WorkCommonConstants.MAX_EXPORT_ROW_COUNT) {
            throw new ServiceException(StringUtils.format("导出数据不能超过{}条，请缩小查询范围！", WorkCommonConstants.MAX_EXPORT_ROW_COUNT));
        }
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sheet1");

        Row headerRow = sheet.createRow(0);
        String[] headers = {"单据类型", "派单/加急时间", "派单人","事由", "公司代码", "公司名称", "业务单号","流程类型", "业务类型", "费用投入小类", "申请人（工号）", "优先级","急单原因", "轮次"};
        int colNum = 0;
        for (String header : headers) {
            Cell cell = headerRow.createCell(colNum++);
            cell.setCellValue(header);
        }
        int rowNum = 1;
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (HashMap<String, Object> map : data) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue((String) map.get("document_type_desc"));
            LocalDateTime localDateTime = (LocalDateTime) map.get("create_time");
            if (localDateTime==null) {
                row.createCell(1).setCellValue("");
            }else {
                String format = localDateTime.format(dateTimeFormatter);
                row.createCell(1).setCellValue(format);
            }
            row.createCell(2).setCellValue((String) map.get("user_name_dispatch"));
            row.createCell(3).setCellValue((String) map.get("reason"));
            row.createCell(4).setCellValue((String) map.get("company_code"));
            row.createCell(5).setCellValue((String) map.get("company_desc"));
            row.createCell(6).setCellValue((String) map.get("document_number"));
            row.createCell(7).setCellValue((String) map.get("peocess_type_desc"));
            row.createCell(8).setCellValue((String) map.get("business_type_desc"));
            row.createCell(9).setCellValue((String) map.get("cost_type_desc"));
            String b = map.get("applicant").toString();
            row.createCell(10).setCellValue(b);
            row.createCell(11).setCellValue((String) map.get("document_level"));
            row.createCell(12).setCellValue((String) map.get("urgent_reason"));
            String a = map.get("push_times").toString();
            row.createCell(13).setCellValue(a);
        }
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        return outputStream.toByteArray();
    }

}
