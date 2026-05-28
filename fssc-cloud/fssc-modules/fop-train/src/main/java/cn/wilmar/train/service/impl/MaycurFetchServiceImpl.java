package cn.wilmar.train.service.impl;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.wilmar.train.domain.MaycurFlightOrder;
import cn.wilmar.train.domain.MaycurFlightOrderDetail;
import cn.wilmar.train.domain.MaycurRecord;
import cn.wilmar.train.mapper.MaycurFetchMapper;
import cn.wilmar.train.mapper.MaycurRecordMapper;
import cn.wilmar.train.service.MaycurFetchService;
import cn.wilmar.train.service.MaycurFlightOrderDetailService;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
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
public class MaycurFetchServiceImpl extends ServiceImpl<MaycurFetchMapper, MaycurFlightOrder> implements MaycurFetchService {
    @Autowired
    private MaycurFetchMapper maycurFetchMapper;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;
    @Resource
    MaycurRecordMapper maycurRecordMapper;

    @Autowired
    private MaycurFlightOrderDetailService maycurFlightOrderDetailService;

    @Override
    public void getDataNew(int startIndex, int endIndex, String appCodes, String startTime, String endTime) {
        // fixme rec 12
        Date date = new Date();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String oldWayFormatted = sdf.format(date);
        String maycurOrderFlightUrl = "https://hub.maycur.com/api/openapi/order/flight/list";
        String dateType = "UPDATE";
        int pageSize = endIndex;
        ExecutorService executorService = Executors.newFixedThreadPool(10);
        List<Future<List<MaycurFlightOrder>>> futures = new ArrayList<>();
        List<MaycurFlightOrder> allOrders = new ArrayList<>();
        AtomicInteger lastTotal = new AtomicInteger();
        try {
            Map<String, String> authMap = maycurAuth();
            String entCode = authMap.get("entCode");
            String tokenId = authMap.get("tokenId");
            Map<String, String> header = new HashMap<>();
            header.put("entCode", entCode);
            header.put("tokenId", tokenId);
            header.put("Content-Type", "application/json");

            String[] split = appCodes.split(",");
            JSONObject requestBody = new JSONObject();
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

            HttpResponse response = HttpRequest.post(maycurOrderFlightUrl)
                    .headerMap(header, false)
                    .body(requestBody.toJSONString())
                    .timeout(10 * 1000)
                    .execute();
            String body = response.body();
            JSONObject jsonObject = JSONObject.parseObject(body);
            JSONObject data = jsonObject.getJSONObject("data");

            int total = data.getInteger("total"); // 获取总条数
            int totalPages = (total + pageSize - 1) / pageSize; // 计算总页数

            for (int pageNo = startIndex; pageNo <= totalPages; pageNo++) {
                int finalPageNo = pageNo;
                Future<List<MaycurFlightOrder>> future = executorService.submit(() -> {
                    try {
                        JSONObject pageRequestBody = new JSONObject();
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
                        HttpResponse pageResponse = HttpRequest.post(maycurOrderFlightUrl)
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
                            return JSONObject.parseArray(recordsString, MaycurFlightOrder.class);
                        }
                    } catch (Exception e) {
                        log.error("分页请求异常，pageNo：" + finalPageNo, e);
                    }
                    return new ArrayList<>(); // 返回空列表表示失败
                });
                futures.add(future);
            }

            // 等待所有任务完成并合并结果

            for (Future<List<MaycurFlightOrder>> future : futures) {
                try {
                    allOrders.addAll(future.get()); // 合并每个线程返回的数据
                } catch (InterruptedException | ExecutionException e) {
                    log.error("合并结果时异常", e);
                }
            }

            // 提取
            List<String> operationIds = allOrders.stream()
                    .map(MaycurFlightOrder::getOperationId)
                    .collect(Collectors.toList());

            if (CollectionUtils.isEmpty(operationIds)) {
                // 健壮性判断
                return;
            }

            Map<String, MaycurFlightOrder> existingOrderMap = maycurFetchMapper.listByQueryFlights(operationIds).stream()
                    .collect(Collectors.toMap(MaycurFlightOrder::getOperationId, order -> order));

            // 分离
            List<MaycurFlightOrder> newOrders = new ArrayList<>();
            List<MaycurFlightOrder> updatedOrders = new ArrayList<>();
            List<MaycurFlightOrderDetail> allDetailsToSave = new ArrayList<>();
            List<String> detailIdsToRemove = new ArrayList<>();

            for (MaycurFlightOrder order : allOrders) {
                try {
                    String operationId = order.getOperationId();
                    if (existingOrderMap.containsKey(operationId)) {
                        MaycurFlightOrder existingOrder = existingOrderMap.get(operationId);
                        order.setId(existingOrder.getId());
                        order.setUpdatedTime(LocalDateTime.now().format(formatter));
                        updatedOrders.add(order);
                        // 记录
                        detailIdsToRemove.add(String.valueOf(existingOrder.getOperationId()));
                        // 准备
                        if (!CollectionUtils.isEmpty(order.getTickets())) {
                            order.getTickets().forEach(ticket -> ticket.setToId(existingOrder.getOperationId()));
                            allDetailsToSave.addAll(order.getTickets());
                        }
                    } else {
                        order.setCreatedTime(LocalDateTime.now().format(formatter));
                        newOrders.add(order);
                        if (!CollectionUtils.isEmpty(order.getTickets())) {
                            order.getTickets().forEach(ticket -> ticket.setToId(order.getOperationId()));
                            allDetailsToSave.addAll(order.getTickets());
                        }
                    }
                } catch (Exception e) {
                    log.error("处理订单数据异常: operationId=" + order.getOperationId(), e);
                }
            }

            // 批量

            if (!newOrders.isEmpty()) {
                saveBatch(newOrders);
            }
            if (!updatedOrders.isEmpty()) {
                updateBatchById(updatedOrders);
            }

            // 删
            if (!detailIdsToRemove.isEmpty()) {
                List<MaycurFlightOrderDetail> toDels = maycurFlightOrderDetailService.lambdaQuery().in(MaycurFlightOrderDetail::getToId, detailIdsToRemove).list();
                boolean flag = maycurFlightOrderDetailService.removeBatchByIds(toDels);
            }

            // 批量
            if (!allDetailsToSave.isEmpty()) {
                maycurFlightOrderDetailService.saveBatch(allDetailsToSave);
            }


        } catch (Exception e) {
            log.error("获取数据异常", e);
        } finally {
            log.error("执行开始");
            // fixme rec 12
            try {
                maycurRecordMapper.insert(
                        MaycurRecord
                                .builder()
                                .appcodes(appCodes)
                                .type("飞机取数")
                                .startTime(startTime)
                                .total(String.valueOf(allOrders.size()))
                                .totalFinal(String.valueOf(lastTotal.get()))
                                .endTime(endTime)
                                .createTime(oldWayFormatted)
                                .createBy("admin")
                                .build()
                );
                log.error("执行结束");
            } catch (Exception e) {
                log.error("插入日志失败", e); // 捕获日志插入的异常
            }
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
