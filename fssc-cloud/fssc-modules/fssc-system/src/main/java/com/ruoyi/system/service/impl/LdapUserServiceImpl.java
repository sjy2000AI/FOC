package com.ruoyi.system.service.impl;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import com.ruoyi.common.core.constant.UserConstants;
import com.ruoyi.common.core.text.Convert;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.domain.LdapUser;
import com.ruoyi.system.service.ILdapUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.naming.Context;
import javax.naming.NamingEnumeration;
import javax.naming.NamingException;
import javax.naming.directory.Attributes;
import javax.naming.directory.SearchControls;
import javax.naming.directory.SearchResult;
import javax.naming.ldap.*;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 取LDAP用户
 * @date 2023/9/20 12:48
 */
@Slf4j
@Service
public class LdapUserServiceImpl implements ILdapUserService {

    @Value("${spring.ldap.url}")
    private String ldapUrl;

    @Value("${spring.ldap.base}")
    private String ldapBase;

    @Value("${spring.ldap.userDn}")
    private String ldapUserDn;

    @Value("${spring.ldap.userPwd}")
    private String ldapUserPwd;

    @Value("${spring.ldap.filter}")
    private String ldapSearchFilter;

    @Override
    public List<LdapUser> getLdapUser(String startDate, String endDate) {
        Hashtable<String, String > env = new Hashtable();
        env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory");
        env.put(Context.SECURITY_AUTHENTICATION, "simple");
        env.put(Context.SECURITY_PRINCIPAL, ldapUserDn);
        env.put(Context.SECURITY_CREDENTIALS, ldapUserPwd);
        env.put(Context.PROVIDER_URL, ldapUrl);
        env.put(Context.REFERRAL, "follow");
        List<LdapUser> ldapUsers = new ArrayList<>();
        try {
            LdapContext ctx = new InitialLdapContext(env, null);
            String[] returnedAttrs = {"displayName","sAMAccountName", "employeeID", "userAccountControl", "whenChanged", "whenCreated"};
            SearchControls searchControls = new SearchControls();
            searchControls.setReturningAttributes(returnedAttrs);
            searchControls.setSearchScope(SearchControls.SUBTREE_SCOPE);

            //分页查询
            int pageSize = 100;
            byte[] cookie = null;
            ctx.setRequestControls(new Control[] { new PagedResultsControl(pageSize, Control.CRITICAL) });
            int totalResults = 0;
            do {
                NamingEnumeration<SearchResult> results = ctx.search(ldapBase, ldapSearchFilter, searchControls);
                while (null != results && results.hasMoreElements()) {
                    SearchResult searchResult = results.next();
                    // 得到符合条件的属性集
                    Attributes attrs = searchResult.getAttributes();
                    if (null != attrs) {
                        LdapUser ldapUser = new LdapUser();
                        if(null != attrs.get("displayName")){
                            ldapUser.setDisplayName(Convert.toStr(attrs.get("displayName").get()));
                        }
                        //HR员工号
                        if(null != attrs.get("employeeID")){
                            ldapUser.setEmployeeID(Convert.toStr(attrs.get("employeeID").get()));
                        }
                        //AD域账号
                        String sAMAccountName = attrs.get("sAMAccountName")==null ? "" : Convert.toStr(attrs.get("sAMAccountName").get());
                        ldapUser.setSAMAccountName(sAMAccountName);
                        //账号控制
                        String userAccountControl = null == attrs.get("userAccountControl") ? "" : Convert.toStr(attrs.get("userAccountControl").get());
                        ldapUser.setUserAccountControl(userAccountControl);
                        if (StringUtils.isNotEmpty(userAccountControl)) {
                            boolean isDeletedUser = isDeletedUser(Integer.parseInt(userAccountControl));
                            ldapUser.setEnabled(!isDeletedUser);
                        }
                        //创建时间
                        String whenCreated = attrs.get("whenCreated")==null ? "" : Convert.toStr(attrs.get("whenCreated").get());
                        //变更时间
                        String whenChanged = attrs.get("whenChanged")==null ? "" : Convert.toStr(attrs.get("whenChanged").get());
                        DateTime createDate = null, changeDate = null;
                        if(StringUtils.isNotEmpty(whenCreated) && whenCreated.length() >= 8){
                            createDate = DateUtil.parse(whenCreated.substring(0, 8), "yyyyMMdd");
                        }
                        if(StringUtils.isNotEmpty(whenChanged) && whenChanged.length() >= 8){
                            changeDate = DateUtil.parse(whenChanged.substring(0, 8), "yyyyMMdd");
                        }
                        DateTime startDateD = DateUtil.parse(startDate, "yyyyMMdd");
                        if(DateUtil.compare(createDate, startDateD) >= 0 || DateUtil.compare(changeDate, startDateD) >= 0){
                            ldapUser.setWhenCreated(DateUtil.format(createDate, "yyyy-MM-dd"));
                            ldapUser.setWhenChanged(DateUtil.format(changeDate, "yyyy-MM-dd"));
                            ldapUsers.add(ldapUser);
                        }
                    }
                    totalResults++;
                }
                cookie = parseControls(ctx.getResponseControls());
                ctx.setRequestControls(new Control[] { new PagedResultsControl(
                        pageSize, cookie, Control.CRITICAL) });
            } while ((cookie != null) && (cookie.length != 0));
            ctx.close();
            log.info("一共{}个AD账号，本次同步到{}个AD账号，用户信息详情：{}", totalResults, ldapUsers.size(), JSONUtil.toJsonStr(ldapUsers));
        } catch (Exception e) {
            log.error("获取LDAP账号报错，异常信息：{}", e.toString());
        }
        return ldapUsers;
    }

    /**
     * @param userAccountControl
     * @return * @return boolean
     * @description 判断用户是否有效
     * @author zhanliangliang
     * @date 2023/9/20 14:35
     */
    private boolean isDeletedUser(int userAccountControl) {
        //TRUSTED_TO_AUTH_FOR_DELEGATION - 允许该帐户进行委派
        if (userAccountControl >= 16777216) {
            userAccountControl = userAccountControl - 16777216;
        }
        //PASSWORD_EXPIRED - (Windows 2000/Windows Server 2003) 用户的密码已过期
        if (userAccountControl >= 8388608) {
            userAccountControl = userAccountControl - 8388608;
        }
        //DONT_REQ_PREAUTH
        if (userAccountControl >= 4194304) {
            userAccountControl = userAccountControl - 4194304;
        }
        //USE_DES_KEY_ONLY - (Windows 2000/Windows Server 2003) 将此用户限制为仅使用数据加密标准 (DES) 加密类型的密钥
        if (userAccountControl >= 2097152) {
            userAccountControl = userAccountControl - 2097152;
        }
        //NOT_DELEGATED - 设置此标志后，即使将服务帐户设置为信任其进行 Kerberos 委派，也不会将用户的安全上下文委派给该服务
        if (userAccountControl >= 1048576) {
            userAccountControl = userAccountControl - 1048576;
        }
        //TRUSTED_FOR_DELEGATION - 设置此标志后，将信任运行服务的服务帐户（用户或计算机帐户）进行 Kerberos 委派。任何此类服务都可模拟请求该服务的客户端。若要允许服务进行 Kerberos 委派，必须在服务帐户的 userAccountControl 属性上设置此标志
        if (userAccountControl >= 524288) {
            userAccountControl = userAccountControl - 524288;
        }
        //SMARTCARD_REQUIRED - 设置此标志后，将强制用户使用智能卡登录
        if (userAccountControl >= 262144) {
            userAccountControl = userAccountControl - 262144;
        }
        //MNS_LOGON_ACCOUNT - 这是 MNS 登录帐户
        if (userAccountControl >= 131072) {
            userAccountControl = userAccountControl - 131072;
        }
        //DONT_EXPIRE_PASSWORD-密码永不过期
        if (userAccountControl >= 65536) {
            userAccountControl = userAccountControl - 65536;
        }
        //MNS_LOGON_ACCOUNT - 这是 MNS 登录帐户
        if (userAccountControl >= 2097152) {
            userAccountControl = userAccountControl - 2097152;
        }
        //SERVER_TRUST_ACCOUNT - 这是属于该域的域控制器的计算机帐户
        if (userAccountControl >= 8192) {
            userAccountControl = userAccountControl - 8192;
        }
        //WORKSTATION_TRUST_ACCOUNT - 这是运行 Microsoft Windows NT 4.0 Workstation、Microsoft Windows NT 4.0 Server、Microsoft Windows 2000 Professional 或 Windows 2000 Server 并且属于该域的计算机的计算机帐户
        if (userAccountControl >= 4096) {
            userAccountControl = userAccountControl - 4096;
        }
        //INTERDOMAIN_TRUST_ACCOUNT - 对于信任其他域的系统域，此属性允许信任该系统域的帐户
        if (userAccountControl >= 2048) {
            userAccountControl = userAccountControl - 2048;
        }

        //NORMAL_ACCOUNT - 这是表示典型用户的默认帐户类型
        if (userAccountControl >= 512) {
            userAccountControl = userAccountControl - 512;
        }
        //TEMP_DUPLICATE_ACCOUNT - 此帐户属于其主帐户位于另一个域中的用户。此帐户为用户提供访问该域的权限，但不提供访问信任该域的任何域的权限。有时将这种帐户称为“本地用户帐户”
        if (userAccountControl >= 256) {
            userAccountControl = userAccountControl - 256;
        }
        //ENCRYPTED_TEXT_PASSWORD_ALLOWED - 用户可以发送加密的密码
        if (userAccountControl >= 128) {
            userAccountControl = userAccountControl - 128;
        }
        //PASSWD_CANT_CHANGE - 用户不能更改密码。可以读取此标志，但不能直接设置它
        if (userAccountControl >= 64) {
            userAccountControl = userAccountControl - 64;
        }
        //PASSWD_NOTREQD - 不需要密码
        if (userAccountControl >= 32) {
            userAccountControl = userAccountControl - 32;
        }
        //LOCKOUT
        if (userAccountControl >= 16) {
            userAccountControl = userAccountControl - 16;
        }
        //HOMEDIR_REQUIRED - 需要主文件夹
        if (userAccountControl >= 8) {
            userAccountControl = userAccountControl - 8;
        }
        //ACCOUNTDISABLE - 禁用用户帐户   不能减掉禁用账户
        if (userAccountControl >= 2) {
            return true;
        }
        return false;
    }

    /**
     * @param controls
     * @return byte[]
     * @description cookie处理
     * @author zhanliangliang
     * @date 2023/9/21 10:07
     */
    private byte[] parseControls(Control[] controls) throws NamingException {
        byte[] cookie = null;
        if (controls != null) {
            for (int i = 0; i < controls.length; i++) {
                if (controls[i] instanceof PagedResultsResponseControl) {
                    PagedResultsResponseControl prrc = (PagedResultsResponseControl) controls[i];
                    cookie = prrc.getCookie();
                }
            }
        }
        return (cookie == null) ? new byte[0] : cookie;
    }

}
