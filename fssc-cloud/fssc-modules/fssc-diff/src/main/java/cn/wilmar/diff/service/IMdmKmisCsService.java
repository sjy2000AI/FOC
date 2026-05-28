package cn.wilmar.diff.service;

import cn.wilmar.diff.api.domain.MdmKmisCs;
import cn.wilmar.diff.domain.vo.KmisCustomerSerialVo;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @author xinpu
 * @description 针对表【mdm_kmis_cs(kmis厂编主数据表)】的数据库操作Service
 * @createDate 2024-03-08 15:14:02
 */
public interface IMdmKmisCsService extends IService<MdmKmisCs> {
    /**
     * @Description 保存厂编数据
     * @param data 厂编数据
     * @return boolean
     * @Author xinpu
     * @Date 2024-03-12 1:36
     */
    void saveAndUpdateCsData(KmisCustomerSerialVo data, String transId);

    /**
     * @Description 接收厂编数据
     * @param data 厂编数据
     * @Author xinpu
     * @Date 2024-03-12 1:36
     */
    void receiveData(KmisCustomerSerialVo data);
}
