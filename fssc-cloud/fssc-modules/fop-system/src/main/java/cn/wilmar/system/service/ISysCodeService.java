package cn.wilmar.system.service;

import cn.wilmar.system.domain.SysCode;
import com.baomidou.mybatisplus.extension.service.IService;


/**
 *
 *
 * @author shijunyi
 * @date 2023-10-20
 */
public interface ISysCodeService extends IService<SysCode>
{
    /**
     * 根据流水前缀生成唯一业务单号
     *
     * @param codePrefix 流水前缀
     * @return: java.lang.String
     * @author: shijunyi
     * @time: 2024/3/17 17:03
     */
    String generateBusinessId(String codePrefix, Long initNumber, Long serialNumber) throws Exception;

}
