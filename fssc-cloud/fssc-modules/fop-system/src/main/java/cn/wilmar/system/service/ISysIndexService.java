package cn.wilmar.system.service;

import cn.wilmar.system.domain.CardNum;
import cn.wilmar.system.domain.SysMenu;

import java.util.List;

public interface ISysIndexService {


    /**
     *  用户提交"快捷操作"的修改
     * @author KongJie
     */
    public int commitFast(String username, List<SysMenu> menuList) throws Exception;

    /**
     *  根据username获取"快捷操作"列表
     * @author KongJie
     */
    public List<SysMenu> getFast(String username) throws Exception;

    /**
     * 获取username对应的cardNum
     * @author kongjie
     */
    CardNum getCardNum(String username);
}
