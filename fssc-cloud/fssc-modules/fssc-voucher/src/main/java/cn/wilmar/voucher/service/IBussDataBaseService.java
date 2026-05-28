package cn.wilmar.voucher.service;

import cn.wilmar.voucher.domain.BussDataBase;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * 业务数据基本信息Service
 */
public interface IBussDataBaseService extends IService<BussDataBase> {
    /**
     * 接收业务数据
     *
     * @param bussDataBase 数据
     * @return 接收结果
     */
    Boolean receive(BussDataBase bussDataBase);

    /**
     * 业务数据json转换为map
     *
     * @param content json数据
     * @return 接收结果
     */
    Map<String, Object> covertToMap(String content);

    /**
     * 根据业务单号查询业务数据
     *
     * @param businessId 业务单号
     * @return BussDataBase
     */
    List<BussDataBase> getByBusinessId(String businessId);

    /**
     * 根据业务系统唯一标识查询业务数据
     *
     * @param uuid 业务系统唯一标识
     * @return BussDataBase
     */
    BussDataBase getByUuid(String uuid);
}
