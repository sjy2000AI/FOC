package com.ruoyi.system.controller;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import javax.servlet.http.HttpServletResponse;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.flowable.api.RemoteFlowInstanceService;
import cn.wilmar.flowable.api.domain.FlowInstance;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.Fssc2Constant;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.EncryptUtils;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.system.domain.SysConfig;
import com.ruoyi.system.service.ISysConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.SecurityUtils;

/**
 * 参数配置 信息操作处理
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/config")
public class SysConfigController extends BaseController
{
    private final ISysConfigService configService;
    private final RemoteFlowInstanceService remoteFlowInstanceService;
    private final RedisService redisService;

    @Autowired
    public SysConfigController(ISysConfigService configService,
                               RemoteFlowInstanceService remoteFlowInstanceService,
                               RedisService redisService) {
        this.configService = configService;
        this.remoteFlowInstanceService = remoteFlowInstanceService;
        this.redisService = redisService;
    }

    /**
     * 获取参数配置列表
     */
    @RequiresPermissions("system:config:list")
    @GetMapping("/list")
    public TableDataInfo list(SysConfig config)
    {
        startPage();
        List<SysConfig> list = configService.selectConfigList(config);
        return getDataTable(list);
    }

    @Log(title = "参数管理", businessType = BusinessType.EXPORT)
    @RequiresPermissions("system:config:export")
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysConfig config)
    {
        List<SysConfig> list = configService.selectConfigList(config);
        ExcelUtil<SysConfig> util = new ExcelUtil<SysConfig>(SysConfig.class);
        util.exportExcel(response, list, "参数数据");
    }

    /**
     * 根据参数编号获取详细信息
     */
    @GetMapping(value = "/{configId}")
    public AjaxResult getInfo(@PathVariable Long configId)
    {
        return success(configService.selectConfigById(configId));
    }

    /**
     * 根据参数键名查询参数值
     */
    @GetMapping(value = "/configKey/{configKey}")
    public AjaxResult getConfigKey(@PathVariable String configKey)
    {
        return success(configService.selectConfigByKey(configKey));
    }

    /**
     * 新增参数配置
     */
    @RequiresPermissions("system:config:add")
    @Log(title = "参数管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysConfig config)
    {
        if (!configService.checkConfigKeyUnique(config))
        {
            return error("新增参数'" + config.getConfigName() + "'失败，参数键名已存在");
        }
        config.setCreateBy(SecurityUtils.getUsername());
        return toAjax(configService.insertConfig(config));
    }

    /**
     * 修改参数配置
     */
    @RequiresPermissions("system:config:edit")
    @Log(title = "参数管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysConfig config)
    {
        if (!configService.checkConfigKeyUnique(config))
        {
            return error("修改参数'" + config.getConfigName() + "'失败，参数键名已存在");
        }
        config.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(configService.updateConfig(config));
    }

    /**
     * 删除参数配置
     */
    @RequiresPermissions("system:config:remove")
    @Log(title = "参数管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{configIds}")
    public AjaxResult remove(@PathVariable Long[] configIds)
    {
        configService.deleteConfigByIds(configIds);
        return success();
    }

    /**
     * 刷新参数缓存
     */
    @RequiresPermissions("system:config:remove")
    @Log(title = "参数管理", businessType = BusinessType.CLEAN)
    @DeleteMapping("/refreshCache")
    public AjaxResult refreshCache()
    {
        configService.resetConfigCache();
        return success();
    }

    @GetMapping("/getEpmUrl/{businessId}/{procType}")
    public R<String> getEpmUrl(@PathVariable("businessId") String businessId,
                               @PathVariable("procType") String procType){
        String sso_ticket;
        List<FlowInstance> instList = Optional.ofNullable(
                        remoteFlowInstanceService.getProcInstByBIds(new String[]{businessId}, SecurityConstants.INNER))
                .map(R::getData).orElseGet(Collections::emptyList);
        if(CollUtil.isNotEmpty(instList)){
            // 域账号 + 时间戳
            String data = SecurityContextHolder.getUserName() + "@@" + DateUtils.dateTimeNow();
            String epmHost = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + Fssc2Constant.FSSC2_EPM_HOST_URL);
            String encryptKey = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + Fssc2Constant.FSSC2_AES_ENCRYPT_KEY);
            try {
                sso_ticket = EncryptUtils.aesEncrypt(data, encryptKey, EncryptUtils.AESCBCPKCS5Padding,EncryptUtils.IV_SPEC_STR);
                String ssoUrl = String.format("%s?sso_ticket=%s&businessId=%s&procType=%s", epmHost, sso_ticket, businessId, procType);
                // 拼接url并返回
                return R.ok(ssoUrl);
            } catch (Exception e) {
                return R.fail("获取EPM加密地址失败！");
            }
        }
        return R.fail("单据"+businessId+"不存在!");
    }
}
