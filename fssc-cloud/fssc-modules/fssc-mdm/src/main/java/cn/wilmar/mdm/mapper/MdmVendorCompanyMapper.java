package cn.wilmar.mdm.mapper;

import cn.wilmar.mdm.domain.MdmVendorCompany;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MdmVendorCompanyMapper extends BaseMapper<MdmVendorCompany> {
    /**
     * 批量保存或更新
     *
     * @param list 数据
     * @return 保存结果
     */
    boolean batchSaveOrUpdate(List<MdmVendorCompany> list);
}
