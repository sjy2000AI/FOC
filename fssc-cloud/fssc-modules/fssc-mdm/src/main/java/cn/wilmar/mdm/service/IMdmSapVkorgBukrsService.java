package cn.wilmar.mdm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmSapVkorgBukrs;

import java.util.List;

/**
 * @author guofeng5
 * @description 针对表【mdm_sap_vkorg_bukrs(销售组织与公司代码关系)】的数据库操作Service
 * @createDate 2024-03-12 13:42:20
 */
public interface IMdmSapVkorgBukrsService extends IService<MdmSapVkorgBukrs> {

    void saveBatch(List<MdmSapVkorgBukrs> list);

    List<MdmSapVkorgBukrs> listAll();

}
