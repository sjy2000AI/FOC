package cn.wilmar.system.service.impl;

import cn.wilmar.system.domain.CardNum;
import cn.wilmar.system.domain.SysMenu;
import cn.wilmar.system.mapper.SysIndexMapper;
import cn.wilmar.system.mapper.SysMenuMapper;
import cn.wilmar.system.service.ISysIndexService;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.RemoteFopWorkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SysIndexServiceImpl implements ISysIndexService {

    @Autowired
    private SysIndexMapper sysIndexMapper;

    @Autowired
    private SysMenuMapper sysMenuMapper;

    @Autowired
    private RemoteFopWorkService remoteFopWorkService;

    @Override
    public int commitFast(String username, List<SysMenu> menuList) throws Exception{
//        if (menuList.size() > 0 ){
        //删除sys_user_fast表中已有的user_name关联数据
        sysIndexMapper.deleteByUsername(username);
        //批量插入数据
        if (menuList.size() > 0 ) {
            return sysIndexMapper.insertBatch(username, menuList);
        }else{
            return 0;
        }
//        }
//        else {
//            throw new RuntimeException("用户未勾选快捷菜单");
//        }
    }

    @Slave
    @Override
    public List<SysMenu> getFast(String username) throws Exception {
        //查询user_fast表中的关联记录
        List<Long> menuIds = sysIndexMapper.getMenuIds(username);
        if(menuIds.size() > 0){
            //组合成：(1,2,3,4)
            String searchStr = "(";
            for (Long index : menuIds){
                searchStr =  searchStr + index +", ";
            }
            searchStr = searchStr.substring(0,searchStr.length() - 2);//删除最后多余的", "
            searchStr =  searchStr + ")";
            //批量查询
            return sysMenuMapper.selectBatch(searchStr);
        }else {
            return new ArrayList<SysMenu>();
        }

    }

    @Override
    public CardNum getCardNum(String username) {
//        CardNum cardNum = sysIndexMapper.getCardNum(username);
        CardNum cardNum = new CardNum();
        cardNum.setWorkPendNum(0L);
//      临时设置非作业待办数量
        cardNum.setNoworkPendNum(remoteFopWorkService.getTotalNum().getData());
        cardNum.setOtherPendNum(0L);
        return cardNum;
    }
}
