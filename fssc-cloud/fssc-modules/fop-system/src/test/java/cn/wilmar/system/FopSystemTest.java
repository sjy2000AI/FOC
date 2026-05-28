package cn.wilmar.system;

import cn.wilmar.system.controller.SysOperlogController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.domain.SysOperLog;
import com.ruoyi.system.api.domain.vo.StartTimeOperLogVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.junit.jupiter.api.Test;

import java.util.List;

/**
 * @author kongjie
 * @version 1.0
 * @description:
 * @date 2024/8/20 14:32
 */
@SpringBootTest
public class FopSystemTest {

    @Autowired
    private SysOperlogController sysOperlogController;

    @Test
    public void test01(){
        String rawPathStr = "$酒店住宿水单_customerNameOne,$酒店住宿水单_customerNameTwo";
        for (String s : rawPathStr.split(",")) {
        }


    }
}
