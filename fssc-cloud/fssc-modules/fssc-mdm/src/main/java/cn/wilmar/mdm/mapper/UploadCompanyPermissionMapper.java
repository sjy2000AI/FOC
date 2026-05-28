package cn.wilmar.mdm.mapper;

import cn.wilmar.mdm.domain.UploadCompanyPermission;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 利润目标达成上传-用户公司代码权限 Mapper
 */
@Mapper
public interface UploadCompanyPermissionMapper extends BaseMapper<UploadCompanyPermission> {

    /**
     * 按用户ID查询可上传的公司代码列表
     */
    List<String> selectCompanyCodesByUserId(@Param("userId") String userId);
}
