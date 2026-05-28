package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.domain.DiffFormBillItem;
import cn.wilmar.acrc.domain.vo.DiffFormOtherBillItemVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * @author xinpu
 * @description 针对表【diff_form_bill_item(票折流程费用行项目表)】的数据库操作Mapper
 * @createDate 2024-12-12 14:25:08
 * @Entity cn.wilmar.acrc.domain.DiffFormBillItem
 */
public interface DiffFormBillItemMapper extends BaseMapper<DiffFormBillItem> {

    List<DiffFormBillItem> getOtherItemList(DiffFormOtherBillItemVO filter);

    List<DiffFormBillItem> getRelateReturnItemList(CommCcpHead filter);
}




