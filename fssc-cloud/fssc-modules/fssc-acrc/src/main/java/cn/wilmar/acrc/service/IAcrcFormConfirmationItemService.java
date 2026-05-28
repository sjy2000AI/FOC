package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.AcrcFormConfirmationItem;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;

import java.util.List;
import java.util.Map;

/**
* @author yangmingrui
* @description 针对表【acrc_form_confirmation_item(询证函行项目信息)】的数据库操作Service
* @createDate 2025-04-08 17:32:13
*/
public interface IAcrcFormConfirmationItemService extends IService<AcrcFormConfirmationItem> {

    /**
     * @MethodName: searchDataByBusinessId
     * @Description: 根据业务单号查询单据
     * @Author: yangmingrui
     * @Date: 2025/4/8 20:59
     * @param: businessId 单据号
     * @param: filters 过滤条件
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormConfirmationItem>
     */
    List<AcrcFormConfirmationItem> searchDataByBusinessId(String businessId, Map<String, MultiVauleFilterVo> filters);

}
