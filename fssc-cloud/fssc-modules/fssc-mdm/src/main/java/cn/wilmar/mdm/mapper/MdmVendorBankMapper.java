package cn.wilmar.mdm.mapper;

import cn.wilmar.mdm.domain.MdmVendorBank;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MdmVendorBankMapper extends BaseMapper<MdmVendorBank> {
    /**
     * 批量保存或更新
     *
     * @param list 数据
     * @return 保存结果
     */
    boolean batchSaveOrUpdate(List<MdmVendorBank> list);
}
