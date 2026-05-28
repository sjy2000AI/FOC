package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.DiffCfgMrtlMap;
import cn.wilmar.acrc.domain.dto.CfgMrtlMapTemplateDTO;
import cn.wilmar.acrc.domain.rfc.ReturnMsg;
import cn.wilmar.acrc.domain.vo.MrtlMapFilterVo;
import cn.wilmar.acrc.domain.vo.MrtlMapVo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @Description: 无法匹配流程-物料映射表【diff_cfg_mrtl_map】的数据库操作Service
 * @Author: xinpu
 * @Date: 2024-01-03 08:49
 * @Version: v1.0
 **/
public interface IDiffCfgMrtlMapService extends IService<DiffCfgMrtlMap> {
    /**
     * @Description 处理物料映射数据，转换为保存数据
     * @param data 入参
     * @return java.util.List<cn.wilmar.diff.domain.vo.MrtlMapSaveVo>
     * @Author xinpu
     * @Date 2024-01-22 12:04
     */
    List<DiffCfgMrtlMap> handleMrtlMapData(List<MrtlMapVo> data);

    /**
     * @Description 根据物料映射关系id删除物料映射
     * @param data 物料映射关系id清单
     * @return int
     * @Author xinpu
     * @Date 2024-01-18 4:40
     */
    Integer deleteMrtlMap(List<Integer> data);

    /**
     * @Description 根据销售组织、事业部、客户编码查询物料映射数据
     * @param vkorg 销售组织
     * @param bu 事业部
     * @param kunnr 客户编码
     * @return java.util.List<cn.wilmar.diff.domain.DiffCfgMrtlMap>
     * @Author xinpu
     * @Date 2024-01-11 8:50
     */
    List<DiffCfgMrtlMap> searchMrtlMap(String vkorg, String bu, String kunnr);

    /**
     * @Description 根据销售组织，事业部，客户编码，物料编码查询同组物料的转换系数
     * @param data 询条件：含销售组织，事业部，客户编码，物料编码
     * @return java.util.Map<java.lang.String, java.math.BigDecimal>
     * @Author xinpu
     * @Date 2024-01-18 8:50
     */
    Map<String, BigDecimal> searchMapByMrtl(MrtlMapFilterVo data);

    /**
     * @MethodName: getMrtlMapList
     * @Description: 查询物料映射关系
     * @Author: yangmingrui
     * @Date: 2025/6/25 15:32
     * @param: data
     * @return: java.util.List<cn.wilmar.acrc.domain.DiffCfgMrtlMap>
     */
    List<DiffCfgMrtlMap> getMrtlMapList(MrtlMapFilterVo data);

    /**
     * @MethodName: getListAll
     * @Description: 查询所有物料映射关系
     * @Author: yangmingrui
     * @Date: 2025/6/25 15:56
     * @return: java.util.List<cn.wilmar.acrc.domain.DiffCfgMrtlMap>
     */
    List<DiffCfgMrtlMap> getListAll();

    /**
     * @MethodName: batchUpdateStatus
     * @Description: 批量更新状态
     * @Author: yangmingrui
     * @Date: 2025/6/29 20:36
     * @param: ids
     * @param: status
     */
    void batchUpdateStatus(List<Integer> ids, Integer status);

    /**
     * @MethodName: checkAndUpload
     * @Description: 批量导入物料映射关系
     * @Author: yangmingrui
     * @Date: 2025/6/29 20:36
     * @param: dataList
     * @return: cn.wilmar.acrc.domain.rfc.ReturnMsg
     */
    ReturnMsg checkAndUpload(List<CfgMrtlMapTemplateDTO> dataList);

}
