package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.api.domain.AcrcFormItemProcess;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【acrc_form_item_process(对账平台-行项目流程信息)】的数据库操作Mapper
 * @createDate 2023-12-29 13:08:50
 * @Entity cn.wilmar.acrc.domain.AcrcFormItemProcess
 */
public interface AcrcFormItemProcessMapper extends BaseMapper<AcrcFormItemProcess> {

    /**
     * @MethodName: coverItemProcData
     * @Description: 覆盖数据
     * @Author: yangmingrui
     * @Date: 2024/8/15 15:20
     * @param: list
     * @return: int
     */
    int coverItemProcData(List<AcrcFormItemProcess> list);

}




