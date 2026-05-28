package cn.wilmar.train.mapper;

import java.util.List;
import cn.wilmar.train.domain.MaycurRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 每刻日志Mapper接口
 * 
 * @author shijunyi
 * @date 2024-12-11
 */
public interface MaycurRecordMapper extends BaseMapper<MaycurRecord>
{
    /**
     * 查询每刻日志
     * 
     * @param id 每刻日志主键
     * @return 每刻日志
     */
    public MaycurRecord selectMaycurRecordById(Long id);

    /**
     * 查询每刻日志列表
     * 
     * @param maycurRecord 每刻日志
     * @return 每刻日志集合
     */
    public List<MaycurRecord> selectMaycurRecordList(MaycurRecord maycurRecord);

    /**
     * 新增每刻日志
     * 
     * @param maycurRecord 每刻日志
     * @return 结果
     */
    public int insertMaycurRecord(MaycurRecord maycurRecord);

    /**
     * 修改每刻日志
     * 
     * @param maycurRecord 每刻日志
     * @return 结果
     */
    public int updateMaycurRecord(MaycurRecord maycurRecord);

    /**
     * 删除每刻日志
     * 
     * @param id 每刻日志主键
     * @return 结果
     */
    public int deleteMaycurRecordById(Long id);

    /**
     * 批量删除每刻日志
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteMaycurRecordByIds(Long[] ids);
}
