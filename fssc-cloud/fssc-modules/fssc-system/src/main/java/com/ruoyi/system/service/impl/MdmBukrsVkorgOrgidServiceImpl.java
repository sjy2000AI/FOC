package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.domain.MdmBukrsVkorgOrgid;
import com.ruoyi.system.mapper.MdmBukrsVkorgOrgidMapper;
import com.ruoyi.system.service.IMdmBukrsVkorgOrgidService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
* @author guofeng5
* @description 针对表【mdm_bukrs_vkorg_orgid(公司代码-销售组织，映射hr组织id)】的数据库操作Service实现
* @createDate 2024-05-07 09:06:14
*/
@Service
public class MdmBukrsVkorgOrgidServiceImpl extends ServiceImpl<MdmBukrsVkorgOrgidMapper, MdmBukrsVkorgOrgid>
    implements IMdmBukrsVkorgOrgidService {

    @Cacheable(value = CacheConstants.MDM_BUKRS_VKORG_ORGID, key="'list'")
    @Slave
    @Override
    public List<MdmBukrsVkorgOrgid> listAll() {
        return super.list();
    }


    @Override
    public String getOrgIdByBukrsAndVkorg(String bukrs, String vkorg) {
        String orgId = "";
        if(StringUtils.isEmpty(bukrs)){
            return orgId;
        }
        List<MdmBukrsVkorgOrgid> orgIdList = listAll();
        if(CollUtil.isEmpty(orgIdList)){
            return orgId;
        }
        List<MdmBukrsVkorgOrgid> list = orgIdList.stream().filter(item -> bukrs.equals(item.getBukrs())).toList();
        int size = CollUtil.size(list);
        if(size == 1){
            orgId = list.getFirst().getOrgId();
        } else if(size > 1){
            if(StringUtils.isNotEmpty(vkorg)){
                Optional<MdmBukrsVkorgOrgid> first = list.stream().filter(item -> vkorg.equalsIgnoreCase(item.getVkorg())).findFirst();
                if(first.isPresent()){
                    orgId = first.get().getOrgId();
                }
            }
            if(StringUtils.isEmpty(orgId)){
                orgId = list.getFirst().getOrgId();
            }
        }
        return orgId;
    }
}




