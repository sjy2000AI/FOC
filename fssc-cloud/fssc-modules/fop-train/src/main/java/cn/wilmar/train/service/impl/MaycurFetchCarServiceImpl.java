package cn.wilmar.train.service.impl;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.wilmar.train.domain.MaycurCarOrder;
import cn.wilmar.train.domain.MaycurRecord;
import cn.wilmar.train.mapper.MaycurFetchCarMapper;
import cn.wilmar.train.mapper.MaycurRecordMapper;
import cn.wilmar.train.service.MaycurFetchCarService;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;


@Service
@DS("maycur")

public class MaycurFetchCarServiceImpl extends ServiceImpl<MaycurFetchCarMapper, MaycurCarOrder> implements MaycurFetchCarService
{
    @Autowired
    private MaycurFetchCarMapper maycurFetchCarMapper;

    @Resource
    MaycurRecordMapper maycurRecordMapper;

    @Override
    public void getDataNew(int startIndex, int endIndex, String appCodes, String startTime, String endTime) {
        Date date = new Date();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String oldWayFormatted = sdf.format(date);
        String maycurOrderCarUrl = "https://hub.maycur.com/api/openapi/order/car/list";
        String source = "MAYCUR-NG";
        String dateType = "UPDATE";
        int pageSize = endIndex;
        ExecutorService executorService = Executors.newFixedThreadPool(10); // 使用10个线程
        List<Future<List<MaycurCarOrder>>> futures = new ArrayList<>();
        List<MaycurCarOrder> allOrders = null;
        AtomicInteger lastTotal = new AtomicInteger();
        try {
            // 获取总数据量 total
            Map<String, String> authMap = maycurAuth();
            String entCode = authMap.get("entCode");
            String tokenId = authMap.get("tokenId");

            Map<String, String> header = new HashMap<>();
            header.put("entCode", entCode);
            header.put("tokenId", tokenId);
            header.put("Content-Type", "application/json");

            String[] split = appCodes.split(",");
            JSONObject requestBody = new JSONObject();
            requestBody.put("source", source);
            requestBody.put("pageNo", startIndex);
            requestBody.put("pageSize", pageSize);
            requestBody.put("appCodes", split);
            requestBody.put("dateType", dateType);
            if (!ObjectUtils.isEmpty(startTime)) {
                requestBody.put("startTime", startTime);
            }
            if (!ObjectUtils.isEmpty(endTime)) {
                requestBody.put("endTime", endTime);
            }

            // 发起一次请求获取 total
            HttpResponse response = HttpRequest.post(maycurOrderCarUrl)
                    .headerMap(header, false)
                    .body(requestBody.toJSONString())
                    .timeout(10 * 1000)
                    .execute();
            String body = response.body();
            JSONObject jsonObject = JSONObject.parseObject(body);
            JSONObject data = jsonObject.getJSONObject("data");

            int total = data.getInteger("total"); // 获取总条数
            int totalPages = (total + pageSize - 1) / pageSize; // 计算总页数

            // 将每个分页请求提交给线程池
            for (int pageNo = startIndex; pageNo <= totalPages; pageNo++) {
                int finalPageNo = pageNo;
                Future<List<MaycurCarOrder>> future = executorService.submit(() -> {
                    try {
                        // 构造请求体
                        JSONObject pageRequestBody = new JSONObject();
                        pageRequestBody.put("source", source);
                        pageRequestBody.put("pageNo", finalPageNo);
                        pageRequestBody.put("pageSize", pageSize);
                        pageRequestBody.put("appCodes", split);
                        pageRequestBody.put("dateType", dateType);
                        if (!ObjectUtils.isEmpty(startTime)) {
                            pageRequestBody.put("startTime", startTime);
                        }
                        if (!ObjectUtils.isEmpty(endTime)) {
                            pageRequestBody.put("endTime", endTime);
                        }

                        // 发起请求
                        HttpResponse pageResponse = HttpRequest.post(maycurOrderCarUrl)
                                .headerMap(header, false)
                                .body(pageRequestBody.toJSONString())
                                .timeout(10 * 1000)
                                .execute();
                        String pageBody = pageResponse.body();
                        JSONObject pageJsonObject = JSONObject.parseObject(pageBody);
                        JSONObject pageData = pageJsonObject.getJSONObject("data");
                        boolean hasNextPage = pageData.getBoolean("hasNextPage");
                        if (Objects.nonNull(hasNextPage) && !hasNextPage) {
                            // 此时是最后一页
                            lastTotal.set(pageData.getInteger("total")); // 获取总条数
                        }
                        if (pageData != null) {
                            JSONArray records = pageData.getJSONArray("records");
                            String recordsString = records.toString();
                            return JSONObject.parseArray(recordsString, MaycurCarOrder.class);
                        }
                    } catch (Exception e) {
                        log.error("分页请求异常，pageNo：" + finalPageNo, e);
                    }
                    return new ArrayList<>(); // 返回空列表表示失败
                });
                futures.add(future);
            }

            // 等待所有任务完成并合并结果
            allOrders = new ArrayList<>();
            for (Future<List<MaycurCarOrder>> future : futures) {
                try {
                    allOrders.addAll(future.get()); // 合并每个线程返回的数据
                } catch (InterruptedException | ExecutionException e) {
                    log.error("合并结果时异常", e);
                }
            }

            // 输出结果
            List<String> operationIds = allOrders.stream()
                    .map(MaycurCarOrder::getOperationId)
                    .collect(Collectors.toList());

            // 查询所有操作ID对应的订单数据
            if (CollectionUtils.isEmpty(operationIds)) {
                // 健壮性判断
                return;
            }
            List<MaycurCarOrder> origins = maycurFetchCarMapper.listByQueryCars(operationIds);
            Map<String, MaycurCarOrder> orderMap = origins.stream()
                    .collect(Collectors.toMap(MaycurCarOrder::getOperationId, s -> s));


            List<MaycurCarOrder> toUpdateList = new ArrayList<>();
            List<MaycurCarOrder> toSaveList = new ArrayList<>();

            for (MaycurCarOrder maycurCarOrder : allOrders) {
                try {
                    String operationId = maycurCarOrder.getOperationId();
                    if (orderMap.containsKey(operationId)) {
                        MaycurCarOrder existingOrder = orderMap.get(operationId);
                        Integer originId = existingOrder.getId();
                        BeanUtils.copyProperties(maycurCarOrder, existingOrder);
                        existingOrder.setId(originId);
                        existingOrder.setUpdatedTime(LocalDateTime.now().format(formatter));
                        toUpdateList.add(existingOrder); // 收集需要更新的订单
                    } else {
                        maycurCarOrder.setCreatedTime(LocalDateTime.now().format(formatter));
                        String operationId1 = maycurCarOrder.getOperationId();
                        //判断是否重复
                        boolean match = toSaveList.stream().anyMatch(item -> {
                            boolean equals = item.getOperationId().equals(operationId1);
                            if (equals) {
                                log.error("重复数据："+item);
                            }
                            return equals;
                        });
                        if (!match) {
                            toSaveList.add(maycurCarOrder); // 收集需要插入的订单
                        }
                    }
                } catch (Exception e) {
                    log.error("处理数据异常", e);
                }
            }

            // 批量更新和批量插入
            if (!toSaveList.isEmpty()) {
                saveBatch(toSaveList);// 批量插入
            }
            if (!toUpdateList.isEmpty()) {
                updateBatchById(toUpdateList);  // 批量更新
            }


        } catch (Exception e) {
            log.error("获取数据异常", e);
        } finally {
            maycurRecordMapper.insert(
                    MaycurRecord
                            .builder()
                            .appcodes(appCodes)
                            .type("打车取数")
                            .startTime(startTime)
                            .total(String.valueOf(allOrders.size()))
                            .totalFinal(String.valueOf(lastTotal.get()))
                            .endTime(endTime)
                            .createTime(oldWayFormatted)
                            .createBy(FopSecurityUtils.getLoginUser().getSysUser().getNickName())
                            .build()
            );
            executorService.shutdown(); // 关闭线程池
        }
    }


    public Map<String, String> maycurAuth() throws Exception {
        String clientCode = "AP44CKJZVBEG5F";
        String clientKey = "JFfd5WsAUq8UAcFvl27oJvJRHYFKQTdL";
        String maycurAuthUrl = "https://hub.maycur.com/api/openapi/auth/login";
        // 如果有需要的话，设置请求头
        // 设置 POST 请求体，这里以 JSON 为例
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("clientCode", clientCode);
        jsonObject.put("timestamp", System.currentTimeMillis());
        String timestamp = Long.toString(System.currentTimeMillis());
        jsonObject.put("signature", DigestUtils.sha256Hex((clientKey + ":" + clientCode + ":" + timestamp).getBytes()));
        HttpResponse response = HttpRequest.post(maycurAuthUrl)
                .body(String.valueOf(jsonObject))
                .timeout(60 * 1000)
                .execute();
        JSONObject resultObject = JSONObject.parseObject(response.body());
        String resEntCode = null;
        String resTokenId = null;
        if ("ACK".equals(resultObject.getString("code"))) {
            resEntCode = resultObject.getJSONObject("data").getString("entCode");
            resTokenId = resultObject.getJSONObject("data").getString("tokenId");
        }
        Map<String, String> resMap = new HashMap<>();
        resMap.put("entCode", resEntCode);
        resMap.put("tokenId", resTokenId);
        return resMap;
    }

}
