package cn.wilmar.flowable.controller;

import cn.wilmar.flowable.common.constant.FlowConstant;
import cn.wilmar.flowable.domain.FlowNotice;
import cn.wilmar.flowable.domain.dto.FlowNoticeDto;
import cn.wilmar.flowable.domain.dto.MasterData;
import cn.wilmar.flowable.domain.vo.FlowFormDefVo;
import cn.wilmar.flowable.domain.vo.FlowQueryVo;
import cn.wilmar.flowable.service.IFlowNotificationService;
import cn.wilmar.flowable.util.CacheHelper;
import cn.wilmar.flowable.validate.ValidGroup;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.flowable.controller
 * @ClassName: FlowNotificationController
 * @Description: 我的通知接口
 * @Author: zhouming
 * @date: 2024年10月31日 17:49
 * @Comments: 我的通知controller
 * @version: V1.0
 */
@Api(tags = "我的通知接口类")
@RestController
@RequestMapping("/notice")
public class FlowNotificationController extends BaseController {

    private final IFlowNotificationService flowNotificationService;

    private final RedisService redisService;

    @Autowired
    public FlowNotificationController(IFlowNotificationService flowNotificationService, RedisService redisService){
        this.flowNotificationService = flowNotificationService;
        this.redisService = redisService;
    }

    @ApiOperation(value = "获取我的通知列表", httpMethod = "POST")
    @PostMapping(value = "/list")
    public TableDataInfo<FlowNoticeDto> notificationList(@RequestParam(value = "pageNum") @NotNull String pageNum,
                                                         @RequestParam(value = "pageSize") @NotNull String pageSize,
                                                         @RequestBody @Validated FlowQueryVo queryVo) {
        startPage();
        return getDataTable(flowNotificationService.queryNotification(queryVo));
    }


    @ApiOperation(value = "编辑我的通知(已读 未读)", httpMethod = "PUT")
    @PutMapping
    public R<Boolean> update(@Validated(value = ValidGroup.Update.class) @RequestBody FlowNotice flowNotice) {
        return R.ok(flowNotificationService.updateById(flowNotice));
    }

    /**
     * 导出我的通知列表
     *
     * @param response 响应
     * @param queryVo 查询条件
     * @return: void
     * @author: zhouming
     * @time: 2024年11月1日 13:56
     */
    @ApiOperation(value = "导出我的通知列表")
    @PostMapping("/export")
    public void export(HttpServletResponse response, @RequestBody FlowQueryVo queryVo) {
        int count = flowNotificationService.countFlowFormReportInfo(queryVo);
        if (count > CommonConstants.MAX_REPORT_ROW_COUNT) {
            throw new ServiceException(StringUtils.format("导出数据不能超过{}条，请缩小查询范围！", CommonConstants.MAX_REPORT_ROW_COUNT));
        }

        List<FlowNoticeDto> list = flowNotificationService.queryNotification(queryVo);
        ExcelUtil<FlowNoticeDto> util = new ExcelUtil<>(FlowNoticeDto.class);
        util.exportExcel(response, list, "我的通知列表");
    }

    /**
     * 查询通知状态
     * @return com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.flowable.domain.dto.MasterData>>
     * @author zhoum
     * @time: 2024年8月20日 10:20
     */
    @ApiOperation(value = "查询通知状态")
    @GetMapping("/status/list")
    public R<List<MasterData>> listNoticeStatus() {
        return R.ok(CacheHelper.getMasterDataByDic(redisService, FlowConstant.SYS_YES_NO));
    }

}
