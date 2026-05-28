package cn.wilmar.mdm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmSapDelvoHead;
import com.ruoyi.system.api.domain.MdmSapDelvoItemTxt;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_delvo_item_txt(提单项目文本ZSGSD006)】的数据库操作Mapper
 * @createDate 2024-01-31 17:35:19
 * @Entity com.ruoyi.system.api.domain.MdmSapDelvoItemTxt
 */
public interface MdmSapDelvoItemTxtMapper extends BaseMapper<MdmSapDelvoItemTxt> {

    int saveOrUpdate(List<MdmSapDelvoItemTxt> list);

    /**
     * @MethodName: updateDelFlag
     * @Description: 更新删除标记
     * @Author: yangmingrui
     * @Date: 2024/6/11 12:56
     * @param: delFlag
     * @param: list
     * @return: int
     */
    int updateDelFlag(@Param("delFlag") int delFlag, @Param("list") List<MdmSapDelvoHead> list);

}




