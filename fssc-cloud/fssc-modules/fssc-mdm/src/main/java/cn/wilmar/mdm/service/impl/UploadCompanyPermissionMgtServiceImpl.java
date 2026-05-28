package cn.wilmar.mdm.service.impl;

import cn.wilmar.mdm.domain.UploadCompanyPermission;
import cn.wilmar.mdm.domain.dto.CompanyPermissionTemplateDto;
import cn.wilmar.mdm.mapper.UploadCompanyPermissionMapper;
import cn.wilmar.mdm.service.IUploadCompanyPermissionMgtService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.security.utils.SecurityUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class UploadCompanyPermissionMgtServiceImpl implements IUploadCompanyPermissionMgtService {

    private final UploadCompanyPermissionMapper mapper;

    public UploadCompanyPermissionMgtServiceImpl(UploadCompanyPermissionMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public List<UploadCompanyPermission> listByUsername(String username) {
        LambdaQueryWrapper<UploadCompanyPermission> q = new LambdaQueryWrapper<>();
        q.eq(UploadCompanyPermission::getUserId, username).orderByAsc(UploadCompanyPermission::getCompanyCode);
        return mapper.selectList(q);
    }

    @Override
    public int add(String username, String companyCode, String remark) {
        if (username == null || companyCode == null || companyCode.trim().isEmpty()) {
            return 0;
        }
        Date now = new Date();
        String operator = SecurityUtils.getUsername();
        if (operator == null) {
            operator = "";
        } else {
            operator = operator.trim();
        }
        UploadCompanyPermission e = new UploadCompanyPermission();
        e.setUserId(username.trim());
        e.setCompanyCode(companyCode.trim());
        e.setRemark(remark != null ? remark.trim() : null);
        e.setCreateBy(operator);
        e.setCreateTime(now);
        e.setUpdateBy(operator);
        e.setUpdateTime(now);
        return mapper.insert(e);
    }

    @Override
    public int deleteByUsernameAndCompanyCode(String username, String companyCode) {
        LambdaQueryWrapper<UploadCompanyPermission> q = new LambdaQueryWrapper<>();
        q.eq(UploadCompanyPermission::getUserId, username).eq(UploadCompanyPermission::getCompanyCode, companyCode);
        return mapper.delete(q);
    }

    @Override
    public int batchImport(List<CompanyPermissionTemplateDto> rows) {
        if (rows == null || rows.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (CompanyPermissionTemplateDto row : rows) {
            String username = row.getUsername();
            String companyCode = row.getCompanyCode();
            if (username == null || companyCode == null || username.trim().isEmpty() || companyCode.trim().isEmpty()) {
                continue;
            }
            try {
                int n = add(username.trim(), companyCode.trim(), null);
                if (n > 0) {
                    count++;
                }
            } catch (DuplicateKeyException e) {
                // 已存在 (user_id, company_code) 唯一约束，跳过
            }
        }
        return count;
    }
}
