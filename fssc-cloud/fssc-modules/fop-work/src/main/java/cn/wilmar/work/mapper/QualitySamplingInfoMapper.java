package cn.wilmar.work.mapper;

import java.util.List;
import java.util.Map;

import cn.wilmar.work.domain.QualitySamplingFlaw;
import cn.wilmar.work.domain.QualitySamplingInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * 质量抽检子表Mapper接口
 * 
 * @author lujunda
 * @date 2026-01-05
 */
public interface QualitySamplingInfoMapper extends BaseMapper<QualitySamplingInfo>
{
    /**
     * 查询质量抽检子表
     * 
     * @param id 质量抽检子表主键
     * @return 质量抽检子表
     */
    public QualitySamplingInfo selectQualitySamplingInfoById(String id);

    /**
     * 查询质量抽检子表列表
     * 
     * @param qualitySamplingInfo 质量抽检子表
     * @return 质量抽检子表集合
     */
    public List<QualitySamplingInfo> selectQualitySamplingInfoList(QualitySamplingInfo qualitySamplingInfo);

    /**
     * 新增质量抽检子表
     * 
     * @param qualitySamplingInfo 质量抽检子表
     * @return 结果
     */
    public int insertQualitySamplingInfo(QualitySamplingInfo qualitySamplingInfo);

    /**
     * 修改质量抽检子表
     * 
     * @param qualitySamplingInfo 质量抽检子表
     * @return 结果
     */
    public int updateQualitySamplingInfo(QualitySamplingInfo qualitySamplingInfo);

    /**
     * 删除质量抽检子表
     * 
     * @param id 质量抽检子表主键
     * @return 结果
     */
    public int deleteQualitySamplingInfoById(String id);

    /**
     * 批量删除质量抽检子表
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteQualitySamplingInfoByIds(String[] ids);

    /**
     * 调用存储过程获取瑕疵责任节点列表
     *
     * @param documentNumber 单据号
     * @param flawPushTimes 瑕疵推送轮次
     * @return String 节点列表字符串
     */
    String getDocumentXCNodeList(@Param("documentNumber")String documentNumber,@Param("flawPushTimes")String flawPushTimes);

    /**
     * 调用存储过程生成瑕疵（执行问题专用）
     *
     * @param flag 标志位
     * @param documentNumber 单据号
     * @param userName 用户名
     * @param xcNodeDesc 瑕疵责任节点描述
     * @param flawPushTimes 瑕疵推送轮次
     * @param isQualityAccident 是否质量事故
     * @param involvedAmount 涉及金额
     * @param costClass 费用小类
     * @param checkPoint 校验点
     * @param issueType 问题类型
     * @param issueDesc 问题描述
     * @param param1 参数1
     * @param param2 参数2
     * @param param3 参数3
     * @param samplingTaskNo 抽检任务单号
     * @return String 存储过程执行结果
     */
    Map<String, Object> generateFlaw(
            @Param("flag") String flag,
            @Param("documentNumber") String documentNumber,
            @Param("userName") String userName,
            @Param("xcNodeDesc") String xcNodeDesc,
            @Param("flawPushTimes") String flawPushTimes,
            @Param("isQualityAccident") String isQualityAccident,
            @Param("involvedAmount") String involvedAmount,
            @Param("costClass") String costClass,
            @Param("checkPoint") String checkPoint,
            @Param("issueType") String issueType,
            @Param("issueDesc") String issueDesc,
            @Param("param1") String param1,
            @Param("param2") String param2,
            @Param("param3") String param3,
            @Param("samplingTaskNo") String samplingTaskNo
    );
}
