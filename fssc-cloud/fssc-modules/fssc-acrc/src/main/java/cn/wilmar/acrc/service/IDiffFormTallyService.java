package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.DiffFormTally;
import cn.wilmar.acrc.domain.vo.TallyVo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.domain.R;

import java.util.List;
import java.util.Map;

/**
 * @Description: 未理货跟进表【diff_form_tally】的数据库操作Service
 * @Author: xinpu
 * @Date: 2024-01-02 17:33
 * @Version: v1.0
 **/
public interface IDiffFormTallyService extends IService<DiffFormTally> {
    /**
     * @Description 生成单据
     * @param data 单据数据
     * @return boolean
     * @Author xinpu
     * @Date 2024-04-07 15:35
     */
    boolean createForm(TallyVo data) throws Exception;

    /**
     * @Description 新增和变更行项目数据（在途单据新增和变更数据用）
     * @param tallyList 新增和更新清单
     * @return int
     * @Author xinpu
     * @Date 2024-04-14 9:40
     */
    boolean saveAndUpdateItem(List<DiffFormTally> tallyList);

    /**
     * @Description 根据业务单号删除表头数据
     * @param businessId 业务单号
     * @return int
     * @Author xinpu
     * @Date 2024-01-03 16:46
     */
    boolean delDataByBusinessId(String businessId);

    /**
     * @Description 更新理货标识
     * @param data 待理货数据
     * @return int 更新结果
     * @Author xinpu
     * @Date 2024-01-21 10:32
     */
    boolean updateTallyMark(List<DiffFormTally> data);

    /**
     * @Description 根据业务单号查询行项目数据
     * @param businessId 业务单号
     * @param  filters 过滤条件
     * @return java.util.List<cn.wilmar.diff.domain.DiffFormTally>
     * @Author xinpu
     * @Date 2024-01-03 16:46
     */
    List<DiffFormTally> searchDataByBusinessId(String businessId, String dataType, Map<String, MultiVauleFilterVo> filters);


    /**
     * @Description 查询未理货数据
     * @param businessId 业务单号
     * @return int
     * @Author xinpu
     * @Date 2024-01-03 16:46
     */
    int searchNotTallyData(String businessId);

    /**
     * @Description 同步理货状态
     * @param businessId 业务单号
     * @return java.util.List<cn.wilmar.diff.domain.DiffFormTally>
     * @Author xinpu
     * @Date 2024-01-03 16:46
     */
    R synchronizeTallyStatus(String businessId);
}
