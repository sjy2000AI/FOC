package cn.wilmar.mdm.service;

import cn.wilmar.mdm.api.domain.vo.MdmMaterialBigClassVo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmMaterialBigClass;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_material_big_class(物料大类)】的数据库操作Service
 * @createDate 2024-05-11 14:51:37
 */
public interface IMdmMaterialBigClassService extends IService<MdmMaterialBigClass> {

    /**
     * 批量插入或更新物料大类
     *
     * @param list 要保存或更新的数据
     * @return: int
     * @author: zhanliangliang
     * @time: 2024/5/13 10:08
     */
    boolean saveOrUpdate(List<MdmMaterialBigClass> list);

    /**
     * 查询所有物料大类
     *
     * @param
     * @return: java.util.List<com.ruoyi.system.domain.MdmMaterialBigClass>
     * @author: zhanliangliang
     * @time: 2024/5/13 10:16
     */
    List<MdmMaterialBigClass> listAll();

    /**
     * @Description 查询物料大类（含中类关系）数据
     * @param bigClassCode 物料大类编码，可为null
     * @return java.util.List<cn.wilmar.mdm.api.domain.vo.MdmMaterialBigClassVo>
     */
    List<MdmMaterialBigClassVo> getMaterialBigClass(String bigClassCode);
}
