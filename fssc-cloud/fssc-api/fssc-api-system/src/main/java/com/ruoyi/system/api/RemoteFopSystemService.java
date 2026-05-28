package com.ruoyi.system.api;

import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.system.api.domain.fop.FopSysDept;
import com.ruoyi.system.api.domain.fop.FopSysRole;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import com.ruoyi.system.api.domain.fop.OfflineTrainNoticeReq;
import com.ruoyi.system.api.domain.fop.SendDate;
import com.ruoyi.system.api.domain.SysDictData;
import com.ruoyi.system.api.factory.RemoteFopUserFallbackFactory;
import com.ruoyi.system.api.model.LoginUser;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 *  fop-system远程调用
 * @author KongJie
 */
@FeignClient(contextId = "RemoteFopSystemService",
        value = ServiceNameConstants.FOP_SYSTEM, fallbackFactory = RemoteFopUserFallbackFactory.class)
public interface RemoteFopSystemService {
    /**
     * 通过用户名查询用户信息
     * @return 系统通用的LoginUser结构
     */
    @GetMapping("/user/info/remote/{username}")
    public R<LoginUser> getUserInfo(@PathVariable("username") String username, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 通过用户名查询用户信息
     * @return fop专用的FopSysUser结构
     */
    @GetMapping("/user/get/{username}")
    public R<FopSysUser> getUserByUsername(@PathVariable("username") String username,
                                           @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @GetMapping("/role/getId/{roleId}")
    public R<FopSysRole> getId(@PathVariable("roleId") Long roleId,
                               @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @GetMapping("/user/usercode/{usercode}")
    public R<FopSysUser> getUserByUserCode(@PathVariable("usercode") String usercode,
                                           @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @GetMapping("/dept/{deptId}")
    public R<FopSysDept> getDeptById(@PathVariable("deptId") Long deptId,
                                     @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @PostMapping("/dept/list/post")
    public R<List<FopSysDept>> listDept(@RequestBody FopSysDept dept,
                                        @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @PostMapping("/user/sendCfca")
    public void sendCfca(@RequestBody SendDate sendDate, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @PostMapping("/user/sendCfcaDelete")
    public void sendCfcaDelete(@RequestBody SendDate sendDate, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @GetMapping("/dept/deptByName/{deptName}")
    public R<FopSysDept> getDeptByName(@PathVariable("deptName") String deptName,
                                       @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @GetMapping("/user/findByNickName")
    public R<FopSysUser> findByNickName(@RequestParam("nickName") String nickName, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @GetMapping("/user/findByNickNameDe")
    public R<FopSysUser> findByNickNameDe(@RequestParam("nickName") String nickName,
                                         @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @GetMapping("/dept/allDept/{deptId}")
    public R<Map<String,String>> getAlldept(@PathVariable("deptId") Long deptId, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @GetMapping("/notice/sendDatas")
    void sendDatas(@RequestParam("nickName") String nickName,@RequestParam("certificateName") String certificateName,
                   @RequestParam("item") String item, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @GetMapping("/notice/sendEmail")
    void sendEmail(@RequestParam("documentNumber") String documentNumber,@RequestParam("nickName") String nickName, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @GetMapping("/notice/getDeptNotice")
    public AjaxResult getDeptNotice(@RequestParam("myDept") String myDept);

    @GetMapping("/notice/sendAddrDatas")
    void sendAddrDatas(@RequestParam("title") String title,@RequestParam("names") String names,
                       @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 线下培训 NOW/定时触发：写入SysNotice消息（notice_type=4）
     */
    @PostMapping("/notice/offlineTrain/notifyBatch")
    void offlineTrainNotifyBatch(@RequestBody OfflineTrainNoticeReq req,
                                 @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 线下培训：批量发送邮件（不区分提醒时间，发布时立即发送）
     */
    @PostMapping("/notice/offlineTrain/emailBatch")
    R<?> offlineTrainEmailBatch(@RequestBody OfflineTrainNoticeReq req,
                                @RequestHeader(SecurityConstants.FROM_SOURCE) String source);


    @PostMapping("/user/list/batch/usercode")
    public R<List<FopSysUser>> listBatchByUsercode(@RequestBody List<String> usercodes);


    @PostMapping("/user/list/batch/mydept")
    public R<List<String>> getUserByMydept(@RequestBody String mydept);

    @GetMapping("/serialNumber/node/{modle}")
    public R<String> getCodeFromNotice(@PathVariable("modle") String modle,
                                       @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @GetMapping(value = "/dict/data/type/{dictType}")
    public AjaxResult dictType(@PathVariable("dictType") String dictType);

    @PutMapping(value = "/dict/data")
    public AjaxResult editDictData(@RequestBody SysDictData dict,
                                   @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @PostMapping(value = "/dict/data")
    public AjaxResult addDictData(@RequestBody SysDictData dict,
                                  @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @DeleteMapping(value = "/dict/data/{dictCodes}")
    public AjaxResult removeDictData(@PathVariable("dictCodes") Long[] dictCodes,
                                     @RequestHeader(SecurityConstants.FROM_SOURCE) String source);
}
