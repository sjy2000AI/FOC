package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.domain.DiffFormBillItem;
import cn.wilmar.acrc.domain.vo.DiffFormOtherBillItemVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author xinpu
 * @description 针对表【diff_form_bill_item(票折流程费用行项目表)】的数据库操作Service
 * @createDate 2024-12-11 08:28:41
 */
public interface IDiffFormBillItemService extends IService<DiffFormBillItem> {

    /**
     * 获取其他票折流程的费用行项目
     *
     * @param filter 查询条件
     * @return 票折流程费用行项目
     */
    List<DiffFormBillItem> getOtherItemList(DiffFormOtherBillItemVO filter);

    /**
     * @MethodName: getRelateReturnItemList
     * @Description: 查询关联返还信息
     * @Author: yangmingrui
     * @Date: 2025/9/1 10:40
     * @param: filter
     * @return: java.util.List<cn.wilmar.acrc.domain.DiffFormBillItem>
     */
    List<DiffFormBillItem> getRelateReturnItemList(boolean isNeg, CommCcpHead filter);

}
