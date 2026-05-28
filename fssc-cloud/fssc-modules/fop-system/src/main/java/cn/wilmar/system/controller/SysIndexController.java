package cn.wilmar.system.controller;

import cn.wilmar.system.domain.CardNum;
import cn.wilmar.system.domain.SysMenu;
import cn.wilmar.system.service.ISysIndexService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/index")
public class SysIndexController {
    @Autowired
    private ISysIndexService indexService;

    /**
     *  请求天气
     * @author KongJie
     */
//    @GetMapping("/weather")
//    public R<Map<String,Object>> getWeather(){
//        //请求头
//        Map<String,String> header = new HashMap<>();
//        header.put("Connection", "keep-alive");
//        header.put("Content-Type", "application/json");
//        header.put("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/115.0.0.0 Safari/537.36 Edg/115.0.1901.188");
//        header.put("Accept", "application/json, text/plain, */*");
//        header.put("Accept-Encoding", "gzip, deflate");
//        //请求url
//        String url = "https://restapi.amap.com/v3/weather/weatherInfo";
//        //请求参数
//        String param = "key=59331aa01ae37fe808fc499179537855&city=320211";
//        return R.ok(DownloadUtil.doGet(url,param,header,null));
//    }

    /**
     * 快捷菜单个性化处理（持久化）
     * @author KongJie
     */
    @PostMapping("/fast")
    public AjaxResult commitFast(@RequestBody List<SysMenu> menuList){
        try{
            String username = FopSecurityUtils.getUsername();
            int i = indexService.commitFast(username, menuList);
            return AjaxResult.success("快捷菜单设置成功");
        }catch(Exception e){
            return AjaxResult.error("快捷菜单设置失败");
        }
    }

    /**
     * 获取用户对应的快捷菜单
     * @author KongJie
     */
    @GetMapping("/fast")
    public AjaxResult getFast(){
        try{
            String username = FopSecurityUtils.getUsername();
            List<SysMenu> fastList = indexService.getFast(username);
            return AjaxResult.success(fastList);
        }catch(Exception e){
            return AjaxResult.error("快捷菜单获取失败!");
        }
    }

    /**
     * 首页数量统计
     * @author kongjie
     */
    @GetMapping("/cardNum")
    public AjaxResult getCardNum(){
        String username = FopSecurityUtils.getUsername();
        CardNum cardNum = indexService.getCardNum(username);
        return AjaxResult.success(cardNum);
    }
}
