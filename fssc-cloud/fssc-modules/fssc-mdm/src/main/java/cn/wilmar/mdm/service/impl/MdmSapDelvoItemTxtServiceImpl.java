package cn.wilmar.mdm.service.impl;

import cn.hutool.core.collection.ListUtil;
import cn.wilmar.mdm.mapper.MdmSapDelvoItemTxtMapper;
import cn.wilmar.mdm.service.IMdmSapDelvoItemTxtService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSapDelvoHead;
import com.ruoyi.system.api.domain.MdmSapDelvoItemTxt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_delvo_item_txt(提单项目文本ZSGSD006)】的数据库操作Service实现
 * @createDate 2024-01-31 17:35:19
 */
@Service
public class MdmSapDelvoItemTxtServiceImpl extends ServiceImpl<MdmSapDelvoItemTxtMapper, MdmSapDelvoItemTxt>
        implements IMdmSapDelvoItemTxtService {

    @Autowired
    MdmSapDelvoItemTxtMapper mdmSapDelvoItemTxtMapper;

    @Override
    public int saveOrUpdate(List<MdmSapDelvoItemTxt> list) {
        return mdmSapDelvoItemTxtMapper.saveOrUpdate(list);
    }

    @Slave
    @Override
    public List<MdmSapDelvoItemTxt> getSapDelvoItemTxt(MdmSapDelvoItemTxt filter) {
        //提单号
        String vbeln = filter.getVbeln();
        return mdmSapDelvoItemTxtMapper.selectList(
                new LambdaQueryWrapper<MdmSapDelvoItemTxt>()
                        .eq(StringUtils.isNotEmpty(vbeln), MdmSapDelvoItemTxt::getVbeln, vbeln)
        );
    }

    @Slave
    @Override
    public List<MdmSapDelvoItemTxt> getSapDelvoItemTxtByVbelnList(List<String> vbelnList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(vbelnList, 1000);
        LambdaQueryWrapper<MdmSapDelvoItemTxt> qw = new LambdaQueryWrapper<>();
        qw.eq(MdmSapDelvoItemTxt::getTdid, "ZACL");
        // 传参
        qw.and(o -> {
            for (List<String> sublist : partitionList) {
                o.or().in(MdmSapDelvoItemTxt::getVbeln, sublist);
            }
        });
        // 查询结果
        return mdmSapDelvoItemTxtMapper.selectList(qw);
    }

    @Override
    public int delete(List<String> vbelnList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(vbelnList, 1000);
        LambdaQueryWrapper<MdmSapDelvoItemTxt> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o -> {
            for (List<String> sublist : partitionList) {
                o.or().in(MdmSapDelvoItemTxt::getVbeln, sublist);
            }
        });
        // 查询结果
        return mdmSapDelvoItemTxtMapper.delete(qw);
    }

    @Override
    public int updateDelFlag(int delFlag, List<MdmSapDelvoHead> list) {
        return mdmSapDelvoItemTxtMapper.updateDelFlag(delFlag, list);
    }
}




