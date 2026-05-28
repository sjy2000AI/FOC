package cn.wilmar.mdm.mapper;

import cn.wilmar.mdm.api.domain.MdmSapAccountItem;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

public interface MdmSapAccountItemMapper extends BaseMapper<MdmSapAccountItem> {
    boolean saveOrUpdate(List<MdmSapAccountItem> mdmSapAccountItemList);
}
