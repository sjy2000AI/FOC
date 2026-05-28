//package cn.wilmar.work.controller;
//
//import cn.hutool.core.util.IdUtil;
//import cn.wilmar.work.domain.QRInfoResp;
//import cn.wilmar.work.domain.VerifyQrCodeResp;
//import cn.wilmar.work.util.CFCAEncryptService;
//import com.alibaba.fastjson.JSON;
//import com.alibaba.fastjson.JSONObject;
//import com.google.zxing.BarcodeFormat;
//
//import java.io.UnsupportedEncodingException;
//
//import com.google.zxing.client.j2se.MatrixToImageWriter;
//import com.google.zxing.common.BitMatrix;
//import com.google.zxing.qrcode.QRCodeWriter;
//import com.ruoyi.common.core.constant.MuleHeaderContants;
//import com.ruoyi.common.core.domain.R;
//import com.ruoyi.common.core.utils.http.HttpMuleUtil;
//import com.ruoyi.common.security.utils.SecurityUtils;
//import io.swagger.annotations.Api;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.data.redis.core.StringRedisTemplate;
//import org.springframework.web.bind.annotation.*;
//
//import javax.imageio.ImageIO;
//import java.awt.image.BufferedImage;
//import java.io.ByteArrayOutputStream;
//import java.util.*;
//import java.util.concurrent.TimeUnit;
//
//@Api(tags = "wra 支付认证controller")
//@RestController
//@RequestMapping("/wra")
//@Slf4j
//public class WraController {
//
//    @Value("${cfca.getUrl}")
//    private  String getUrl;
//
//    @Value("${cfca.clientId}")
//    private  String clientId;
//
//    @Value("${cfca.clientSecret}")
//    private  String clientSecret;
//
//    @Value("${cfca.verifyUrl}")
//    private  String verifyUrl;
//
//    private final CFCAEncryptService cfcaEncryptService;
//
//    @Autowired
//    private StringRedisTemplate stringRedisTemplate;
//
//    public WraController(CFCAEncryptService cfcaEncryptService) {
//        this.cfcaEncryptService = cfcaEncryptService;
//    }
//
//    /**
//     * 模拟二维码成功
//     */
//
//    @PostMapping("/getQRcode/{adAccountNo}/{userName}")
//    public QRInfoResp getQRcode(@PathVariable String adAccountNo, @PathVariable String userName) throws Exception {
//        String s = stringRedisTemplate.opsForValue().get("qrcode:" + SecurityUtils.getUserId());
//        System.out.println(s);
//        if ("1".equals(s)) {
//            QRInfoResp qrInfoResp = new QRInfoResp();
//            qrInfoResp.setData("506");
//            return qrInfoResp;
//        }
//        String transId = IdUtil.fastUUID();
//        QRInfoResp qrInfoResp = QRInfoResp.fail();
//        try {
//            Map<String, Object> params = new LinkedHashMap<>();
//            params.put("clientId", clientId);
//            params.put("clientSecret", clientSecret);
//            params.put("timestamp", createTimestamp());
//            params.put("nonce", generateRandomNumber());
//            params.put("adAccountNo", adAccountNo);   //域账号
//            params.put("username", userName);       //员工姓名
//            params.put("business", "FOC扫码登录");
//            //sm4加密
//            String key = cfcaEncryptService.keyGenerator();
//            //参数
//            Map<String, String> bodyMap = new HashMap<String, String>();
//            bodyMap.put("encryptedText", cfcaEncryptService.sm4Encrypt(key, JSON.toJSONString(params)));
//            String bodyJson = JSON.toJSONString(bodyMap);
//            log.info("云证通获取二维码,transId: " + transId + ",adAccountNo: " + adAccountNo + ",In: " + bodyJson);
//            //配置Header（header信息、自定义header）
//            Map<String, String> header = new HashMap<>();
//            header.put(MuleHeaderContants.SOURCE_SYS_ID, "FOC");
//            header.put(MuleHeaderContants.TARGET_SYS_ID, "WRA");
//            header.put(MuleHeaderContants.TRANS_ID, transId);
//            header.put("envelopMsg", cfcaEncryptService.envelopeData(key));
//            //请求接口
//            String respData = HttpMuleUtil.doPost(getUrl,bodyJson,header);
//            log.info("云证通获取二维码,transId: " + transId + ",adAccountNo: " + adAccountNo + ",Out: " + respData);
//            qrInfoResp = JSON.parseObject(respData, QRInfoResp.class);
//        } catch (Exception e) {
//            String message = "云证通获取二维码异常,transId: " + transId;
//            qrInfoResp = QRInfoResp.fail("获取二维码异常, 请联系管理员!");
//            log.error(message + e.getMessage());
//        }
//        String data = qrInfoResp.getData();
//        QRCodeWriter qrCodeWriter = new QRCodeWriter();
//        BitMatrix encode = qrCodeWriter.encode(data, BarcodeFormat.QR_CODE, 100, 100);
//        BufferedImage bufferedImage = MatrixToImageWriter.toBufferedImage(encode);
//        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
//        ImageIO.write(bufferedImage,"png",byteArrayOutputStream);
//        String base = Base64.getEncoder().encodeToString(byteArrayOutputStream.toByteArray());
//        String base64 = "data:image/png;base64," + base;
//        qrInfoResp.setBase64(base64);
//        return qrInfoResp;
//    }
//
//
//    @PostMapping("/verifyQRcode")
//    public R verifyQRcode(String qrcode) throws UnsupportedEncodingException {
//        String transId = IdUtil.fastUUID();
//        VerifyQrCodeResp verifyResp = VerifyQrCodeResp.initialized();
//        try {
//            Map<String, Object> params = new LinkedHashMap<>();
//            params.put("verifyContent", qrcode);
//            String jsonStr = JSON.toJSONString(params);
//            log.info("云证通扫码验证,transId: " + transId + ",In: " + jsonStr);
//            //配置Header（header信息、自定义header）
//            Map<String, String> header = new HashMap<>();
//            header.put(MuleHeaderContants.SOURCE_SYS_ID, "FOC");
//            header.put(MuleHeaderContants.TARGET_SYS_ID, "WRA");
//            header.put(MuleHeaderContants.TRANS_ID, transId);
//            //配置请求参数
//            String respData = HttpMuleUtil.doPost(verifyUrl,jsonStr,header);
//            //解析结果
//            log.info("云证通扫码验证,transId: " + transId + ",Out: " + respData);
//            QRInfoResp qrInfoResp = JSONObject.toJavaObject(JSONObject.parseObject(respData),
//                    QRInfoResp.class);
//            if(qrInfoResp != null && qrInfoResp.getCode() < 0) {
//                verifyResp = VerifyQrCodeResp.fail("未获取云证通扫码验证结果，请联系管理员！");
//            }
//            System.out.println("code"+qrInfoResp.getCode());
//            verifyResp.setCode(convertCfcaQrResult(qrInfoResp.getCode()));
//            System.out.println("code转换"+convertCfcaQrResult(qrInfoResp.getCode()));
//            verifyResp.setMsg(verifyResp.getMsg());
//        } catch (Exception e) {
//            verifyResp = VerifyQrCodeResp.fail("云证通扫码验证异常，请稍后重试！");
//            log.error("云证通扫码验证异常," + e.getMessage());
//        }
//        if (verifyResp.getCode().equals("200")|| verifyResp.getCode().equals("506")) {
//            stringRedisTemplate.opsForValue().set("qrcode:"+SecurityUtils.getUserId(),"1");
//        }
//        //200成功 500失败 502异常 501验证中
//        return R.ok(verifyResp);
//    }
//
//
//    public String createTimestamp() {
//        return Long.toString(System.currentTimeMillis());
//    }
//
//    /**
//     * @description 转换cfca响应码后返回给应用系统
//     * cfca响应码 → 应用系统映射关系如下：
//     * - 响应码 1  -> 场景一响应码 500 (参数校验失败)
//     * - 响应码 20 -> 场景一响应码 500 (未经授权的IP)
//     * - 响应码 31 -> 场景一响应码 500 (请用户先去企微小程序申请证书)
//     * - 响应码 50 -> 场景一响应码 500 (非法业务二维码或非法唤起参数)
//     * - 响应码 91 -> 场景一响应码 500 (header未包含数字信封)
//     * - 响应码 92 -> 场景一响应码 500 (缺少密文请求体)
//     * - 响应码 93 -> 场景一响应码 500 (解密用户信息异常)
//     * - 响应码 98 -> 场景一响应码 500 (数字信封解密异常)
//     * - 响应码 99 -> 场景一响应码 500 (密文解密异常)
//     * - 响应码 501 -> 场景一响应码 501 (初始化)
//     * - 响应码 502 -> 场景一响应码 502 (校验中)
//     * - 响应码 503 -> 场景一响应码 500 (校验失败)
//     * @param cfcaVerifyResult 响应码
//     * @return 返回应用系统响应码
//     * @throws IllegalArgumentException 如果响应码无效
//     */
//    private String convertCfcaQrResult(int cfcaVerifyResult) {
//        switch (cfcaVerifyResult) {
//            case 200:
//            case 506:
//                return "200";
//            // 参数校验失败, 转换为500返回错误消息
//            case 1:
//            case 20:
//            case 31:
//            case 50:
//            case 51:
//            case 52:
//            case 53:
//            case 59:
//            case 91:
//            case 92:
//            case 93:
//            case 98:
//            case 99:
//            case 503:
//            case 505:
//                return "500";
//            // 二维码状态异常（503,505）, 校验失败，返回502二维码已过期; 重新获取二维码
//            case 507:
//                return "502";
//            // 验证中，返回501初始化
//            case 501:
//            case 502:
//            case 504:
//            default:
//                return "501";
//        }
//    }
//
//    public String generateRandomNumber() {
//        Random random = new Random();
//        // 生成 1000 到 9999 之间的随机数
//        int randomNumber = random.nextInt(9000) + 1000;
//        return String.valueOf(randomNumber);
//    }
//}
