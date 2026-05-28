package com.ruoyi.common.core.domain.idoc;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: SAP 通过MULE用IDOC分发主数据时对应的IDOC信息
 * @date 2023/12/20 16:23
 */
@Data
public class IdocInfo implements Serializable {

    @Serial
    private static final long serialVersionUID = -8539285117465106975L;

    private String serial;
    private String tabnam;
    private String docrel;
    private String mandt;
    private String docnum;
    private String status;
    private String direct;
    private String outmod;
    private String mesfct;
    private String rcvpor;
    private String rcvprt;
    private String rcvpfc;
    private String sndprn;
    private String sndpor;
    private String exprss;
    private String stdmes;
    private String test;
    private String rcvprn;
    private String sndsad;
    private String cimtyp;
    private String rcvsad;
    private String stdvrs;
    private String std;

}
