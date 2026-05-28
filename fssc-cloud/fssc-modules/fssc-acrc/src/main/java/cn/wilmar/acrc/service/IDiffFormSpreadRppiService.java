package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.DiffFormSpreadRppi;
import cn.wilmar.diff.api.domain.MdmKmisPs;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;

import java.util.List;
import java.util.Map;

/**
 * @author xinpu
 * @description 针对表【diff_form_spread_rppi(价差价策单信息)】的数据库操作Service
 * @createDate 2024-01-22 17:20:15
 */
public interface IDiffFormSpreadRppiService extends IService<DiffFormSpreadRppi> {
    /**
     * @Description 根据业务单号查询已关联的价策数据
     * @param businessId 业务单号
     * @param filters 过滤参数
     * @return java.util.List<cn.wilmar.diff.domain.DiffFormSpreadProc>
     * @Author xinpu
     * @Date 2024-03-04 11:24
     */
    List<DiffFormSpreadRppi> searchByBusinessId(String businessId, Map<String, MultiVauleFilterVo> filters);
    /**
     * @Description 批量保存或更新价策数据
     * @param data 价策数据
     * @return boolean
     * @Author xinpu
     * @Date 2024-03-04 11:24
     */
    boolean saveAndUpdateRppiData(List<DiffFormSpreadRppi> data);

    /**
     * @Description 新增关联价策，根据价策单+物料编码判断是否存在，存在忽略，不存在新增
     * @param data 待新增价策数据
     * @return boolean
     * @Author xinpu
     * @Date 2024-03-17 15:58
     */
    boolean addIgnoreRppiData(String businessId, List<MdmKmisPs> data);

}
