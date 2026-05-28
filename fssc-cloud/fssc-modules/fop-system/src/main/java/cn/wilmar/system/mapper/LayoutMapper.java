package cn.wilmar.system.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface LayoutMapper {

    int saveLayoutPersonal(@Param("username") String username, @Param("layoutName") String layoutName, @Param("layoutStr") String layoutStr);

    int deleteByUsername(@Param("username") String username, @Param("layoutName") String layoutName);

    String getLayout(@Param("username") String username, @Param("sqlStr") String sqlStr, @Param("layoutName") String layoutName);

    int deleteByDeptId(@Param("deptId") Long deptId, @Param("layoutName") String layoutName);

    int saveLayoutDept(@Param("deptId") Long deptId, @Param("level") Integer level, @Param("layoutName") String layoutName, @Param("layoutStr") String layoutStr);

    int removeByUserNameLayoutName(@Param("userName") String userName, @Param("layoutName") String layoutName);
}
