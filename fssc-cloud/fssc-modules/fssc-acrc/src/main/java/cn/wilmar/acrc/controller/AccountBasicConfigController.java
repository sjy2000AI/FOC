package cn.wilmar.acrc.controller;

import cn.wilmar.acrc.service.ICfgAccountBasicService;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.redis.service.RedisService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Description: 对账基础配置接口
 * @Author: xinpu
 * @Date: 2024-09-09 16:52
 * @Version: v1.0
 **/
@Api(tags = "对账基础配置接口")
@RestController
@RequestMapping("accountBasicConfig")
public class AccountBasicConfigController {
    private final ICfgAccountBasicService accountBasicService;
    private final RedisService redisService;

    @Autowired
    public AccountBasicConfigController(ICfgAccountBasicService accountBasicService,
                                        RedisService redisService) {
        this.accountBasicService = accountBasicService;
        this.redisService = redisService;
    }

    @ApiOperation(value = "获取对账提单类型", httpMethod = "GET")
    @RequestMapping("/accountBillType")
    public R<List<String>> getAccountBillType() {
        return R.ok(accountBasicService.getAccountBillType());
    }

    @ApiOperation(value = "测试直接从redis中查询缓存数据", httpMethod = "GET")
    @RequestMapping("/testRedis")
    public R<List<String>> getAccountBillTypeFromRedis() {
        String redisKey = String.join("::", CacheConstants.ACCOUNT_BASIC_CFG_ACCOUNT_BILL_TYPE, "list");
        List<String> cacheObject = redisService.getCacheObject(redisKey);
        return R.ok(cacheObject);
    }
}