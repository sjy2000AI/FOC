package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.StacEmailPayDetail;
import cn.wilmar.acrc.domain.StacFormPayDetail;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author guofeng5
* @description 针对表【stac_form_pay_detail(单据的付款明细信息)】的数据库操作Mapper
* @createDate 2024-02-01 16:47:58
* @Entity cn.wilmar.acrc.domain.StacFormPayDetail
*/
public interface StacFormPayDetailMapper extends BaseMapper<StacFormPayDetail> {

    /**
     * 更新应收明细行项目凭证信息
     * @param payDetailList
     * @return
     */
    int updateBatchVoucher(List<StacFormPayDetail> payDetailList);

    /**
     * @MethodName: queryEmailPayDetail
     * @Description: 查询邮件发送付款明细
     * @Author: yangmingrui
     * @Date: 2024/11/18 22:12
     * @param: vkorg
     * @param: bu
     * @param: kunnr
     * @return: java.util.List<cn.wilmar.acrc.domain.StacEmailPayDetail>
     */
    List<StacEmailPayDetail> queryEmailPayDetail(
            @Param("vkorg") String vkorg, @Param("bu") String bu, @Param("kunnr") String kunnr);

}




