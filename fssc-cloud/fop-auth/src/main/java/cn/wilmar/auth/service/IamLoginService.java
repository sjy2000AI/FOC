package cn.wilmar.auth.service;

import cn.wilmar.auth.form.IamUserInfo;
import cn.wilmar.auth.iam.IamLoginProperties;
import com.alibaba.fastjson2.JSON;
import com.ruoyi.common.core.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.conn.ClientConnectionManager;
import org.apache.http.conn.scheme.Scheme;
import org.apache.http.conn.scheme.SchemeRegistry;
import org.apache.http.conn.ssl.SSLSocketFactory;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.util.EntityUtils;
import org.springframework.stereotype.Service;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.io.IOException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.Map;

@Slf4j
@Service
public class IamLoginService {

    private final IamLoginProperties iamProperties;

    public IamLoginService(IamLoginProperties iamProperties) {
        this.iamProperties = iamProperties;
    }

    /**
     * 根据code获取access_token
     *
     * @param code
     * @return
     */
    public String getAccessToken(String code) throws IOException {
        String url = iamProperties.getTokenUrl() + "?client_id=" + iamProperties.getClientId() +
                "&client_secret=" + iamProperties.getAppSecret() + "&grant_type=authorization_code" +
                "&redirect_uri=" + iamProperties.getRedirectUri() + "&code=" + code;

        HttpRequestBase httpRequest = new HttpPost(url);
        String httpType = "http";
        if (url.startsWith("https")) {
            httpType = "https";
        }

        HttpClient httpClient = getHttpClient(httpType);

        HttpResponse httpResponse = httpClient.execute(httpRequest);
        HttpEntity repentity = httpResponse.getEntity();//调用getEntity()方法获取到一个HttpEntity实例
        String resp = EntityUtils.toString(repentity, "utf-8");
        System.out.println("-----url：" + url);
        System.out.println("-----获取token返回：" + resp);
        System.out.println("HTTP Response Status:" + httpResponse.getStatusLine().getStatusCode());
        if (httpResponse.getStatusLine().getStatusCode() == 200) {
            Map<String, String> maps = (Map<String, String>) JSON.parse(resp);
            if (maps.containsKey("access_token")) {
                return maps.get("access_token");
            }
            return null;
        } else {
            throw new ServiceException("获取iam token失败：" + resp);
        }
    }

    /**
     * 根据access_token获取用户
     *
     * @param accessToken
     * @return
     * @throws IOException
     */
    public IamUserInfo getIamUserInfoByToken(String accessToken) throws IOException {
        String url = iamProperties.getProfileUrl() + "?access_token=" + accessToken;

        HttpRequestBase httpRequest = new HttpGet(url);

        String httpType = "http";
        if (url.startsWith("https")) {
            httpType = "https";
        }

        HttpClient httpClient = getHttpClient(httpType);

        HttpResponse httpResponse = httpClient.execute(httpRequest);
        if (httpResponse.getStatusLine().getStatusCode() == 200) {

            HttpEntity repentity = httpResponse.getEntity();//调用getEntity()方法获取到一个HttpEntity实例
            String resp = EntityUtils.toString(repentity, "utf-8");//用EntityUtils.toString()这个静态方法将HttpEntity转换成字符串,防止服务器返回的数据带有中文,所以在转换的时候将字符集指定成utf-8就可以了
            System.out.println("接收数据：" + resp);
            return JSON.parseObject(resp, IamUserInfo.class);
        } else {
            HttpEntity repentity = httpResponse.getEntity();
            String resp = EntityUtils.toString(repentity, "utf-8");
            throw new ServiceException("获取iam userinfo失败:" + resp);
        }
    }

    private HttpClient getHttpClient(String httpType) {
        HttpClient httpClient = null;

        if ("https".equals(httpType)) {
            try {
                httpClient = new SSLHttpClient();
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            httpClient = new DefaultHttpClient();
        }
        return httpClient;
    }

    class SSLHttpClient extends DefaultHttpClient {
        public SSLHttpClient() throws Exception {
            SSLContext ctx = SSLContext.getInstance("TLS");
            X509TrustManager tm = new X509TrustManager() {
                @Override
                public void checkClientTrusted(X509Certificate[] chain,
                                               String authType) throws CertificateException {
                }

                @Override
                public void checkServerTrusted(X509Certificate[] chain,
                                               String authType) throws CertificateException {
                }

                @Override
                public X509Certificate[] getAcceptedIssuers() {
                    return null;
                }
            };
            ctx.init(null, new TrustManager[]{tm}, null);
            SSLSocketFactory ssf = new SSLSocketFactory(ctx,
                    SSLSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER);
            ClientConnectionManager ccm = this.getConnectionManager();
            SchemeRegistry sr = ccm.getSchemeRegistry();
            sr.register(new Scheme("https", 443, ssf));
        }
    }
}
