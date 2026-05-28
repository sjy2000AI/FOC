package cn.wilmar.acrc.mapper;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.springframework.stereotype.Component;

import java.util.List;

/**
* @author xinpu
* @description 针对表【comm_ccp_head(ccp流程抬头表)】的数据库操作Mapper
* @createDate 2023-12-26 09:11:18
* @Entity cn.wilmar.acrc.domain.CommCcpHead
*/
@Component
public interface CommCcpHeadMapper extends BaseMapper<CommCcpHead> {

    /**
     * @MethodName: getMergeAcctData
     * @Description: 获取可合并对账量差流程数据
     * @Author: yangmingrui
     * @Date: 2025/5/12 20:48
     * @param: filter
     * @return: java.util.List<cn.wilmar.acrc.api.domain.CommCcpHead>
     */
    List<CommCcpHead> getMergeAcctData(CommCcpHead filter);

}




