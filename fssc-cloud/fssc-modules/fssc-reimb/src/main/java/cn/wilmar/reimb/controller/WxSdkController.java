package cn.wilmar.reimb.controller;

import cn.wilmar.reimb.domain.vo.JsSdkConfig;
import cn.wilmar.reimb.service.IWxSdkService;
import com.ruoyi.common.core.domain.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zhouming
 * @version 1.0
 * @description: 微信sdk的controller
 * @date 2024/8/28 14:16
 */
@Api(tags = "微信sdk的controller")
@RestController
@RequestMapping("/wx-sdk")
public class WxSdkController {

    private final IWxSdkService wxSdkService;

    //企业微信固定参数
    private static final String TICKET_TYPE = "agent_config";

    @Autowired
    public WxSdkController(IWxSdkService wxSdkService) {
        this.wxSdkService = wxSdkService;
    }

    /**
     * 获取企业微信js sdk配置
     * @return: com.ruoyi.common.core.domain.R<String>
     * @author: zhouming
     * @date: 2024年9月29日 17:08
     */
    @ApiOperation(value = "获取企业微信js sdk config")
    @GetMapping("/ticket/info")
    public R<JsSdkConfig> getTicketInfo(@RequestParam("url") String url) {
        return R.ok(wxSdkService.getJsSdkConfig(url, null));
    }

    /**
     * 获取企业微信js sdk配置
     * @return: com.ruoyi.common.core.domain.R<String>
     * @author: zhouming
     * @time: 2024年9月29日 17:08
     */
    @ApiOperation(value = "获取企业微信js sdk config")
    @GetMapping("/agent/ticket/info")
    public R<JsSdkConfig> getAgentTicketInfo(@RequestParam("url") String url) {
        return R.ok(wxSdkService.getJsSdkConfig(url, TICKET_TYPE));
    }

}
