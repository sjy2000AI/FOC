package com.ruoyi.system.api.factory;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysDept;
import com.ruoyi.system.api.domain.fop.FopSysRole;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import com.ruoyi.system.api.domain.fop.OfflineTrainNoticeReq;
import com.ruoyi.system.api.domain.fop.SendDate;
import com.ruoyi.system.api.domain.SysDictData;
import com.ruoyi.system.api.model.LoginUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 *  fop-system服务降级处理
 * @author KongJie
 */
@Component
public class RemoteFopUserFallbackFactory implements FallbackFactory<RemoteFopSystemService> {
    private static final Logger log = LoggerFactory.getLogger(RemoteFopUserFallbackFactory.class);

    @Override
    public RemoteFopSystemService create(Throwable throwable)
    {
        log.error("用户服务调用失败:{}", throwable.getMessage());
        return new RemoteFopSystemService() {

            @Override
            public R<LoginUser> getUserInfo(String username, String source) {
                return R.fail("用户信息获取失败【getUserInfo】" + throwable.getMessage());
            }

            @Override
            public R<FopSysUser> findByNickName(String nickName, String source) {
                return R.fail("用户信息获取失败【getNickName】" + throwable.getMessage());
            }

            @Override
            public R<FopSysUser> findByNickNameDe(String nickName, String source) {
                return R.fail("用户信息获取失败【getNickName】" + throwable.getMessage());
            }

            @Override
            public R<FopSysUser> getUserByUsername(String username, String source) {
                return R.fail("用户信息获取失败【getUserByUsername】:" + throwable.getMessage());
            }

            @Override
            public R<FopSysRole> getId(Long roleId, String source) {
                return R.fail("角色信息获取失败【getUserByUsername】:" + throwable.getMessage());
            }

            @Override
            public R<FopSysUser> getUserByUserCode(String usercode, String source) {
                return R.fail("用户信息获取失败【getUserByUserCode】:" + throwable.getMessage());
            }

            @Override
            public R<FopSysDept> getDeptById(Long deptId, String source) {
                return R.fail("部门信息获取失败【getDeptById】:" + throwable.getMessage());
            }

            @Override
            public R<List<FopSysDept>> listDept(FopSysDept dept, String source) {
                return R.fail("部门信息获取失败【getDeptById】:" + throwable.getMessage());
            }

            @Override
            public R<FopSysDept> getDeptByName(String deptName, String source) {
                return R.fail("根据部门名称获取部门信息获取失败【getDeptByName】:" + throwable.getMessage());
            }

            @Override
            public R<Map<String, String>> getAlldept(Long deptId, String source) {
                return R.fail("部门信息获取失败【getAlldept】:" + throwable.getMessage());
            }

            @Override
            public void sendDatas(String userCode,String certificateName,String item, String source) {
                throw new RuntimeException("过期数据推送异常" + throwable.getMessage());
            }

            @Override
            public void sendEmail(String documentNumber,String nickName,String source) {
                throw new RuntimeException("客服邮件推送异常" + throwable.getMessage());
            }


            @Override
            public AjaxResult getDeptNotice(String myDept) {
                throw new RuntimeException("获取部门公告异常" + throwable.getMessage());
            }

            @Override
            public void sendCfca(SendDate sendDate,  String source) {
                throw new RuntimeException("同步新增用户异常" + throwable.getMessage());
            }

            @Override
            public void sendCfcaDelete(SendDate sendDate,  String source) {
                throw new RuntimeException("同步删除用户异常" + throwable.getMessage());
            }

            @Override
            public void sendAddrDatas(String title, String names, String source) {
                throw new RuntimeException("培训地址异常" + throwable.getMessage());
            }

            @Override
            public void offlineTrainNotifyBatch(OfflineTrainNoticeReq req, String source) {
                throw new RuntimeException("线下培训通知写入异常" + throwable.getMessage());
            }

            @Override
            public R<?> offlineTrainEmailBatch(OfflineTrainNoticeReq req, String source) {
                return R.fail("线下培训邮件发送异常" + throwable.getMessage());
            }


            @Override
            public R<List<FopSysUser>> listBatchByUsercode(List<String> usercodes) {
                return R.fail("用户信息获取失败:" + throwable.getMessage());
            }

            @Override
            public R<List<String>> getUserByMydept(String mydept) {
                return R.fail("用户信息获取失败:" + throwable.getMessage());
            }


            @Override
            public R<String> getCodeFromNotice(String modle, String source) {
                return R.fail("业务单号生成失败！" + throwable.getMessage());
            }

            @Override
            public AjaxResult dictType(String dictType){
                throw new RuntimeException("获取字典异常"+throwable.getMessage());
            }

            @Override
            public AjaxResult editDictData(SysDictData dict, String source) {
                throw new RuntimeException("修改字典异常" + throwable.getMessage());
            }

            @Override
            public AjaxResult addDictData(SysDictData dict, String source) {
                throw new RuntimeException("新增字典异常" + throwable.getMessage());
            }

            @Override
            public AjaxResult removeDictData(Long[] dictCodes, String source) {
                throw new RuntimeException("删除字典异常" + throwable.getMessage());
            }
        };
    }
}
