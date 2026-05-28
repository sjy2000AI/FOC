package cn.wilmar.work.util;

import cn.wilmar.work.service.IPendingWorklistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * author 竣翊
 */
@Component
public class WorkOrderGeneratorUtil {
    @Autowired
    @Lazy
    private IPendingWorklistService pendingWorklistService;
    private static int currentSerialNumber = 1;
    private static String lastDateFormatted = "";

    public String generateWorkOrderCode() {
        String currentDateFormatted = new SimpleDateFormat("yyyyMM").format(new Date());
        lastDateFormatted = currentDateFormatted;
        currentSerialNumber =pendingWorklistService.getIndex(currentDateFormatted.substring(0,4),currentDateFormatted.substring(4,6))+1;
        String serialNumberFormatted = String.format("%04d", currentSerialNumber);

        String workOrderCode = "P" + currentDateFormatted + serialNumberFormatted;

        return workOrderCode;
    }

    public static void main(String[] args) {
        String projectCode = "P";
    }
}
