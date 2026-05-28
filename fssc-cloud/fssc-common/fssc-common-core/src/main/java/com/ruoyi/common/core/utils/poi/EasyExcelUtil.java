package com.ruoyi.common.core.utils.poi;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.exception.ExcelDataConvertException;
import com.alibaba.excel.write.builder.ExcelWriterBuilder;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.core.domain.TableColumn;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.page.TableDataInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.SpreadsheetVersion;

import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Function;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: easyExcel工具类
 * @date 2025/6/16 9:57
 */
@Slf4j
public class EasyExcelUtil<T> {

    /**
     * Excel sheet最大行数，默认65536
     */
    public static final int sheetSize = 65536;
    /**
     * 实体对象
     */
    public Class<T> clazz;
    /**
     * 需要排除列属性
     */
    public String[] excludeFields = new String[]{};

    private List<TableColumn> headers = new ArrayList<>();
    /**
     * 工作表名称
     */
    private String sheetName;

    public EasyExcelUtil(Class<T> clazz) {
        this.clazz = clazz;
    }

    /**
     * 将bean list转换成map list
     *
     * @param fields 需要的字段
     * @param: list 源数据
     * @return: java.util.List<java.util.Map < java.lang.String, java.lang.Object>>
     * @author: zhanliangliang
     * @time: 2025/6/16 11:02
     */
    public static <T> List<Map<String, Object>> convertDataWithFields(List<T> list, Collection<String> fields) {
        return list.stream()
                .map(obj -> {
                    Map<String, Object> map = new HashMap<>();
                    Arrays.stream(obj.getClass().getDeclaredFields())
                            .filter(field -> !java.lang.reflect.Modifier.isStatic(field.getModifiers())) // 排除静态字段
                            .filter(field -> fields == null || fields.contains(field.getName())) // 按字段名过滤
                            .forEach(field -> {
                                field.setAccessible(true);
                                try {
                                    map.put(field.getName(), field.get(obj));
                                } catch (IllegalAccessException e) {
                                    throw new CustomException("字段反射失败: " + field.getName(), e);
                                }
                            });
                    return map;
                })
                .toList();
    }

    /**
     * 隐藏Excel中列属性
     *
     * @param fields 列属性名 示例[单个"name"/多个"id","name"]
     * @throws Exception
     */
    public void hideColumn(String... fields) {
        this.excludeFields = fields;
    }

    /**
     * 使用easyexcel导出Excel
     *
     * @param response  返回的数据
     * @param list      导出的数据集合
     * @param sheetName sheet名称
     * @return: void
     * @author: zhanliangliang
     * @time: 2024/12/4 13:26
     */
    public void exportEasyExcel(HttpServletResponse response, List<T> list, String sheetName) {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8");
        String fileName = sheetName + ".xlsx";
        // 中文名需要：URLEncoder.encode处理下
        response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8));
        resetCellMaxTextLength();
        try {
            EasyExcelFactory
                    .write(response.getOutputStream(), clazz)
                    .excludeColumnFieldNames(Arrays.asList(this.excludeFields))
                    .registerWriteHandler(new HorizontalCellStyleStrategy(EasyExcelStyleUtils.getHeadStyle(), EasyExcelStyleUtils.getContentStyle()))
                    .registerWriteHandler(new EasyExcelCellWidthStyleStrategy())
                    .sheet(sheetName).doWrite(list);
        } catch (Exception e) {
            log.error("导出Excel异常{}", e.getMessage());
        }
    }

    /**
     * 自定义头导出Excel
     *
     * @param response
     * @param list
     * @param headers
     * @param sheetName
     * @return: void
     * @author: zhanliangliang
     * @time: 2025/6/16 11:10
     */
    public void exportEasyExcelWithHeaders(HttpServletResponse response, List<T> list, List<TableColumn> headers, String sheetName) {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8");
        String fileName = sheetName + ".xlsx";
        // 中文名需要：URLEncoder.encode处理下
        response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8));
        resetCellMaxTextLength();
        //Excel表头
        List<List<String>> heads = headers.stream()
                .sorted(Comparator.comparingInt(TableColumn::getIndex))
                .map(header -> Collections.singletonList(header.getLabel()))
                .toList();
        //Excel表头字段
        List<String> fields = headers.stream()
                .sorted(Comparator.comparingInt(TableColumn::getIndex))
                .map(TableColumn::getKey)
                .toList();
        //数据转换
        List<Map<String, Object>> mapList = convertDataWithFields(list, fields);
        List<List<Object>> dataList = mapList.stream()
                .map(data -> fields.stream()
                        .map(data::get)
                        .toList())
                .toList();
        try {
            EasyExcelFactory
                    .write(response.getOutputStream())
                    .head(heads)
                    .registerWriteHandler(new HorizontalCellStyleStrategy(EasyExcelStyleUtils.getHeadStyle(), EasyExcelStyleUtils.getContentStyle()))
                    .registerWriteHandler(new EasyExcelCellWidthStyleStrategy())
                    .registerConverter(new CustomDateTimeConverter())
                    .registerConverter(new CustomDateConverter())
                    .sheet(sheetName)
                    .doWrite(dataList);
        } catch (Exception e) {
            log.error("导出Excel异常{}", e.getMessage());
        }
    }

    /**
     * 使用easyexcel导出多个sheet
     *
     * @param response 返回数据
     * @param map      导出数据集合 key是sheetname，value是sheet内的数据
     * @param classMap 导出数据对应的实体类
     * @param title    标题
     * @return: void
     * @author: zhanliangliang
     * @time: 2024/12/5 15:16
     */
    public void exportEasyExcelMultiSheet(HttpServletResponse response, Map<String, List<T>> map, Map<String, Class> classMap, String title) {
        // 设置响应的字符编码和内容类型，确保浏览器能正确解析Excel文件
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8");

        // 根据传入标题生成文件名并设置响应头，让浏览器以下载的方式处理该文件
        if (StringUtils.isNotEmpty(title)) {
            String fileName = title + ".xlsx";
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8));
        }
        // 创建ExcelWriter对象，用于写入Excel内容
        ExcelWriter writer = null;
        try {
            ExcelWriterBuilder writerBuilder = EasyExcelFactory.write(response.getOutputStream())
                    // 注册写处理器（可选）
                    .registerWriteHandler(new HorizontalCellStyleStrategy(
                            EasyExcelStyleUtils.getHeadStyle(), EasyExcelStyleUtils.getContentStyle()))
                    .registerWriteHandler(new EasyExcelCellWidthStyleStrategy());
            writer = writerBuilder.build();
            int sheetIdx = 0;
            for (Map.Entry<String, List<T>> entry : map.entrySet()) {
                Class<T> beanClazz = classMap.get(entry.getKey());
                WriteSheet writerSheet = EasyExcelFactory.writerSheet(sheetIdx++, entry.getKey()).head(beanClazz).build();
                writer.write(entry.getValue(), writerSheet);
            }
            writer.finish();
        } catch (Exception e) {
            log.error("EasyExcel导出多Sheet Excel异常{}", e.getMessage());
        } finally {
            // 确保ExcelWriter在完成后关闭
            if (writer != null) {
                try {
                    writer.finish();
                } catch (Exception e) {
                    log.error("关闭ExcelWriter时发生异常: {}", e.getMessage(), e);
                }
            }
        }
    }

    /**
     * @param response           响应对象
     * @param fileName           导出文件名
     * @param sheetName          sheet名称
     * @param clazz              导出数据实体类
     * @param dataSourceFunction 分页服务
     * @param offset             每页偏移量
     * @return void
     * @Description 分页方式导出
     * @Author xinpu
     * @Date 2024-12-10 13:48
     */
    public void exportEasyExcleByPage(HttpServletResponse response, String fileName, String sheetName, Class<T> clazz, Function<PageInfo<T>, TableDataInfo<T>> dataSourceFunction, int offset) {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8");
        fileName = fileName + ".xlsx";
        //当前页码
        int pageNum = 1;
        // 当前处于第几个sheet
        int currentSheet = 1;
        // 总共写入的条数
        int totalLine = 0;
        // 当前写入excel的批次(第几页)
        int currentBatch = 1;
        // 行号,当前写入的是第几条数据
        int lineNum = 1;
        PageInfo<T> pageInfo = PageInfo.emptyPageInfo();
        long startTime = System.currentTimeMillis();
        try {
            response.setCharacterEncoding("utf-8");
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8));
            try (ExcelWriter excelWriter = EasyExcelFactory.write(response.getOutputStream(), clazz)
                    .excludeColumnFieldNames(Arrays.asList(this.excludeFields))
                    .registerWriteHandler(new HorizontalCellStyleStrategy(EasyExcelStyleUtils.getHeadStyle(), EasyExcelStyleUtils.getContentStyle()))
                    .registerWriteHandler(new EasyExcelCellWidthStyleStrategy())
                    .build()) {
                WriteSheet sheet = EasyExcelFactory.writerSheet(sheetName).build();
                List<T> exportEntityList = new ArrayList<>();
                // 先执行一次查询，获取总条数，开始查询时，赋值pageSize = 1 序号用
                pageInfo.setPageNum(pageNum);
                pageInfo.setIsFirstPage(true);
                pageInfo.setIsLastPage(false);
                pageInfo.setPageSize(offset);
                pageInfo.setStartRow(totalLine + 1);
                PageHelper.startPage(pageNum, offset, "").setReasonable(true);
                TableDataInfo<T> tableDataInfo = dataSourceFunction.apply(pageInfo);
                if (ObjectUtil.isNull(tableDataInfo) || CollUtil.isEmpty(tableDataInfo.getRows())) {
                    //数据为0的时候也需要写入，防止excel文件异常
                    excelWriter.write(Collections.emptyList(), sheet);
                } else {
                    // 判断页数
                    long total = tableDataInfo.getTotal();
                    int totalPages = (int) total / offset;
                    if (total % offset > 0) {
                        // 如果有余数，则总页数加1
                        totalPages++;
                    }
                    pageInfo.setIsFirstPage(false);
                    pageInfo.setTotal(total);
                    List<T> sourceDataList = tableDataInfo.getRows();
                    currentBatch++;
                    totalLine += sourceDataList.size();
                    pageInfo.setStartRow(totalLine + 1);
                    log.info("EasyExcel开始写入第{}批数据,当前批次数据大小为{}", currentBatch - 1, sourceDataList.size());
                    for (T sourceData : sourceDataList) {
                        exportEntityList.add(sourceData);
                        lineNum++;
                        // 当前sheet数据已经到达最大值，将当前数据全写入当前sheet，下一条数据就会写入新sheet
                        if (lineNum >= sheetSize) {
                            excelWriter.write(exportEntityList, sheet);
                            exportEntityList.clear();
                            lineNum = 1;
                            currentSheet++;
                            sheet = EasyExcelFactory.writerSheet(sheetName + currentSheet).build();
                        }
                    }
                    pageNum++;

                    // 判断是否分页查询
                    while (totalPages >= pageNum) {
                        // 获取数据，然后currentBatch+1,下次调用就会获取新的数据
                        PageHelper.startPage(pageNum, offset, "").setReasonable(true);
                        pageInfo.setPageNum(pageNum);
                        // 判断是否最后一页
                        if (totalPages == pageNum) {
                            pageInfo.setIsLastPage(true);
                        }
                        tableDataInfo = dataSourceFunction.apply(pageInfo);
                        sourceDataList = tableDataInfo.getRows();
                        currentBatch++;
                        totalLine += sourceDataList.size();
                        pageInfo.setStartRow(totalLine + 1);
                        log.info("EasyExcel开始写入第{}批数据,当前批次数据大小为{}", currentBatch - 1, sourceDataList.size());
                        for (T sourceData : sourceDataList) {
                            exportEntityList.add(sourceData);
                            lineNum++;
                            // 当前sheet数据已经到达最大值，将当前数据全写入当前sheet，下一条数据就会写入新sheet
                            if (lineNum >= sheetSize) {
                                excelWriter.write(exportEntityList, sheet);
                                exportEntityList.clear();
                                lineNum = 1;
                                currentSheet++;
                                sheet = EasyExcelFactory.writerSheet(sheetName + currentSheet).build();
                            }
                        }
                        pageNum++;
                    }
                    // 写入excel
                    excelWriter.write(exportEntityList, sheet);
                }
                excelWriter.finish();
            }
        } catch (Exception e) {
            log.error("EasyExcel导出异常", e);
            throw new ServiceException("EasyExcel导出异常：" + e.getMessage());
        }

        log.info("EasyExcel导出数据结束,总数据量为{},耗时{}ms", totalLine, (System.currentTimeMillis() - startTime));
    }

    public void exportEasyExcleByPageWithHeaders(HttpServletResponse response, String fileName, String sheetName, Function<PageInfo<T>, TableDataInfo<T>> dataSourceFunction, List<TableColumn> headers, int offset) {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8");
        fileName = fileName + ".xlsx";
        //当前页码
        int pageNum = 1;
        // 当前处于第几个sheet
        int currentSheet = 1;
        // 总共写入的条数
        int totalLine = 0;
        // 当前写入excel的批次(第几页)
        int currentBatch = 1;
        // 行号,当前写入的是第几条数据
        int lineNum = 1;
        PageInfo<T> pageInfo = PageInfo.emptyPageInfo();
        long startTime = System.currentTimeMillis();
        try {
            response.setCharacterEncoding("utf-8");
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8));
            //Excel表头
            List<List<String>> heads = headers.stream()
                    .sorted(Comparator.comparingInt(TableColumn::getIndex))
                    .map(header -> Collections.singletonList(header.getLabel()))
                    .toList();
            //Excel表头字段
            List<String> fields = headers.stream()
                    .sorted(Comparator.comparingInt(TableColumn::getIndex))
                    .map(TableColumn::getKey)
                    .toList();
            try (ExcelWriter excelWriter = EasyExcelFactory.write(response.getOutputStream())
                    .head(heads)
                    .registerWriteHandler(new HorizontalCellStyleStrategy(EasyExcelStyleUtils.getHeadStyle(), EasyExcelStyleUtils.getContentStyle()))
                    .registerWriteHandler(new EasyExcelCellWidthStyleStrategy())
                    .registerConverter(new CustomDateTimeConverter())
                    .registerConverter(new CustomDateConverter())
                    .build()) {
                WriteSheet sheet = EasyExcelFactory.writerSheet(sheetName).build();
                List<Map<String, Object>> exportEntityList = new ArrayList<>();
                // 先执行一次查询，获取总条数，开始查询时，赋值pageSize = 1 序号用
                pageInfo.setPageNum(pageNum);
                pageInfo.setIsFirstPage(true);
                pageInfo.setIsLastPage(false);
                pageInfo.setPageSize(offset);
                pageInfo.setStartRow(totalLine + 1);
                PageHelper.startPage(pageNum, offset, "").setReasonable(true);
                TableDataInfo<T> tableDataInfo = dataSourceFunction.apply(pageInfo);
                if (ObjectUtil.isNull(tableDataInfo) || CollUtil.isEmpty(tableDataInfo.getRows())) {
                    //数据为0的时候也需要写入，防止excel文件异常
                    excelWriter.write(Collections.emptyList(), sheet);
                } else {
                    // 判断页数
                    long total = tableDataInfo.getTotal();
                    int totalPages = (int) total / offset;
                    if (total % offset > 0) {
                        // 如果有余数，则总页数加1
                        totalPages++;
                    }
                    pageInfo.setIsFirstPage(false);
                    pageInfo.setTotal(total);
                    List<T> sourceDataList = tableDataInfo.getRows();
                    List<Map<String, Object>> mapList = convertDataWithFields(sourceDataList, fields);
                    currentBatch++;
                    totalLine += sourceDataList.size();
                    pageInfo.setStartRow(totalLine + 1);
                    log.info("EasyExcel开始写入第{}批数据,当前批次数据大小为{}", currentBatch - 1, sourceDataList.size());
                    for (Map<String, Object> sourceData : mapList) {
                        exportEntityList.add(sourceData);
                        lineNum++;
                        // 当前sheet数据已经到达最大值，将当前数据全写入当前sheet，下一条数据就会写入新sheet
                        if (lineNum >= sheetSize) {
                            List<List<Object>> dataList = exportEntityList.stream()
                                    .map(
                                            data -> fields.stream()
                                                    .map(data::get)
                                                    .toList()
                                    ).toList();
                            excelWriter.write(dataList, sheet);
                            exportEntityList.clear();
                            lineNum = 1;
                            currentSheet++;
                            sheet = EasyExcelFactory.writerSheet(sheetName + currentSheet).build();
                        }
                    }
                    pageNum++;

                    // 判断是否分页查询
                    while (totalPages >= pageNum) {
                        // 获取数据，然后currentBatch+1,下次调用就会获取新的数据
                        PageHelper.startPage(pageNum, offset, "").setReasonable(true);
                        pageInfo.setPageNum(pageNum);
                        // 判断是否最后一页
                        if (totalPages == pageNum) {
                            pageInfo.setIsLastPage(true);
                        }
                        tableDataInfo = dataSourceFunction.apply(pageInfo);
                        sourceDataList = tableDataInfo.getRows();
                        mapList = convertDataWithFields(sourceDataList, fields);
                        currentBatch++;
                        totalLine += sourceDataList.size();
                        pageInfo.setStartRow(totalLine + 1);
                        log.info("EasyExcel开始写入第{}批数据,当前批次数据大小为{}", currentBatch - 1, sourceDataList.size());
                        for (Map<String, Object> sourceData : mapList) {
                            exportEntityList.add(sourceData);
                            lineNum++;
                            // 当前sheet数据已经到达最大值，将当前数据全写入当前sheet，下一条数据就会写入新sheet
                            if (lineNum >= sheetSize) {
                                List<List<Object>> dataList = exportEntityList.stream()
                                        .map(
                                                data -> fields.stream()
                                                        .map(data::get)
                                                        .toList()
                                        ).toList();
                                excelWriter.write(dataList, sheet);
                                exportEntityList.clear();
                                lineNum = 1;
                                currentSheet++;
                                sheet = EasyExcelFactory.writerSheet(sheetName + currentSheet).build();
                            }
                        }
                        pageNum++;
                    }
                    // 写入excel
                    List<List<Object>> dataList = exportEntityList.stream()
                            .map(
                                    data -> fields.stream()
                                            .map(data::get)
                                            .toList()
                            ).toList();
                    excelWriter.write(dataList, sheet);
                }
                excelWriter.finish();
            }
        } catch (Exception e) {
            log.error("EasyExcel导出异常", e);
            throw new ServiceException("EasyExcel导出异常：" + e.getMessage());
        }

        log.info("EasyExcel导出数据结束,总数据量为{},耗时{}ms", totalLine, (System.currentTimeMillis() - startTime));
    }

    /**
     * 使用easyexcel进行Excel导入
     *
     * @param is 输入流
     * @return: java.util.List<T> 转换后的集合
     * @author: zhanliangliang
     * @time: 2024/12/4 11:08
     */
    public List<T> importEasyExcel(InputStream is) {
        try {
            return EasyExcel.read(is).head(clazz).sheet().doReadSync();
        } catch (ExcelDataConvertException e) {
            throw new ServiceException(StringUtils.format("第{}行，第{}列数据格式错误！", e.getRowIndex() + 1, e.getColumnIndex() + 1));
        }
    }

    /**
     * @MethodName: importEasyExcel
     * @Description: 使用EasyExcel导入数据
     * @Author: yangmingrui
     * @Date: 2024/12/11 10:52
     * @param: is 输入流
     * @param: clazz 需要转换的java类
     * @param: sheetIndex 第几个sheet(从0开始)
     * @param: startRow 从第几行开始读取(从0开始)
     * @return: java.util.List<T>
     */
    public List<T> importEasyExcel(InputStream is, int sheetIndex, int startRow) {
        List<T> resultList = new ArrayList<>();

        // 创建一个自定义的 AnalysisEventListener 来跳过指定的行数
        AnalysisEventListener<T> listener = new AnalysisEventListener<T>() {
            private int currentRowNum = 0; // 当前行号，从0开始

            @Override
            public void invoke(T data, AnalysisContext context) {
                // 当行号大于等于 startRow 时，才将数据添加到结果列表中
                if (currentRowNum >= startRow) {
                    resultList.add(data);
                }
                currentRowNum++; // 行号递增
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
                // 所有数据解析完成后的操作（如果需要）
            }
        };

        // 使用 EasyExcel 读取 Excel 文件
        try {
            EasyExcel.read(is, clazz, listener)
                    .sheet(sheetIndex) // 指定要读取的 sheet 索引
                    .doReadSync(); // 同步读取数据
        } catch (ExcelDataConvertException e) {
            throw new ServiceException(StringUtils.format("第{}行，第{}列数据格式错误！", e.getRowIndex() + 1, e.getColumnIndex() + 1));
        }

        return resultList;
    }

    /**
     * 对list数据源将其里面的数据导入到excel表单
     *
     * @param sheetName 工作表的名称
     * @return 结果
     */
    public void importTemplateEasyExcel(HttpServletResponse response, String sheetName) {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8");
        String fileName = sheetName + ".xlsx";
        // 中文名需要：URLEncoder.encode处理下
        response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8));
        exportEasyExcel(response, ListUtil.empty(), sheetName);
    }

    private void resetCellMaxTextLength() {
        SpreadsheetVersion excel2007 = SpreadsheetVersion.EXCEL2007;
        if (Integer.MAX_VALUE != excel2007.getMaxTextLength()) {
            Field field;
            try {
                field = excel2007.getClass().getDeclaredField("_maxTextLength");
                field.setAccessible(true);
                field.set(excel2007, Integer.MAX_VALUE);
            } catch (Exception e) {
            }
        }
    }
}
