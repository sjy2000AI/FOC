package cn.wilmar.train.service.impl;

import cn.wilmar.train.domain.TrainEnrollRegister;
import cn.wilmar.train.mapper.TrainEnrollRegisterMapper;
import cn.wilmar.train.service.ITrainEnrollRegisterService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 岗位资质报名记录
 */
@Service
public class TrainEnrollRegisterServiceImpl
        extends ServiceImpl<TrainEnrollRegisterMapper, TrainEnrollRegister>
        implements ITrainEnrollRegisterService {

    @Resource
    private RemoteFopSystemService remoteFopSystemService;

    @Override
    public List<TrainEnrollRegister> selectList(TrainEnrollRegister query) {
        LambdaQueryWrapper<TrainEnrollRegister> qw = new LambdaQueryWrapper<>();
        if (query != null) {
            if (StringUtils.isNotEmpty(query.getUserName())) {
                qw.like(TrainEnrollRegister::getUserName, query.getUserName().trim());
            }
            if (query.getPlanExamDateStart() != null) {
                qw.ge(TrainEnrollRegister::getPlanExamDate, query.getPlanExamDateStart());
            }
            if (query.getPlanExamDateEnd() != null) {
                qw.le(TrainEnrollRegister::getPlanExamDate, query.getPlanExamDateEnd());
            }
            List<String> teams = splitCsv(query.getTeamNames());
            if (!teams.isEmpty()) {
                qw.in(TrainEnrollRegister::getTeamName, teams);
            }
            List<Long> deptIds = splitLongCsv(query.getDeptList());
            if (!deptIds.isEmpty()) {
                qw.in(TrainEnrollRegister::getDeptId, deptIds);
            }
            List<String> certs = splitCsv(query.getCertificateNames());
            if (!certs.isEmpty()) {
                qw.in(TrainEnrollRegister::getCertificateName, certs);
            }
            List<String> posts = splitCsv(query.getPostTypes());
            if (!posts.isEmpty()) {
                qw.in(TrainEnrollRegister::getPostType, posts);
            }
        }
        qw.orderByDesc(TrainEnrollRegister::getCreateTime);
        return baseMapper.selectList(qw);
    }

    @Override
    public int insertRegister(TrainEnrollRegister row) {
        if (row == null) {
            throw new ServiceException("参数不能为空");
        }
        if (StringUtils.isEmpty(row.getUserName())) {
            throw new ServiceException("考生姓名不能为空");
        }
        if (StringUtils.isEmpty(row.getCertificateName())) {
            throw new ServiceException("岗位资质不能为空");
        }
        if (StringUtils.isEmpty(row.getPostType())) {
            throw new ServiceException("岗位类型不能为空");
        }
        if (row.getPlanExamDate() == null) {
            throw new ServiceException("计划考试日期不能为空");
        }
        if (row.getRegisterDeadline() == null) {
            throw new ServiceException("报名截止日期不能为空");
        }
        if (row.getDeptId() == null && StringUtils.isNotEmpty(row.getUserName())) {
            R<FopSysUser> userResult = remoteFopSystemService.findByNickName(row.getUserName(), SecurityConstants.INNER);
            if (userResult != null && userResult.getData() != null) {
                row.setUserCode(userResult.getData().getUserCode());
                row.setDeptId(userResult.getData().getDeptId());
            }
        }
        Date now = new Date();
        row.setCreateTime(now);
        row.setUpdateTime(now);
        if (row.getRegisterDate() == null) {
            row.setRegisterDate(todayDate());
        }
        try {
            if (FopSecurityUtils.getLoginUser() != null
                    && FopSecurityUtils.getLoginUser().getSysUser() != null) {
                row.setCreateBy(FopSecurityUtils.getLoginUser().getSysUser().getNickName());
                if (StringUtils.isEmpty(row.getUserCode())) {
                    row.setUserCode(FopSecurityUtils.getLoginUser().getSysUser().getUserHrId());
                }
            }
        } catch (Exception ignored) {
            // 非登录上下文（如任务）不填
        }
        return baseMapper.insert(row);
    }

    private static Date todayDate() {
        LocalDate d = LocalDate.now();
        return Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private static List<String> splitCsv(String csv) {
        if (StringUtils.isEmpty(csv)) {
            return List.of();
        }
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(StringUtils::isNotEmpty)
                .collect(Collectors.toList());
    }

    private static List<Long> splitLongCsv(String csv) {
        if (StringUtils.isEmpty(csv)) {
            return List.of();
        }
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(StringUtils::isNotEmpty)
                .map(v -> {
                    try {
                        return Long.valueOf(v);
                    } catch (Exception ignore) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
}
