package cn.wilmar.mdm.service;

import cn.wilmar.mdm.domain.UploadCompanyPermission;
import cn.wilmar.mdm.domain.dto.CompanyPermissionTemplateDto;

import java.util.List;

/**
 * 利润目标达成上传-公司代码权限维护（供配置页 D7 使用），按用户名（域账号）维护。
 */
public interface IUploadCompanyPermissionMgtService {

    List<UploadCompanyPermission> listByUsername(String username);

    int add(String username, String companyCode, String remark);

    int deleteByUsernameAndCompanyCode(String username, String companyCode);

    /**
     * 按模板批量导入：每行（用户名、公司代码）非空则新增一条权限，已存在则跳过。
     *
     * @return 成功新增条数
     */
    int batchImport(List<CompanyPermissionTemplateDto> rows);
}
