package cn.wilmar.train.controller;

import cn.wilmar.train.service.MaycurFetchCarService;
import cn.wilmar.train.service.MaycurFetchService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.datasource.annotation.Maycur;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.concurrent.CompletableFuture;

@Api("每刻数据获取api")
@RestController
@RequestMapping("/maycur")
@Slf4j
public class MaycurFetchController {


    @Autowired
    private MaycurFetchService maycurFetchService;

    @Autowired
    private MaycurFetchCarService maycurFetchcarService;

    public R maycurOrderFlightTime() {
        return maycurOrderFlight(null,null,null);
    }

    public R maycurOrderCarTime() {
        return maycurOrderCar(null,null,null);
    }

    /**
     * 每刻机票接口
     */
    @GetMapping("maycurOrderFlight")
    public R maycurOrderFlight(String appCodes, String startTime, String endTime){
        String usedAppCodes;
        String usedstartTime;
        String usedendTime;
        if (appCodes == null && startTime == null && endTime == null) {
            usedAppCodes = "ctrip,didi,homsom,merchants";
            usedstartTime=getStartTimeForPreviousDay();
            usedendTime=getEndTimeForPreviousDay();
        } else {
            usedAppCodes = appCodes;
            usedstartTime=startTime;
            usedendTime=endTime;
        }
        CompletableFuture.runAsync(() -> {
            maycurFetchService.getDataNew(1,200, usedAppCodes,usedstartTime,usedendTime);
        });
        return R.ok("操作成功");
    }


    /**
     * 每刻用车接口
     */
    @GetMapping("maycurOrderCar")
    public R maycurOrderCar(String appCodes, String startTime, String endTime) {
        String usedAppCodes;
        String usedstartTime;
        String usedendTime;
        if (appCodes == null && startTime == null && endTime == null) {
            usedAppCodes = "ctrip,didi,homsom,caocao,gaode,agaode";
            usedstartTime=getStartTimeForPreviousDay();
            usedendTime=getEndTimeForPreviousDay();
        } else {
            usedAppCodes = appCodes;
            usedstartTime=startTime;
            usedendTime=endTime;
        }
        CompletableFuture.runAsync(() -> {
            maycurFetchcarService.getDataNew(1,200, usedAppCodes,usedstartTime,usedendTime);
        });
        return R.ok("操作成功");
    }



    /**
     * 开始时间
     * @return
     */
    private String getStartTimeForPreviousDay() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE, -1); // 设置为前一天
        calendar.set(Calendar.HOUR_OF_DAY, 0); // 设置为0点
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(calendar.getTime());
    }

    /**
     * 结束时间
     * @return
     */
    private String getEndTimeForPreviousDay() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE, -1); // 设置为前一天
        calendar.set(Calendar.HOUR_OF_DAY, 23); // 设置为23点
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(calendar.getTime());
    }
}
