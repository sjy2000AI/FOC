//package cn.wilmar.work.util;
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
//import cn.wilmar.work.config.SVSProperties;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.lang3.StringUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Component;
//
//import javax.crypto.spec.SecretKeySpec;
//import java.nio.charset.StandardCharsets;
//import java.security.Key;
//import java.util.HashMap;
//import java.util.Map;
//
//@Slf4j
//@Component
//public class CFCAEncryptService {
//
//    @Value("${cfca.certDn}")
//    private  String certDn;
//    private final SVSProperties svsProperties;
//    private  SVBusiness svBusiness = null;
//    private  Session session = null;
//
//    private  String certBase64 = null;
//    @Autowired
//    public CFCAEncryptService(SVSProperties svsProperties) {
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
//    public  String keyGenerator() {
//        try {
//            String response = svBusiness.symmetricKeyCreateNetPlatform(MechanismKit.SM4_ECB);
//            log.info("response",response);
//            if (StringUtils.isNotEmpty(response)) {
//                String base64Key = XmlUtil.getNodeText(response, "SrcBase64");
//                log.info("生成密钥",Base64.decode(base64Key));
//                return new String(Base64.decode(base64Key));
//            }
//        } catch (Exception e) {
//            log.error("生成密钥出现异常：", e);
//        }
//        return null;
//    }
//
//    public  String sm4Encrypt(String sm4Key, String content) {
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
//    public  String envelopeData(String data) {
//        try {
//            if (StringUtils.isEmpty(certBase64)) {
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
//}
