package cn.wilmar.train.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ruoyi.common.core.utils.http.HttpMuleUtil;
import cn.wilmar.train.domain.EmLeave;
import cn.wilmar.train.service.ApiService;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/apis")
public class ApiController {

    @Autowired
    private ApiService apiService;


    /**
     * 请休假信息获取
     *
     * @author shijunyi
     */
    @GetMapping("getData")
    public void getData(String startdate, String createdate) {
        new Thread(() -> {
            int pageSize = 200;
            int pageIndex = 1;
            boolean isSize = true;
            String workflowId = "100003460000007571";
            while (isSize) {
                String muleUrl = "https://esbapi.wilmar.cn/v1/oa-api/workflow/request/table";
                Map<String, String> header = new HashMap<>();
                header.put("SOURCE_SYS_ID", "FOC");
                header.put("TARGET_SYS_ID", "OA");
                String data = String.format(
                        "workflowid=%s&orderBy=order by id desc&createdate=%s&startdate=%s&pageSize=%d&pageIndex=%d&secret=wilmarOA",
                        workflowId, createdate, startdate, pageSize, pageIndex
                );
                String hex = DigestUtils.sha256Hex(data);
                System.out.println(hex);
                Map<String, Object> params = new LinkedHashMap<>();
                params.put("workflowid", workflowId);
                params.put("orderBy", "order by id desc");
                params.put("createdate", createdate);
                params.put("startdate", startdate);
                params.put("pageSize", pageSize + "");
                params.put("pageIndex", pageIndex + "");
                params.put("sign", hex);
                String data1 = HttpMuleUtil.doGet(muleUrl, params, header);
                JSONArray objects = JSON.parseArray(data1);
                for (int i = 0; i < objects.size(); i++) {
                    Object o = objects.get(i);
                    JSONObject jsonObject = JSON.parseObject(o.toString());
                    JSONObject data2 = jsonObject.getJSONObject("data");
                    JSONObject header2 = data2.getJSONObject("header");
                    String jsonString = JSONObject.toJSONString(header2);
                    if ("{}".equals(jsonString)) {
                        isSize=false;
                    }else {
                        EmLeave emLeave = JSONObject.parseObject(jsonString, EmLeave.class);
                        Long id = emLeave.getId();
                        List<EmLeave> list = apiService.lambdaQuery().eq(EmLeave::getId, id).list();
                        if (list.size() > 0) {
                            apiService.updateById(emLeave);
                            continue;
                        }
                        System.out.println(emLeave);
                        apiService.save(emLeave);
                    }
                }
                pageIndex++;
            }

        }).start();

    }

}
