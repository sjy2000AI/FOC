package cn.wilmar.train.controller;

import cn.wilmar.train.service.EmNonShanghaiService;
import cn.wilmar.train.util.TimeUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.utils.http.HttpMuleUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import cn.wilmar.train.domain.EmNonShangHaiDetailTime;
import cn.wilmar.train.domain.EmNonShangHaiTime;
import cn.wilmar.train.service.EmNonShanghaiDetailService;
import io.swagger.annotations.ApiOperation;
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
@RequestMapping("/non")
public class EmNonShanghaiController extends BaseController {


    @Autowired
    private EmNonShanghaiService emNonShanghaiService;

    @Autowired
    private EmNonShanghaiDetailService emNonShanghaiDetailService;
    @ApiOperation("查询列表")
    @RequiresPermissions("train:non:list")
    @GetMapping("/list")
    public TableDataInfo list(EmNonShangHaiTime emNonShangHaiTime)
    {
        startPage();
        List<EmNonShangHaiTime> list = emNonShanghaiService.selectEmLeaveList(emNonShangHaiTime);
        return getDataTable(list);
    }
    @ApiOperation("查询子列表")
    @RequiresPermissions("train:non:listSun")
    @GetMapping("/listSun")
    public TableDataInfo listSun(EmNonShangHaiDetailTime emNonShangHaiDetailTime)
    {
        startPage();
        List<EmNonShangHaiDetailTime> list = emNonShanghaiService.listSun(emNonShangHaiDetailTime);
        return getDataTable(list);
    }
    /**
     * 非作业时间信息获取接口
     *
     * @author shijunyi
     */
    @GetMapping("getShanghai")
    public void getShanghai(String startdate, String createdate) {
        new Thread(() -> {
            int pageSize = 200;
            int pageIndex = 1;
            boolean isSzie = true;
            String workflowId = "100003460000007591";
            while (isSzie) {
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
                    System.out.println("解析：" + jsonObject);
                    JSONObject data2 = jsonObject.getJSONObject("data");
                    JSONObject header2 = data2.getJSONObject("header");
                    String jsonString = JSONObject.toJSONString(header2);
                    if ("{}".equals(jsonString)) {
                        isSzie = false;
                    }else {
                        JSONObject detail = data2.getJSONObject("detail");
                        JSONArray detail1 = detail.getJSONArray("formtable_main_6078_dt1");
                        EmNonShangHaiTime emNonShangHaiTime = JSONObject.parseObject(jsonString, EmNonShangHaiTime.class);
                        String jsonString1 = JSON.toJSONString(detail1);
                        List<EmNonShangHaiDetailTime> emNonShangHaiDetailTimes = JSONObject.parseArray(jsonString1, EmNonShangHaiDetailTime.class);
                        String id = emNonShangHaiTime.getId();
                        List<EmNonShangHaiTime> list = emNonShanghaiService.lambdaQuery().eq(EmNonShangHaiTime::getId, id).list();
                        if (list.size() > 0) {
                            emNonShanghaiService.updateById(emNonShangHaiTime);
                            LambdaQueryWrapper<EmNonShangHaiDetailTime> wrapper = new LambdaQueryWrapper<>();
                            wrapper.eq(EmNonShangHaiDetailTime::getShanghaiId,id);
                            emNonShanghaiDetailService.remove(wrapper);
                            for (EmNonShangHaiDetailTime emNonShangHaiDetailTime : emNonShangHaiDetailTimes) {
                                emNonShangHaiDetailTime.setShanghaiId(emNonShangHaiTime.getId());
                                emNonShangHaiDetailTime.setId(null);
                                emNonShanghaiDetailService.save(emNonShangHaiDetailTime);
                            }
                            continue;
                        }
                        System.out.println(emNonShangHaiTime);
                        emNonShanghaiService.save(emNonShangHaiTime);
                        for (EmNonShangHaiDetailTime emNonShangHaiDetailTime : emNonShangHaiDetailTimes) {
                            emNonShangHaiDetailTime.setId(null);
                            emNonShangHaiDetailTime.setShanghaiId(emNonShangHaiTime.getId());
                            emNonShanghaiDetailService.save(emNonShangHaiDetailTime);
                        }
                    }
                }
                pageIndex++;
            }
        }).start();

    }

    @GetMapping("/getDataShanghai")
    public AjaxResult getDataShanghai()
    {
        String startdate= TimeUtil.getStartTimeForPreviousDay();
        String createdate=TimeUtil.getEndTimeForPreviousDay();
        getShanghai(startdate,createdate);
        return success("获取完成");
    }
}
