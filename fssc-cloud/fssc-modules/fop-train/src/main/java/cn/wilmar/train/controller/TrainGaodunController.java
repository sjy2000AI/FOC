package cn.wilmar.train.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.crypto.Mode;
import cn.hutool.crypto.Padding;
import cn.hutool.crypto.symmetric.DES;
import cn.wilmar.train.util.GaodunSsoUtil;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import cn.wilmar.train.service.impl.GaodunService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;


/**
 *
 * @author kongjie
 */
@RestController
@RequestMapping("/gaodun")
public class TrainGaodunController {
    @Autowired
    private GaodunService gaodunService;
    @Autowired
    private RemoteFopSystemService fopSystemService;

    @ApiOperation("获取单点登录到高顿的url")
    @GetMapping("/ssoUrl")
    public AjaxResult getGaodunSsoUrl(){
        String username = SecurityUtils.getUsername();
        String ssoUrl = null;
        try {
            //检查username在映射表中是否存在
            String gaodunAuth = gaodunService.checkUsername(username);
            if (StringUtils.isEmpty(gaodunAuth)) {
                ssoUrl = GaodunSsoUtil.getGaodunSsoUrl(username);
            }
            else{
                ssoUrl = GaodunSsoUtil.getGaodunSsoUrl(gaodunAuth);
            }
        } catch (Exception e) {
            throw new CustomException("高顿单点登录配置信息获取异常");
        }
        return AjaxResult.success(ssoUrl);
    }

    /**
     * 获取单点登录到益学堂的url
     * 简单单点集成
     * 单点加密使⽤的key为client_id的值
     * @author kongjie
     */
    @ApiOperation("获取单点登录到益学堂的url")
    @GetMapping("/yixuetang/ssoUrl")
    public R getYiXueTangSsoUrl() {
        try {
            String url = "https://yixuetang.wilmar.cn/user/sso_token/login";
            String client_id = "wpvn62vg";
            String client_secret = "49giemh1";
            String desKey = client_id;
            String code = "yihaikerry";
            String generate_time = Long.toString(System.currentTimeMillis());
            String expired = "7200";
            String userNames = SecurityContextHolder.getUserName();
            R<FopSysUser> userByUsername = fopSystemService.getUserByUsername(userNames, SecurityConstants.FROM_SOURCE);
            String email = userByUsername.getData().getEmail();
            if (ObjectUtil.isEmpty(email)) {
                return R.fail("邮箱为空，禁止跳转");
            }
            String userName;
            int i = email.indexOf("@");
            if (i != -1) {
                userName = email.substring(0, i);
            }else {
                return R.fail("无效的邮箱地址");
            }
            String rawToken = String.format("%s_%s_%s_%s_%s", client_id, client_secret, generate_time, expired, userName);
            String tokenBase64 = desEncryptBase64(rawToken, desKey);
            String ssoTokenUrl = new StringBuffer()
                    .append(url)
                    .append("?")
                    .append("token=").append(URLEncoder.encode(tokenBase64, "utf-8"))
                    .append("&")
                    .append("code=").append(code)
                    .append("&")
                    .append("source=").append("pc").toString();
            return R.ok(ssoTokenUrl);
        }catch (UnsupportedEncodingException e){
            return R.fail("token解析不成功");
        }
    }

    /**
     * 加密方法：DES加密+ECB模式+PKCS5
     * @author kongjie
     */
    public String desEncryptBase64(String data,String key) {
        DES des = new DES(Mode.ECB, Padding.PKCS5Padding, key.getBytes());
        String encryptBase64 = des.encryptBase64(data);
        return encryptBase64;
    }
}
