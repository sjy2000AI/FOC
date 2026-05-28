package cn.wilmar.reimb.controller;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.reimb.domain.vo.*;
import cn.wilmar.reimb.service.IFssc2PaymentPoolService;
import cn.wilmar.reimb.util.CacheHelper;
import com.ruoyi.common.core.constant.Fssc2Constant;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.redis.service.RedisService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: EPM2.0的相关操作接口
 * @date 2024/9/10 9:07
 */
@Api(tags = "EPM2.0的支付任务池相关接口")
@RestController
@RequestMapping("/fssc2/payment-pool")
public class Fssc2PaymentPoolController {

    private final IFssc2PaymentPoolService fssc2PaymentPoolService;

    private final RedisService redisService;

    @Autowired
    public Fssc2PaymentPoolController(IFssc2PaymentPoolService fssc2PaymentPoolService, RedisService redisService) {
        this.fssc2PaymentPoolService = fssc2PaymentPoolService;
        this.redisService = redisService;
    }

    @ApiOperation(value = "查询财务经理待支付任务池")
    @PostMapping("/manager/{searchType}")
    public R<List<PaymentPoolVo>> searchManagerPool(@PathVariable("searchType") Integer searchType
            , @RequestBody PaymentPoolFilterVo filterVo) {
        return R.ok(fssc2PaymentPoolService.getManagerPool(filterVo, searchType));
    }

    @ApiOperation(value = "财务经理修改付款日期")
    @PostMapping("/manager/modify/paymentDate")
    public R<Boolean> managerModifyPaymentDate(@RequestBody PaymentPoolModifyVo modifyPoolVo) {
        return R.ok(fssc2PaymentPoolService.managerModifyPaymentDate(modifyPoolVo));
    }

    @ApiOperation(value = "财务经理修改付款方式")
    @PostMapping("/manager/modify/paymentType")
    public R<Boolean> managerModifyPaymentType(@RequestBody PaymentPoolModifyVo modifyPoolVo) {
        return R.ok(fssc2PaymentPoolService.managerModifyPaymentType(modifyPoolVo));
    }

    @ApiOperation(value = "查询待支付任务池支付方式")
    @GetMapping("/paymentMethod/list")
    public R<List<MasterData>> getPaymentMethod() {
        return R.ok(fssc2PaymentPoolService.getPaymentMethod());
    }

    @ApiOperation(value = "查询待支付任务池公司列表")
    @GetMapping("/bukrs/list")
    public R<List<CompanyInfoVo>> getBukrs() {
        return R.ok(fssc2PaymentPoolService.getBukrs());
    }

    @ApiOperation(value = "查询待支付任务池期望付款日来源")
    @GetMapping("/modifySource/list")
    public R<List<MasterData>> listModifySource() {
        return R.ok(CacheHelper.getMasterDataByDic(redisService, Fssc2Constant.PAY_MODIFY_SOURCE));
    }

    @ApiOperation(value = "查询待支付任务池关联方")
    @GetMapping("/glfFlg/list")
    public R<List<MasterData>> listGlfFlg() {
        return R.ok(CacheHelper.getMasterDataByDic(redisService, Fssc2Constant.SYS_YES_NO));
    }

    @ApiOperation(value = "财务经理审核通过")
    @PostMapping("/manager/approve")
    public R<List<String>> managerApprove(@RequestBody PaymentPoolModifyVo modifyPoolVo) {
        return fssc2PaymentPoolService.managerApprove(modifyPoolVo);
    }

    @ApiOperation(value = "财务经理取消审核")
    @PostMapping("/manager/approve/cancel")
    public R<List<String>> managerCancelApprove(@RequestBody PaymentPoolModifyVo modifyPoolVo) {
        return fssc2PaymentPoolService.managerCancelApprove(modifyPoolVo);
    }

    @ApiOperation(value = "财务经理冻结")
    @PostMapping("/manager/freeze")
    public R<List<String>> managerFreeze(@RequestBody PaymentPoolModifyVo modifyPoolVo) {
        return fssc2PaymentPoolService.managerFreeze(modifyPoolVo);
    }

    @ApiOperation(value = "财务经理查询余额")
    @PostMapping("/manager/approved/balance")
    public R<MultiBalanceResultVo> managerBalance(@RequestBody List<PaymentPoolVo> optPoolList) {
        MultiBalanceResultVo balanceResultVo = fssc2PaymentPoolService.managerBalance(optPoolList);
        if(CollUtil.isNotEmpty(balanceResultVo.getErrorMsgs())){
            return R.fail(balanceResultVo);
        }

        return R.ok(balanceResultVo);
    }

    @ApiOperation(value = "财务经理提交出纳")
    @PostMapping("/manager/submit/cashier")
    public R<List<String>> managerSubmitToCashier(@RequestBody PaymentPoolModifyVo modifyPoolVo) {
        return fssc2PaymentPoolService.managerSubmitToCashier(modifyPoolVo);
    }

}
