package cn.wilmar.work.mapper;

import cn.wilmar.work.domain.EpmpendingEpmInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 任务池派单Mapper接口
 * 
 * @author kongjie
 * @date 2023-12-26
 */
public interface EpmpendingEpmFileMapper extends BaseMapper<EpmpendingEpmInfo>
{

    List<EpmpendingEpmInfo> getFiles(@Param("documentNumber")String documentNumber, @Param("pushTimes")Integer pushTimes);

    int checkName(@Param("documentNumber")String documentNumber,@Param("pushTimes") Integer pushTimes);
}
