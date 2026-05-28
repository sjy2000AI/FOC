package cn.wilmar.acrc.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.StacEmailPayDetail;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.service.IStacEmailPayDetailService;
import cn.wilmar.acrc.service.IXiaoYuAiService;
import cn.wilmar.acrc.util.DictUtil;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.SecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 清账抽取邮件内容信息
 * @author zhouming
 * @date 2024年11月6日 17:49
 */
@Api(tags = "自动清账明细接口类")
@RestController
@RequestMapping("/stac-email-payment")
public class StacEmailPayDetailController extends BaseController {

    private final IStacEmailPayDetailService stacEmailPayDetailService;

    private final RedisService redisService;
    private final IXiaoYuAiService xiaoYuAiService;



    @Autowired
    public StacEmailPayDetailController(IStacEmailPayDetailService stacEmailPayDetailService, RedisService redisService, IXiaoYuAiService xiaoYuAiService) {
        this.stacEmailPayDetailService = stacEmailPayDetailService;
        this.redisService = redisService;
        this.xiaoYuAiService = xiaoYuAiService;

    }

    /**
     * 获取自动清账明细列表
     */
    @ApiOperation(value = "获取自动清账明细列表", httpMethod = "GET")
    @PostMapping("/list")
    public TableDataInfo list(@RequestParam(value = "pageNum") @NotNull String pageNum,
                              @RequestParam(value = "pageSize") @NotNull String pageSize,
                              @RequestBody StacEmailPayDetail stacEmailPay)
    {
        startPage();
        return getDataTable(stacEmailPayDetailService.selectStacEmailPayList(stacEmailPay));
    }

    /**
     * 删除自动清账明细
     */
    @Log(title = "删除自动清账明细", businessType = BusinessType.DELETE)
    @PostMapping("/remove")
    public R<Boolean> removeStacEmailPay(@RequestBody @Validated ValidateList<StacEmailPayDetail> stacEmailPayList)
    {
        if(CollUtil.isEmpty(stacEmailPayList)){
            return R.ok();
        }

        for (StacEmailPayDetail stacEmailPay : stacEmailPayList){
            stacEmailPay.setStatus(StacConstant.AutoStacStatus.DELETED.getState());
            stacEmailPay.setDeleteBy(SecurityUtils.getUsername());
            stacEmailPay.setDeleteTime(DateUtil.date());
        }

        return R.ok(stacEmailPayDetailService.updateBatchById(stacEmailPayList));
    }

    /**
     * 导出自动清账明细列表
     *
     * @param response 响应
     * @param stacEmailPay 查询条件
     * @return: void
     * @author: zhouming
     * @time: 2024年11月1日 13:56
     */
    @ApiOperation(value = "导出自动清账明细列表")
    @PostMapping("/export")
    public void export(HttpServletResponse response, @RequestBody StacEmailPayDetail stacEmailPay) {
        long count = stacEmailPayDetailService.countStacEmailPayList(stacEmailPay);
        if (count > CommonConstants.MAX_REPORT_ROW_COUNT) {
            throw new ServiceException(StringUtils.format("导出数据不能超过{}条，请缩小查询范围！", CommonConstants.MAX_REPORT_ROW_COUNT));
        }

        List<StacEmailPayDetail> stacEmailPayList = stacEmailPayDetailService.selectStacEmailPayList(stacEmailPay);
        ExcelUtil<StacEmailPayDetail> util = new ExcelUtil<>(StacEmailPayDetail.class);
        util.exportExcel(response, stacEmailPayList, "自动清账明细列表");
    }

    /**
     * 查询自动清账数据状态
     * @return com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.flowable.domain.dto.MasterData>>
     * @author zhoum
     * @time: 2024年8月20日 10:20
     */
    @ApiOperation(value = "查询自动清账数据状态")
    @GetMapping("/status/list")
    public R<List<MasterData>> listStacStatus() {
        return R.ok(DictUtil.getMasterDataByDic(redisService, StacConstant.AUTO_STAC_DATA_STATUS));
    }

    @GetMapping("/me")
    public R<Boolean> me() {
        return R.ok(stacEmailPayDetailService.extractStacMail());
    }
}
