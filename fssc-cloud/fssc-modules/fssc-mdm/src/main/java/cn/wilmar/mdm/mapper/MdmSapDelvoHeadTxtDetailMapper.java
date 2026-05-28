package cn.wilmar.mdm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmSapDelvoHead;
import com.ruoyi.system.api.domain.MdmSapDelvoHeadTxtDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_delvo_head_txt_detail(提单抬头文本明细ZSGSD003)】的数据库操作Mapper
 * @createDate 2024-01-31 17:35:19
 * @Entity com.ruoyi.system.api.domain.MdmSapDelvoHeadTxtDetail
 */
public interface MdmSapDelvoHeadTxtDetailMapper extends BaseMapper<MdmSapDelvoHeadTxtDetail> {

    int saveOrUpdate(List<MdmSapDelvoHeadTxtDetail> list);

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




