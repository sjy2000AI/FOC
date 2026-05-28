package cn.wilmar.mdm.mapper;

import cn.wilmar.mdm.domain.MdmVendorBase;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MdmVendorBaseMapper extends BaseMapper<MdmVendorBase> {
    /**
     * 批量保存或更新
     *
     * @param mdmVendorBaseList 供应商数据
     * @return 保存结果
     */
    boolean batchSaveOrUpdate(List<MdmVendorBase> mdmVendorBaseList);
}
