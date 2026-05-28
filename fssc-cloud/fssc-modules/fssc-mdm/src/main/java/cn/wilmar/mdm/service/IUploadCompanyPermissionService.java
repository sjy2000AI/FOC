package cn.wilmar.mdm.service;

import java.util.List;
import java.util.Set;

/**
 * 利润目标达成上传 - 按公司代码的上传权限（按用户名/域账号）。
 * 校验当前用户是否可上传文件中出现的所有公司代码。
 */
public interface IUploadCompanyPermissionService {

    /**
     * 获取用户可上传的公司代码集合（按用户名）
     */
    Set<String> getAllowedCompanyCodes(String username);

    /**
     * 校验用户是否有权上传这些公司代码；若无权则返回未授权的公司代码列表（空表示全部有权）（按用户名）
     */
    List<String> findUnauthorizedCompanyCodes(String username, List<String> companyCodesInFile);
}
