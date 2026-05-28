package cn.wilmar.mdm.service.impl;

import cn.hutool.core.collection.ListUtil;
import cn.wilmar.mdm.mapper.MdmSapDelvoHeadTxtDetailMapper;
import cn.wilmar.mdm.service.IMdmSapDelvoHeadTxtDetailService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSapDelvoHead;
import com.ruoyi.system.api.domain.MdmSapDelvoHeadTxtDetail;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_delvo_head_txt_detail(提单抬头文本明细ZSGSD003)】的数据库操作Service实现
 * @createDate 2024-01-31 17:35:19
 */
@Service
public class MdmSapDelvoHeadTxtDetailServiceImpl extends ServiceImpl<MdmSapDelvoHeadTxtDetailMapper, MdmSapDelvoHeadTxtDetail>
        implements IMdmSapDelvoHeadTxtDetailService {

    @Autowired
    MdmSapDelvoHeadTxtDetailMapper sapDelvoHeadTxtDetailMapper;

    @Override
    public int saveOrUpdate(List<MdmSapDelvoHeadTxtDetail> list) {
        return sapDelvoHeadTxtDetailMapper.saveOrUpdate(list);
    }

    @Slave
    @Override
    public List<MdmSapDelvoHeadTxtDetail> getSapDelvoHeadTxtDetail(MdmSapDelvoHeadTxtDetail filter) {
        //提单号
        String vbeln = filter.getVbeln();
        return sapDelvoHeadTxtDetailMapper.selectList(
                new LambdaQueryWrapper<MdmSapDelvoHeadTxtDetail>()
                        .eq(StringUtils.isNotEmpty(vbeln), MdmSapDelvoHeadTxtDetail::getVbeln, vbeln)
        );
    }

    @Slave
    @Override
    public List<MdmSapDelvoHeadTxtDetail> getSapDelvoHeadTxtDetailByVbelnList(List<String> vbelnList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(vbelnList, 1000);
        LambdaQueryWrapper<MdmSapDelvoHeadTxtDetail> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o -> {
            for (List<String> sublist : partitionList) {
                o.or().in(MdmSapDelvoHeadTxtDetail::getVbeln, sublist);
            }
        });
        // 查询结果
        return sapDelvoHeadTxtDetailMapper.selectList(qw);
    }

    @Override
    public int delete(List<String> vbelnList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(vbelnList, 1000);
        LambdaQueryWrapper<MdmSapDelvoHeadTxtDetail> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o -> {
            for (List<String> sublist : partitionList) {
                o.or().in(MdmSapDelvoHeadTxtDetail::getVbeln, sublist);
            }
        });
        // 查询结果
        return sapDelvoHeadTxtDetailMapper.delete(qw);
    }

    @Override
    public int updateDelFlag(int delFlag, List<MdmSapDelvoHead> list) {
        return sapDelvoHeadTxtDetailMapper.updateDelFlag(delFlag, list);
    }
}




