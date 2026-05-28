package cn.wilmar.system.controller;

import cn.wilmar.system.common.EmailConfig;
import cn.wilmar.system.domain.SysNotice;
import cn.wilmar.system.domain.SysNoticeInfo;
import cn.wilmar.system.service.ISysDictTypeService;
import cn.wilmar.system.service.ISysNoticeService;
import cn.wilmar.system.service.ISysUserNoticeService;
import cn.wilmar.system.service.ISysUserService;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.client.naming.utils.CollectionUtils;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.http.HttpMuleUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.domain.SysDictData;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import com.ruoyi.system.api.domain.fop.OfflineTrainNoticeReq;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 公告 信息操作处理
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/notice")
public class SysNoticeController extends BaseController
{
    @Autowired
    private ISysNoticeService noticeService;
    @Autowired
    private ISysUserService userService;
    @Autowired
    private ISysDictTypeService dictTypeService;
    @Autowired
    private ISysUserNoticeService sysUserNoticeService;
    @Value("${email.path}")
    private String emailPath;

    @Value("${email.sendFrom}")
    private String sendFrom;

    /**
     * 文件上传
     */
    @PostMapping("fileSave")
    public R<?> fileSave (@RequestBody List<SysNoticeInfo> noticeInfos) {
        noticeService.addFile(noticeInfos);
        return R.ok();
    }

    @GetMapping("delFile/{id}")
    public R<?> delFile(@PathVariable String id) {
        noticeService.delFile(id);
        return R.ok();
    }

    @GetMapping("sendAlls/{noticeIds}")
    public R<?> sendAlls(@PathVariable String noticeIds)     {
        String[] ids = noticeIds.split(",");
        Long[] array = Arrays.stream(ids).map(Long::parseLong).toArray(Long[]::new);
        noticeService.sendAlls(array);
        return R.ok();
    }

    /**
     * 获取通知公告列表
     */
    @GetMapping("/list")
    public TableDataInfo list(SysNotice notice)
    {
        startPage();
        List<SysNotice> list = noticeService.selectNoticeList(notice);
        for (SysNotice sysNotice : list) {
            sysNotice.setNums(noticeService.getNuns(sysNotice.getNoticeId()));
        }
        return getDataTable(list);
    }

    /**
     * 首页获取通知公告列表
     */
    @GetMapping("/listPage")
    public TableDataInfo listPage(SysNotice notice)
    {
        try {
            startPage();
            List<SysNotice> list = noticeService.selectNoticeListPage(notice);
            return getDataTable(list);
        } catch (Exception e) {
            TableDataInfo tableDataInfo = new TableDataInfo();
            tableDataInfo.setCode(500);
            tableDataInfo.setMsg("系统未知异常");
            return tableDataInfo;
        }
    }

    /**
     * 首页获取个人通知公告列表（带已读状态）
     */
    @GetMapping("/listPersonalPage")
    public TableDataInfo listPersonalPage(SysNotice notice)
    {
        try {
            startPage();
            List<SysNotice> list = noticeService.selectNoticeListPage(notice);
            String userName = FopSecurityUtils.getLoginUser().getSysUser().getUserName();
            FopSysUser fopSysUser = userService.selectUserByUserName(userName);
            String userCode = fopSysUser != null ? fopSysUser.getUserCode() : null;
            for (SysNotice sysNotice : list) {
                String isRead = sysUserNoticeService.selectIsReadByUserCodeAndNoticeId(userCode, sysNotice.getNoticeId());
                sysNotice.setIsRead(isRead);
            }
            return getDataTable(list);
        } catch (Exception e) {
            TableDataInfo tableDataInfo = new TableDataInfo();
            tableDataInfo.setCode(500);
            tableDataInfo.setMsg("系统未知异常");
            return tableDataInfo;
        }
    }

    /**
     * 获取消息列表
     */
    @GetMapping("/message")
    public TableDataInfo listMessage(SysNotice notice)
    {
        startPage();
        List<SysNotice> list = noticeService.selectNoticeListMessage(notice);
        return getDataTable(list);
    }
    /**
     * 根据通知公告编号获取详细信息
     */
    @GetMapping(value = "/{noticeId}")
    public AjaxResult getInfo(@PathVariable Long noticeId)
    {
        return success(noticeService.selectNoticeById(noticeId));
    }

    /**
     * 新增通知公告
     */
    @RequiresPermissions("system:notice:add")
    @Log(title = "通知公告", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysNotice notice)
    {
        notice.setCreateBy(FopSecurityUtils.getLoginUser().getSysUser().getNickName());
        return toAjax(noticeService.insertNotice(notice));
    }

    /**
     * 新增消息通知
     */
    @Log(title = "通知公告", businessType = BusinessType.INSERT)
    @PostMapping("/addMessage")
    public AjaxResult addMessage(@Validated @RequestBody SysNotice notice)
    {
        notice.setCreateBy(FopSecurityUtils.getLoginUser().getSysUser().getNickName());
        return toAjax(noticeService.insertMessage(notice));
    }

    @GetMapping("/sendAddrDatas")
    public void sendAddrDatas(@RequestParam("title") String title,@RequestParam("names") String names) {
        JSONArray objects = JSONObject.parseArray(names);
        for (int i = 0; i < objects.size(); i++) {
            Object o = objects.get(i);
            String string = o.toString();
            SysNotice sysNotice = new SysNotice();
            sysNotice.setUserCode(string);
            List<FopSysUser> list = userService.lambdaQuery().eq(FopSysUser::getUserCode, string).list();
            sysNotice.setUsername(list.get(0).getNickName());
            sysNotice.setNoticeType("4");
            sysNotice.setNoticeTitle("线下培训通知【" + title + "】");
            sysNotice.setNoticeContent(
                    "请您参加"+title+"的培训" );
            addMessage(sysNotice);
        }
    }

    /**
     * 线下培训通知：批量写入SysNotice消息（notice_type=4, status=0）
     */
    @PostMapping("/offlineTrain/notifyBatch")
    public R<?> offlineTrainNotifyBatch(@RequestBody OfflineTrainNoticeReq req) {
        if (req == null || req.getUserCodes() == null || req.getUserCodes().isEmpty()) {
            return R.ok();
        }
        String createBy = req.getCreateBy();
        if (createBy == null || createBy.isEmpty()) {
            // 兜底：没有登录上下文时用sys
            createBy = "sys";
        }
        for (String userCode : req.getUserCodes()) {
            if (userCode == null || userCode.trim().isEmpty()) {
                continue;
            }
            SysNotice sysNotice = new SysNotice();
            sysNotice.setUserCode(userCode.trim());
            sysNotice.setNoticeType("4");
            sysNotice.setStatus("0");
            sysNotice.setNoticeState("0");
            sysNotice.setNoticeTitle(req.getTitle());
            sysNotice.setNoticeContent(req.getContent());
            sysNotice.setCreateBy(createBy);
            sysNotice.setRemindType(req.getRemindType());
            noticeService.insertOfflineTrainMessage(sysNotice);
        }
        return R.ok();
    }

    /**
     * 线下培训邮件通知：channels 包含 EMAIL 时，发布时立即发送（不区分提醒时间）。
     */
    @PostMapping("/offlineTrain/emailBatch")
    public R<?> offlineTrainEmailBatch(@RequestBody OfflineTrainNoticeReq req) {
        if (req == null || req.getUserCodes() == null || req.getUserCodes().isEmpty()) {
            return R.ok();
        }
        String subject = escapeJsonString(req.getTitle());
        String content = escapeJsonString(req.getContent());
        for (String userCode : req.getUserCodes()) {
            if (userCode == null || userCode.trim().isEmpty()) {
                continue;
            }
            FopSysUser user = userService.lambdaQuery()
                    .eq(FopSysUser::getUserCode, userCode.trim())
                    .one();
            if (user == null || user.getEmail() == null || user.getEmail().trim().isEmpty()) {
                continue;
            }
            // 不区分 isSend/抄送，培训邮件直接发送
            sendMailWithImg(sendFrom, user.getEmail().trim(), "0", "", subject, content);
        }
        return R.ok();
    }

    private String escapeJsonString(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "")
                .replace("\n", "\\n");
    }
    @GetMapping("/sendDatas")
    public void sendDatas(@RequestParam("nickName") String nickName,@RequestParam("certificateName") String certificateName,@RequestParam("item") String item) {
        JSONObject jsonObject = JSONObject.parseObject(nickName);
        // collect 的 label 当前未使用，保留逻辑意义但不声明无用变量
        FopSysUser fopSysUser = userService.selectUserByNickNameFlag(jsonObject.getString("userName"));
        if (fopSysUser == null) {
            return;
        }
        LocalDate now = LocalDate.now();
        int monthValue = now.getMonthValue();
        int dayValue =now.getDayOfMonth();
        if ("sys".equals(item)) {
            SysNotice sysNotice = new SysNotice();
            sysNotice.setUserCode(fopSysUser.getUserCode());
            sysNotice.setUsername(fopSysUser.getNickName());
            sysNotice.setNoticeType("3");
            sysNotice.setNoticeTitle("【岗位资质过期提醒】截止"+monthValue+"月"+dayValue+"日");
            sysNotice.setNoticeContent(EmailConfig.emailData);
            addMessage(sysNotice);
        }else {
            String cc = "";
            String isSendPeople = fopSysUser.getIsSendPeople();
            if (!ObjectUtils.isEmpty(isSendPeople)) {
                String[] split = isSendPeople.split(",");
                List<FopSysUser> list = userService.lambdaQuery().in(FopSysUser::getUserId, split).ne(FopSysUser::getDelFlag, 2).list();
                List<String> collect1 = list.stream().map(FopSysUser::getEmail).collect(Collectors.toList());
                cc = String.join(",",collect1);
            }
            sendMailWithImg(
                    sendFrom,
                    fopSysUser.getEmail(),
                    fopSysUser.getIsSend(),
                    cc,
                    "【岗位资质过期提醒】截止"+monthValue+"月"+dayValue+"日",
                    "<div><p>各位同事，大家好：</p><p style='text-indent: 2em;'>依据《FSSC-HR-033 岗位资质管理制度A2》，岗位资质有效期为一年。</p><p style='text-indent: 2em;'>为保障公司业务岗位员工能符合岗位要求，做到100%持证上岗，人事行政部培训管理组每月发布【岗位资质过期提醒】邮件通知，包含已过期资质和3个月内即将过期资质的人员信息，以提醒相关同事及时关注并尽快重新参与认证考试获得资质。</p><p style='text-indent: 2em;'>其中，主岗资质要求100%重新认证，兼岗按需参与。</p><p style='text-indent: 2em; font-weight: bolder'>您的资质信息为：</p><table style='border-collapse: collapse; width: 100%; margin-left: 25px;'><tr><th style='padding: 8px; text-align: center; border-bottom: 1px solid #ddd; border-left: 1px solid #ddd; background-color: #f2f2f2;'>姓名</th><th style='padding: 8px; text-align: center; border-bottom: 1px solid #ddd; border-left: 1px solid #ddd; background-color: #f2f2f2;'>部门</th><th style='padding: 8px; text-align: center; border-bottom: 1px solid #ddd; border-left: 1px solid #ddd; background-color: #f2f2f2;'>组别</th><th style='padding: 8px; text-align: center; border-bottom: 1px solid #ddd; border-left: 1px solid #ddd; background-color: #f2f2f2;'>岗位</th><th style='padding: 8px; text-align: center; border-bottom: 1px solid #ddd; border-left: 1px solid #ddd; background-color: #f2f2f2;'>资质名称</th><th style='padding: 8px; text-align: center; border-bottom: 1px solid #ddd; border-left: 1px solid #ddd; background-color: #f2f2f2;'>岗位类型</th><th style='padding: 8px; text-align: center; border-bottom: 1px solid #ddd; border-left: 1px solid #ddd; background-color: #f2f2f2;'>有效起始</th><th style='padding: 8px; text-align: center; border-bottom: 1px solid #ddd; border-left: 1px solid #ddd; background-color: #f2f2f2;'>有效截止</th><th style='padding: 8px; text-align: center; border-bottom: 1px solid #ddd; border-left: 1px solid #ddd; background-color: #f2f2f2;'>有效剩余天数</th></tr><tr><td style='padding: 8px; text-align: center; border-bottom: 1px solid #ddd; border-left: 1px solid #ddd;'>"+fopSysUser.getNickName()+"</td><td style='padding: 8px; text-align: center; border-bottom: 1px solid #ddd; border-left: 1px solid #ddd;'>"+fopSysUser.getMyDept()+"</td><td style='padding: 8px; text-align: center; border-bottom: 1px solid #ddd; border-left: 1px solid #ddd;'>"+fopSysUser.getMyTeam()+"</td><td style='padding: 8px; text-align: center; border-bottom: 1px solid #ddd; border-left: 1px solid #ddd;'>"+fopSysUser.getMyPost()+"</td><td style='padding: 8px; text-align: center; border-bottom: 1px solid #ddd; border-left: 1px solid #ddd;'>"+jsonObject.getString("certificateName")+"</td><td style='padding: 8px; text-align: center; border-bottom: 1px solid #ddd; border-left: 1px solid #ddd;'>"+jsonObject.getString("postType")+"</td><td style='padding: 8px; text-align: center; border-bottom: 1px solid #ddd; border-left: 1px solid #ddd;'>"+jsonObject.getString("effectiveStartd")+"</td><td style='padding: 8px; text-align: center; border-bottom: 1px solid #ddd; border-left: 1px solid #ddd;'>"+jsonObject.getString("effectiveEndd")+"</td><td style='padding: 8px; text-align: center; border-bottom: 1px solid #ddd; border-left: 1px solid #ddd;'>"+jsonObject.getString("effectiveLeft")+"</td></tr></table><p style='text-indent: 2em;'>注：有效剩余天数小于0资质过期，大于0未过期。</p><p style='text-indent: 2em;'>如有问题，请联系人事行政部王露，感谢配合~</p></div>"
            );
        }
    }

    @GetMapping("/sendEmail")
    public void sendEmail(@RequestParam("documentNumber") String documentNumber, @RequestParam("nickName") String nickName) {
        sendMailWithImg(
                sendFrom,
                "fssc-su@cn.wilmar-intl.com",
                "0",
                "",
                "客服瑕疵反馈",
                "<div>业务单号：" + documentNumber + "，申请人：" + nickName + "，稽核主任反馈瑕疵责任节点：客服，请登记客服质量循环表并进行后续跟进</div>"
        );
    }

    public void sendMailWithImg(String from, String to,String isSend,String cc,
                                String subject, String text) {
        Map<String, String> headers = new HashMap<>();
        headers.put("source_sys_id","FOC");
        headers.put("target_sys_id","Email");
        headers.put("service_name","Email");
        if ("1".equals(isSend)) {
            HttpMuleUtil.doPost(
                    emailPath,
                    "{\n" +
                            "    \"subject\": \""+subject+"\",\n" +
                            "    \"to\": \""+to+"\",\n" +
                            "    \"cc\": \""+cc+"\",\n" +
                            "    \"sender\": \""+from+"\",\n" +
                            "    \"msgContent\": \""+text+"\"\n" +
                            "}",
                    headers
            );
        }else {
            HttpMuleUtil.doPost(
                    emailPath,
                    "{\n" +
                            "    \"subject\": \""+subject+"\",\n" +
                            "    \"to\": \""+to+"\",\n" +
                            "    \"sender\": \""+from+"\",\n" +
                            "    \"msgContent\": \""+text+"\"\n" +
                            "}",
                    headers
            );
        }
    }
    /**
     * 修改通知公告
     */
    @RequiresPermissions("system:notice:edit")
    @Log(title = "通知公告", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysNotice notice)
    {
        notice.setUpdateBy(FopSecurityUtils.getLoginUser().getSysUser().getNickName());
        return toAjax(noticeService.updateNotice(notice));
    }

    /**
     * 删除通知公告
     */
    @RequiresPermissions("system:notice:remove")
    @Log(title = "通知公告", businessType = BusinessType.DELETE)
    @DeleteMapping("/{noticeIds}")
    public AjaxResult remove(@PathVariable String noticeIds)
    {
        String[] ids = noticeIds.split(",");
        Long[] array = Arrays.stream(ids).map(Long::parseLong).toArray(Long[]::new);
        return toAjax(noticeService.deleteNoticeByIds(array));
    }

    /**
     * 获取对应部门通知公告列表
     */
    @GetMapping("/getDeptNotice")
    public AjaxResult getDeptNotice(String myDept)
    {
        logger.info("我的部门:"+myDept);

        return AjaxResult.success(noticeService.getLatestDeptNotice(myDept));
    }
}
