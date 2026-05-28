package cn.wilmar.system.service.impl;

import cn.wilmar.system.domain.SysNotice;
import cn.wilmar.system.domain.SysNoticeInfo;
import cn.wilmar.system.mapper.SysNoticeMapper;
import cn.wilmar.system.service.ISysDeptService;
import cn.wilmar.system.service.ISysNoticeService;
import cn.wilmar.system.service.ISysSerialNumberService;
import cn.wilmar.system.service.ISysUserService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysDept;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Base64;
import java.util.Date;
import java.util.List;

/**
 * 公告 服务层实现
 *
 * @author ruoyi
 */
@Service
public class SysNoticeServiceImpl implements ISysNoticeService
{
    @Autowired
    private SysNoticeMapper noticeMapper;
    @Autowired
    private ISysUserService userService;
    @Autowired
    private ISysDeptService deptService;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;
    @Autowired
    private ISysSerialNumberService sysSerialNumberService;
    /**
     * 查询公告信息
     *
     * @param noticeId 公告ID
     * @return 公告信息
     */
//    @Slave
    @Override
    public SysNotice selectNoticeById(Long noticeId)
    {
        SysNotice notice = new SysNotice();
        notice.setNoticeId(noticeId);
        notice.setNoticeState("1");
        Long userId = FopSecurityUtils.getUserId();
        String userCode = noticeMapper.getUserCode(userId);
        notice.setCreateBy(userCode);
        noticeMapper.updateNoticed(notice);
        SysNotice sysNotice = noticeMapper.selectNoticeById(noticeId);
        Long noticeId1 = sysNotice.getNoticeId();
        sysNotice.setNoticeInfos(noticeMapper.getFileDatas(noticeId1));
        return sysNotice;
    }

    /**
     * 查询公告列表
     *
     * @param notice 公告信息
     * @return 公告集合
     */
    @Override
    public List<SysNotice> selectNoticeList(SysNotice notice)
    {
        LocalDate currenDate = LocalDate.now();
        List<SysNotice> noticeList = noticeMapper.selectAll();
        for (SysNotice sysNotice : noticeList) {
            Date topTime = sysNotice.getTopTime();
            Date topEnd = sysNotice.getTopEnd();
            if (ObjectUtils.isEmpty(topTime) || ObjectUtils.isEmpty(topEnd)) {
                continue;
            }
            LocalDate localDate = topTime.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate endDate = topEnd.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            if ("0".equals(sysNotice.getTop())) {
                if (currenDate.isBefore(localDate)) {
                    sysNotice.setTopStatus("1");
                    noticeMapper.updateTop(sysNotice);
                }else if(currenDate.isAfter(endDate)){
                    sysNotice.setTopStatus("1");
                    noticeMapper.updateTop(sysNotice);
                }else {
                    sysNotice.setTopStatus("0");
                    noticeMapper.updateTop(sysNotice);
                }
            }

        }
        if(FopSecurityUtils.isAdmin(FopSecurityUtils.getUserId())){
            return noticeMapper.selectNoticeList(notice);
        }else {
            Long userId = FopSecurityUtils.getUserId();
            FopSysUser fopSysUser =userService.selectMydeptByUserId(userId);
            String company =fopSysUser.getMyCompany();
            String dept = fopSysUser.getMyDept();
            String team =fopSysUser.getMyTeam();
            String createBy =fopSysUser.getNickName();
            notice.setCompany(company);
            notice.setDept(dept);
            notice.setTeam(team);
            notice.setCreateBy(createBy);
            return noticeMapper.selectNoticeListByDept(notice);
        }

    }

    /**
     * 查询首页列表
     *
     * @param notice 公告信息
     * @return 公告集合
     */
    @Override
    public List<SysNotice> selectNoticeListPage(SysNotice notice)
    {
        if(FopSecurityUtils.isAdmin(FopSecurityUtils.getUserId())){
            return noticeMapper.selectNoticeList(notice);
        }else {
            Long userId = FopSecurityUtils.getUserId();
            FopSysUser fopSysUser =userService.selectMydeptByUserId(userId);
            String company =fopSysUser.getMyCompany();
            String dept = fopSysUser.getMyDept();
            String team =fopSysUser.getMyTeam();
            String createBy =fopSysUser.getNickName();
            notice.setCompany(company);
            notice.setDept(dept);
            notice.setTeam(team);
            notice.setCreateBy(createBy);
            return noticeMapper.selectNoticeListByPage(notice);
        }

    }

    public String getNums(Long noticeId) {
        return noticeMapper.getNums(noticeId);
    }

    /**
     * 查询公告列表
     *
     * @param notice 公告信息
     * @return 公告集合
     */
    @Override
    public List<SysNotice> selectNoticeListMessage(SysNotice notice)
    {
        if (FopSecurityUtils.isAdmin(FopSecurityUtils.getUserId())) {
            return noticeMapper.selectNoticeListAll(notice);
        }else {
            Long userId = FopSecurityUtils.getUserId();
            String userCode = noticeMapper.getUserCode(userId);
            notice.setUserCode(userCode);
            return noticeMapper.selectNoticeListByUser(notice);
        }
    }
    /**
     * 新增公告
     *
     * @param notice 公告信息
     * @return 结果
     */
    @Override
    public int insertNotice(SysNotice notice)
    {
        String name =FopSecurityUtils.getLoginUser().getSysUser().getNickName();
        FopSysUser fopSysUser =userService.selectUserByNickName(name);
        notice.setUserCode(fopSysUser.getUserCode());
        notice.setStatus("2");
        Long deptId = notice.getDeptId();
        FopSysDept fopSysDept = deptService.selectDeptById(deptId);
        notice.setCompany(fopSysDept.getDeptName());
        notice.setDept(fopSysDept.getDeptName());
        notice.setTeam(fopSysDept.getDeptName());
        notice.setTag(fopSysDept.getTag());
        String code = null;
        try {
            code = sysSerialNumberService.getCode("notice");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        notice.setNumber(code);
        int i = noticeMapper.insertNotice(notice);
        List<SysNoticeInfo> noticeInfos = notice.getNoticeInfos();
        for (SysNoticeInfo noticeInfo : noticeInfos) {
            noticeInfo.setNoticeId(notice.getNoticeId());
            String nickName = FopSecurityUtils.getLoginUser().getSysUser().getNickName();
            noticeInfo.setCreateBy(nickName);
            noticeMapper.addFile(noticeInfo);
        }
        return i;
    }

    /**
     * 新增通知
     *
     * @param notice 消息通知
     * @return 结果
     */
    @Override
    public int insertMessage(SysNotice notice)
    {
        FopSysUser user = remoteFopSystemService.getUserByUserCode(notice.getUserCode(), SecurityConstants.INNER).getData();
        notice.setUsername(user.getNickName());
        notice.setStatus("2");
        return noticeMapper.insertNotice(notice);
    }

    /**
     * 线下培训消息（notice_type=4）：状态正常、未读
     */
    @Override
    public int insertOfflineTrainMessage(SysNotice notice)
    {
        FopSysUser user = remoteFopSystemService.getUserByUserCode(notice.getUserCode(), SecurityConstants.INNER).getData();
        notice.setUsername(user.getNickName());
        if (notice.getNoticeState() == null || notice.getNoticeState().isEmpty()) {
            notice.setNoticeState("0");
        }
        // 状态：0 正常
        notice.setStatus("0");
        return noticeMapper.insertNotice(notice);
    }
    /**
     * 修改公告
     *
     * @param notice 公告信息
     * @return 结果
     */
    @Override
    public int updateNotice(SysNotice notice)
    {
        Long deptId = notice.getDeptId();
        FopSysDept fopSysDept = deptService.selectDeptById(deptId);
        notice.setCompany(fopSysDept.getDeptName());
        notice.setDept(fopSysDept.getDeptName());
        notice.setTeam(fopSysDept.getDeptName());
        notice.setTag(fopSysDept.getTag());
        int i= noticeMapper.updateNotice(notice);
        List<SysNoticeInfo> noticeInfos = notice.getNoticeInfos();
        for (SysNoticeInfo noticeInfo : noticeInfos) {
            noticeInfo.setNoticeId(notice.getNoticeId());
            String nickName = FopSecurityUtils.getLoginUser().getSysUser().getNickName();
            noticeInfo.setCreateBy(nickName);
            noticeMapper.addFile(noticeInfo);
        }
        return i;
    }

    /**
     * 删除公告对象
     *
     * @param noticeId 公告ID
     * @return 结果
     */
    @Override
    public int deleteNoticeById(Long noticeId)
    {
        return noticeMapper.deleteNoticeById(noticeId);
    }

    /**
     * 批量删除公告信息
     *
     * @param noticeIds 需要删除的公告ID
     * @return 结果
     */
    @Override
    public int deleteNoticeByIds(Long[] noticeIds)
    {
        return noticeMapper.deleteNoticeByIds(noticeIds);
    }

    @Override
    public Integer getNumRead() {
        Long userId = FopSecurityUtils.getUserId();
        String userCode = noticeMapper.getUserCode(userId);
        return noticeMapper.getNumRead(userCode);
    }

    @Override
    public void addFile(List<SysNoticeInfo> noticeInfos) {
        for (SysNoticeInfo noticeInfo : noticeInfos) {
            String username = SecurityUtils.getUsername();
            noticeInfo.setCreateBy(username);
            noticeMapper.addFile(noticeInfo);
        }
    }

    @Override
    public void delFile(String id) {
        noticeMapper.delFile(id);
    }

    @Override
    public void sendAlls(Long[] array) {
        for (Long noticeId : array) {
            noticeMapper.sendAlls(noticeId);
        }
    }

    @Override
    public String getNuns(Long noticeId) {
        return noticeMapper.getNums(noticeId);
    }

    /**
     * 获取对应部门最新的通知公告
     */
    @Override
    public String getLatestDeptNotice(String myDept) {
        try {
            // 构建查询条件：部门等于myDept，类型等于8
            QueryWrapper<SysNotice> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("notice_content")
                    .eq("dept", myDept)
                    .eq("notice_type", "8")
                    .orderByDesc("create_time")
                    .last("LIMIT 1");

            // 查询并返回 notice_content 字段值
            List<Object> results = noticeMapper.selectObjs(queryWrapper);
            if (results == null || results.isEmpty()) {
                return null;
            }

            Object firstResult = results.get(0);

            String encoded = firstResult.toString();

            try {
                byte[] decodedBytes = Base64.getDecoder().decode(encoded);
                String decoded = new String(decodedBytes, "UTF-8");
                // 移除 HTML 标签和首尾空白字符
                String textContent = decoded.replaceAll("<[^>]+>", "").trim();
                return textContent;
            } catch (Exception e) {
                return encoded; // 若失败，返回原始字符串作为兜底
            }
        } catch (Exception e) {
            // 抛出运行时异常
            throw new RuntimeException("获取部门公告失败", e);
        }
    }


}
