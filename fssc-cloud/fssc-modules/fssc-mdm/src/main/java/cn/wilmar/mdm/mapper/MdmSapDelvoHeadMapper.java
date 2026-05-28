package cn.wilmar.mdm.mapper;

import cn.wilmar.acrc.api.domain.AcctFilterVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmSapDelvoHead;
import com.ruoyi.system.api.domain.MdmSapDelvoItem;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_delvo_head(提单抬头ZSGSD001)】的数据库操作Mapper
 * @createDate 2024-01-31 17:35:19
 * @Entity com.ruoyi.system.api.domain.MdmSapDelvoHeadVO
 */
public interface MdmSapDelvoHeadMapper extends BaseMapper<MdmSapDelvoHead> {

    int saveOrUpdate(List<MdmSapDelvoHead> list);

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

    /**
     * @MethodName: queryAcctDelvo
     * @Description: 查询待对账提单及销售订单信息
     * @Author: yangmingrui
     * @Date: 2024/7/30 21:36
     * @param: filter 查询条件
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapDelvoItem>
     */
    List<MdmSapDelvoItem> queryAcctDelvo(AcctFilterVO filter);

    List<MdmSapDelvoItem> getAcctDelvoMatnr(AcctFilterVO filter);

}




