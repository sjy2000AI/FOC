package cn.wilmar.system.service.impl;

import cn.wilmar.system.mapper.LayoutMapper;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.RemoteFopSystemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LayoutService {
    @Autowired
    private LayoutMapper layoutMapper;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    @Slave
    public String getLayout(String username,String sqlStr,String layoutName) {
        String layoutStr = layoutMapper.getLayout(username,sqlStr,layoutName);
        return layoutStr;
    }

    public int saveLayoutPersonal(String username,String layoutName,String layoutStr) throws Exception{
        //删除该用户在表中已有的数据
        layoutMapper.deleteByUsername(username, layoutName);
        return layoutMapper.saveLayoutPersonal(username,layoutName,layoutStr);  //这里level默认为4，直接在mapper.xml里写了
    }

    public int saveLayoutDept(String username, String layoutName, String layoutStr, Long deptId) {
        //删除该dept在表中已有的数据
        layoutMapper.deleteByDeptId(deptId, layoutName);
        Integer level;  //判别level
        switch(remoteFopSystemService.getDeptById(deptId, SecurityConstants.INNER).getData().getTag()){
            case "g":
                level = 1;
                break;
            case "b":
                level = 2;
                break;
            case "z":
                level = 3;
                break;
            default:
                level = 0;
                break;
        }
        return layoutMapper.saveLayoutDept(deptId,level,layoutName,layoutStr);
    }

    public void removeByUserNameLayoutName(String userName, String layoutName) {
        layoutMapper.removeByUserNameLayoutName(userName, layoutName);
    }
}
