package cn.wilmar.mdm.service.impl;

import cn.hutool.core.collection.ListUtil;
import cn.wilmar.mdm.mapper.SysHrUserMapper;
import cn.wilmar.mdm.service.ISysHrUserService;
import com.baomidou.dynamic.datasource.annotation.Slave;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.system.api.domain.SysHrUser;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【sys_hr_user(HR员工信息表)】的数据库操作Service实现
 * @date 2023-12-13 13:32:17
 */
@Service
public class SysHrUserServiceImpl extends ServiceImpl<SysHrUserMapper, SysHrUser>
        implements ISysHrUserService {

    @Slave
    @Override
    public List<SysHrUser> getUserByMainJob(List<String> plans) {
        LambdaQueryWrapper<SysHrUser> lwq = new LambdaQueryWrapper<SysHrUser>()
                .select(SysHrUser::getUserId);
        List<List<String>> partionList = ListUtil.partition(plans, 1000);
        partionList.forEach(subList -> lwq.or().in(SysHrUser::getMainJob, subList));
        return list(lwq);
    }

}




