//package cn.wilmar.reimb.util;
//
//import cfca.sadk.algorithm.common.Mechanism;
//import cfca.sadk.algorithm.common.MechanismKit;
//import cfca.sadk.lib.crypto.JCrypto;
//import cfca.sadk.lib.crypto.Session;
//import cfca.sadk.org.bouncycastle.util.encoders.Hex;
//import cfca.sadk.util.Base64;
//import cfca.sadk.util.EncryptUtil;
//import cfca.sadk.util.EnvelopeUtil;
//import cfca.sadk.x509.certificate.X509Cert;
//import cfca.svs.api.ClientEnvironment;
//import cfca.svs.api.SVBusiness;
//import cfca.svs.api.util.XmlUtil;
//import cn.wilmar.reimb.config.SVSProperties;
//import com.ruoyi.common.core.constant.CacheConstants;
//import com.ruoyi.common.redis.service.RedisService;
//import com.ruoyi.common.security.utils.DictUtils;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.lang3.StringUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import javax.crypto.spec.SecretKeySpec;
//import java.nio.charset.StandardCharsets;
//import java.security.Key;
//import java.util.HashMap;
//import java.util.Map;
//
///**
// * @author zhanliangliang
// * @version 1.0
// * @description cfca sm4加解密
// * @date 2025/2/8 17:06
// */
//@Slf4j
//@Component
//public class CFCAEncryptService {
//
//    private final RedisService redisService;
//
//    private final SVSProperties svsProperties;
//
//    private Session session = null;
//
//    private SVBusiness svBusiness = null;
//
//    private String certBase64 = null;
//
//    @Autowired
//    public CFCAEncryptService(RedisService redisService, SVSProperties svsProperties) {
//        this.redisService = redisService;
//        this.svsProperties = svsProperties;
//    }
//
//    @Autowired
//    public void init() {
//        try {
//            Map<String, String> clientParameters = new HashMap<>();
//            clientParameters.put("logbackConfigPath", svsProperties.getLogbackConfigPath());
//            clientParameters.put("receiveTimeout", svsProperties.getReceiveTimeout());
//            //获取配置文件信息
//            ClientEnvironment.initClientEnvironmentByParam(svsProperties.getHosts()
//                    , svsProperties.getPort()
//                    , svsProperties.getConnectTimeout()
//                    , clientParameters);
//            if (session == null) {
//                JCrypto.getInstance().initialize(JCrypto.JSOFT_LIB, null);
//                session = JCrypto.getInstance().openSession(JCrypto.JSOFT_LIB);
//            }
//            if (svBusiness == null) {
//                svBusiness = new SVBusiness();
//            }
//        } catch (Exception e) {
//            log.error("EncryptionService初始化config配置文件出现异常：", e);
//        }
//    }
//
//    /**
//     * sm4解密
//     *
//     * @param sm4Key  sm4密钥
//     * @param content 要加密的明文
//     * @return java.lang.String 加密后的密文
//     * @author zhanliangliang
//     * @date 2025/2/11 16:42
//     */
//    public String sm4Encrypt(String sm4Key, String content) {
//        String encryptedContent = "";
//        try {
//            Mechanism mechanism = new Mechanism(MechanismKit.SM4_ECB);
//            Key key = new SecretKeySpec(Hex.decode(sm4Key), "SM4");
//            byte[] base64Bytes = EncryptUtil.encrypt(mechanism, key, content.getBytes(StandardCharsets.UTF_8), session);
//            encryptedContent = new String(base64Bytes, StandardCharsets.UTF_8);
//        } catch (Exception e) {
//            log.error("sm4加密出现异常：", e);
//        }
//        return encryptedContent;
//    }
//
//    /**
//     * sm4解密
//     *
//     * @param sm4Key           sm4密钥
//     * @param encryptedContent 加密的内容
//     * @return java.lang.String 解密后的内容
//     * @author zhanliangliang
//     * @date 2025/2/11 16:41
//     */
//    public String sm4Decrypt(String sm4Key, String encryptedContent) {
//        String content = "";
//        try {
//            Mechanism mechanism = new Mechanism(MechanismKit.SM4_ECB);
//            Key key = new SecretKeySpec(Hex.decode(sm4Key), "SM4");
//            byte[] base64Bytes = EncryptUtil.decrypt(mechanism, key, encryptedContent.getBytes(StandardCharsets.UTF_8), session);
//            content = new String(base64Bytes, StandardCharsets.UTF_8);
//        } catch (Exception e) {
//            log.error("sm4解密出现异常：", e);
//        }
//        return content;
//    }
//
//    /**
//     * 打开数字信封，拿到密钥
//     *
//     * @param envelopeMsg 通过结果传过来的数字信封
//     * @return java.lang.String 放在数字信封里的密钥
//     * @author zhanliangliang
//     * @date 2025/2/11 13:18
//     */
//    public String openEnvelope(String envelopeMsg) {
//        try {
//            String response = svBusiness.openEnvelopMsg(envelopeMsg);
//            if (StringUtils.isNotEmpty(response)) {
//                if ("0".equals(XmlUtil.getNodeText(response, "ErrorCode"))) {
//                    String base64Src = XmlUtil.getNodeText(response, "SrcBase64");
//                    return new String(Base64.decode(base64Src));
//                } else {
//                    log.error("打开数字信封，拿到密钥失败：{}", XmlUtil.getNodeText(response, "ErrorDesc"));
//                }
//            }
//        } catch (Exception e) {
//            log.error("数字信封解密出现异常：", e);
//        }
//        return null;
//    }
//
//    /**
//     * 从SVS生成密钥转入信封
//     *
//     * @return java.lang.String 返回数字信封
//     * @author zhanliangliang
//     * @date 2025/2/11 16:39
//     */
//    public String envelopeKey() {
//        String key = keyGenerator();
//        if (StringUtils.isEmpty(key)) {
//            log.error("将密钥装入信封时，获取密钥失败！");
//            return null;
//        }
//        return envelopeData(key);
//    }
//
//    /**
//     * 生成数字信封
//     *
//     * @param data 需要放入信封的数据
//     * @return java.lang.String 返回数字信封
//     * @author zhanliangliang
//     * @date 2025/2/11 16:22
//     */
//    public String envelopeData(String data) {
//        try {
//            if (StringUtils.isEmpty(certBase64)) {
//                String certDn = redisService.getCacheObject(DictUtils.getCacheConfigKey(CacheConstants.KEY_SVS_CERT_DN));
//                String cert = svBusiness.downLoadUserCert(certDn);
//                if (StringUtils.isEmpty(cert)) {
//                    log.error("生成信封时，未获取到证书");
//                    return null;
//                }
//
//                //获取到的证书是个xml，取CertBase64节点下的数据
//                certBase64 = XmlUtil.getNodeText(cert, "CertBase64");
//            }
//
//            X509Cert x509Cert = new X509Cert(certBase64.getBytes());
//            X509Cert[] receiverCerts = new X509Cert[]{x509Cert};
//            // 创建数字信封
//            byte[] cmsEnvelopedDataBase64 = EnvelopeUtil.envelopeMessage(data.getBytes(StandardCharsets.UTF_8), MechanismKit.SM4_ECB, receiverCerts, session);
//            return new String(cmsEnvelopedDataBase64, StandardCharsets.UTF_8);
//        } catch (Exception e) {
//            log.error("生成信封出现异常：", e);
//        }
//        return null;
//    }
//
//    /**
//     * 生成密钥
//     * @param
//     * @return: java.lang.String
//     * @author: zhanliangliang
//     * @time: 2025/2/13 12:50
//     */
//    public String keyGenerator() {
//        try {
//            String response = svBusiness.symmetricKeyCreateNetPlatform(MechanismKit.SM4_ECB);
//            if (StringUtils.isNotEmpty(response)) {
//                String base64Key = XmlUtil.getNodeText(response, "SrcBase64");
//                return new String(Base64.decode(base64Key));
//            }
//        } catch (Exception e) {
//            log.error("生成密钥出现异常：", e);
//        }
//        return null;
//    }
//
//}
