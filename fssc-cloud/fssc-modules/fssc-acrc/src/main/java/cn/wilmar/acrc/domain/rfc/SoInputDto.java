package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Description: 销售订单入参类
 * @Author: xinpu
 * @Date: 2024-02-21 9:21
 * @Version: v1.0
 **/

@Data
public class SoInputDto implements Serializable {
    /**
     * 借贷项数据
     */
    @Alias("IT_VBELN")
    private List<SoItVbeln> itVbeln;

    /*
    *//**
     * SO抬头数据
     *//*
    @Alias("IT_HEAD")
    private List<SoHeadDto> itHead;
    *//**
     * SO行项目数据
     *//*
    @Alias("IT_ITEM")
    private List<SoItemDto> itItem;
    *//**
     * SO价格数据
     *//*
    @Alias("IT_COND")
    private List<SoCondDto> itCond;
    *//**
     * 合作伙伴
     *//*
    @Alias("IT_PARNR")
    private List<SoParnrDto> itParnr;
    *//**
     * SO计划行
     *//*
    @Alias("IT_SCHDL")
    private List<SoSchdlDto> itSchdl;
    *//**
     * 销售订单文本信息
     *//*
    @Alias("IT_TEXT")
    private List<SoTextDto> itText;
    */
}