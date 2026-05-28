package cn.wilmar.mdm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmSapBelongSystem;

import java.util.List;

/**
 * @author guofeng5
 * @description 针对表【mdm_sap_belong_system(所属系统主数据表)】的数据库操作Service
 * @createDate 2024-04-08 14:33:42
 */
public interface IMdmSapBelongSystemService extends IService<MdmSapBelongSystem> {

    /**
     * 批量保存数据
     *
     * @param: list
     * @return:
     */
    void saveBatch(List<MdmSapBelongSystem> list);

    /**
     * 从缓存加载系统主数据
     *
     * @return:
     */
    List<MdmSapBelongSystem> listAll();
}
