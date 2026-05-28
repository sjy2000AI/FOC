package cn.wilmar.system.mapper;

import cn.wilmar.system.domain.CardNum;
import cn.wilmar.system.domain.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysIndexMapper {
    public int insertBatch(@Param("username") String username, @Param("menuList") List<SysMenu> menuList);

    public int deleteByUsername(@Param("username") String username);

    public List<Long> getMenuIds(@Param("username") String username);

    CardNum getCardNum(String username);
}
