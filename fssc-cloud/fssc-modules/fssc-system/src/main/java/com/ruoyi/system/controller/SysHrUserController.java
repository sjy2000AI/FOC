package com.ruoyi.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.UserConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.system.api.domain.SysHrUser;
import com.ruoyi.system.service.ISysHrUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: HR员工信息
 * @date 2023/12/13 15:14
 */
@RestController
@RequestMapping("/hrUser")
@Api(tags = "HR员工主数据")
public class SysHrUserController extends BaseController {

    @Autowired
    private ISysHrUserService userService;

    @ApiOperation(value = "分页查询HR员工信息")
    @GetMapping("/list")
    public TableDataInfo<SysHrUser> list(){
        startPage();
        return getDataTable(userService.listAll());
    }


    @ApiOperation(value = "根据ID查询HR员工信息")
    @GetMapping("/list/id/{id}")
    public R<SysHrUser> listById(@PathVariable Long id){
        return R.ok(userService.listById(id));
    }

    @ApiOperation(value = "根据HR员工工号查询HR员工信息")
    @GetMapping("/list/userId/{userId}")
    public R<SysHrUser> listByUserId(@ApiParam(value = "HR员工工号") @PathVariable String userId){
        return R.ok(userService.listByUserId(userId));
    }

    @GetMapping("/list/bukrs")
    public R<List<SysHrUser>> listByBukrs(@ApiParam(name = "bukrs", value = "公司代码", required = true)
                                          @NotBlank(message = "加载业务员，公司代码不能为空") @RequestParam("bukrs") String bukrs,
                                          @ApiParam(name = "epmInf", value = "员工编号或员工编号")
                                          @RequestParam("epmInf") String epmInf){
        return R.ok(userService.listByBukrs(bukrs, epmInf));
    }

    @ApiOperation(value = "新增HR员工信息")
    @Log(title = "HR用户管理", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Boolean> add(@Validated @RequestBody SysHrUser sysHrUser){
        long count = userService.count(new LambdaQueryWrapper<SysHrUser>().
                eq(SysHrUser::getUserId, sysHrUser.getUserId()));
        if (count >= 1){
            return R.fail(String.format("员工工号[%s]已存在！", sysHrUser.getUserId()));
        }
        return R.ok(userService.save(sysHrUser));
    }

    @ApiOperation(value = "更新HR员工信息")
    @Log(title = "HR用户管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Boolean> update(@RequestBody SysHrUser sysHrUser){
        //ID有值则优先根据ID更新；userId有值则根据userId更新；不存在根据其他字段更新的情况
        if(sysHrUser.getId() > 0){
            return R.ok(userService.updateById(sysHrUser));
        } else if (StringUtils.isNotEmpty(sysHrUser.getUserId())) {
            return R.ok(userService.update(sysHrUser,
                    new LambdaUpdateWrapper<SysHrUser>().
                            eq(SysHrUser::getUserId, sysHrUser.getUserId())));
        } else {
            return R.fail("id和userId不能同时为空！");
        }
    }

    @ApiOperation(value = "根据多个ID物理删除HR员工数据")
    @Log(title = "HR用户管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Boolean> delete(@ApiParam(value = "ID数组") @PathVariable Long[] ids){
        return R.ok(userService.removeByIds(Arrays.stream(ids).toList()));
    }

    @ApiOperation(value = "根据多个ID禁用HR员工信息")
    @Log(title = "HR用户管理", businessType = BusinessType.UPDATE)
    @PutMapping("/lock/{ids}")
    public R<Boolean> lockUser(@ApiParam(value = "ID数组") @PathVariable Long[] ids){
        List<SysHrUser> sysHrUsers = new ArrayList<>();
        for (Long id : ids) {
            SysHrUser sysHrUser = new SysHrUser();
            sysHrUser.setId(id);
            sysHrUser.setIsDeleted(Integer.valueOf(UserConstants.USER_DISABLE));
            sysHrUsers.add(sysHrUser);
        }
        return R.ok(userService.updateBatchById(sysHrUsers));
    }
    @ApiOperation(value = "根据多个ID解禁HR员工信息")
    @Log(title = "HR用户管理", businessType = BusinessType.UPDATE)
    @PutMapping("/unlock/{ids}")
    public R<Boolean> unlockUser(@ApiParam(value = "ID数组") @PathVariable Long[] ids){
        List<SysHrUser> sysHrUsers = new ArrayList<>();
        for (Long id : ids) {
            SysHrUser sysHrUser = new SysHrUser();
            sysHrUser.setId(id);
            sysHrUser.setIsDeleted(Integer.valueOf(UserConstants.NORMAL));
            sysHrUsers.add(sysHrUser);
        }
        return R.ok(userService.updateBatchById(sysHrUsers));
    }

    @ApiOperation(value = "批量新增/更新HR员工信息")
    @PostMapping("/saveOrUpdateBatch")
    public R<Integer> saveOrUpdateBatch(@RequestBody List<SysHrUser> sysHrUsers){
        return R.ok(userService.saveOrUpdateBactch(sysHrUsers));
    }

}
