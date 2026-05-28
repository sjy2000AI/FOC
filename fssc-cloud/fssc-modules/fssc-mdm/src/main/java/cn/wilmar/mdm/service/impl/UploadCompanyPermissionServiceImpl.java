package cn.wilmar.mdm.service.impl;

import cn.wilmar.mdm.mapper.UploadCompanyPermissionMapper;
import cn.wilmar.mdm.service.IUploadCompanyPermissionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 按公司代码的上传权限实现。
 */
@Slf4j
@Service
public class UploadCompanyPermissionServiceImpl implements IUploadCompanyPermissionService {

    private final UploadCompanyPermissionMapper uploadCompanyPermissionMapper;

    public UploadCompanyPermissionServiceImpl(UploadCompanyPermissionMapper uploadCompanyPermissionMapper) {
        this.uploadCompanyPermissionMapper = uploadCompanyPermissionMapper;
    }

    @Override
    public Set<String> getAllowedCompanyCodes(String username) {
        // 临时日志：入口必打，便于确认是否走到此方法及 username 是否为空（排查通过后可删除）
        if (username == null || username.trim().isEmpty()) {
            log.warn("[upload_company_permission] getAllowedCompanyCodes called with empty username, returning empty");
            return new HashSet<>();
        }
        String trimmedUser = username.trim();
        List<String> list = uploadCompanyPermissionMapper.selectCompanyCodesByUserId(trimmedUser);
        Set<String> allowed = list == null || list.isEmpty()
                ? new HashSet<>()
                : list.stream()
                        .map(c -> c != null ? c.trim() : "")
                        .filter(c -> !c.isEmpty())
                        .collect(Collectors.toSet());
        log.warn("[upload_company_permission] username={}, rawCount={}, allowed={}", trimmedUser, list != null ? list.size() : 0, allowed);
        return allowed;
    }

    @Override
    public List<String> findUnauthorizedCompanyCodes(String username, List<String> companyCodesInFile) {
        if (companyCodesInFile == null || companyCodesInFile.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> allowed = getAllowedCompanyCodes(username);
        return companyCodesInFile.stream()
                .filter(code -> code != null && !code.trim().isEmpty())
                .map(String::trim)
                .distinct()
                .filter(code -> !allowed.contains(code))
                .collect(Collectors.toList());
    }
}
