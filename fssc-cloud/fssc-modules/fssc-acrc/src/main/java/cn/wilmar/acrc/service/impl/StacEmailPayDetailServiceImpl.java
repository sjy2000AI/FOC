package cn.wilmar.acrc.service.impl;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import cn.wilmar.acrc.config.properties.MicrosoftGraphProperties;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.AcrcFormTaxBillingInfo;
import cn.wilmar.acrc.domain.CfgStacRefundMailRule;
import cn.wilmar.acrc.domain.CfgStacRepayDetailFields;
import cn.wilmar.acrc.domain.StacEmailPayDetail;
import cn.wilmar.acrc.domain.dto.CfgStacRefundMailRuleDto;
import cn.wilmar.acrc.domain.dto.MailFolderInfo;
import cn.wilmar.acrc.domain.vo.CfgStacRefundMailRuleVO;
import cn.wilmar.acrc.enums.MicrosoftMailEnum;
import cn.wilmar.acrc.mapper.StacEmailPayDetailMapper;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.DictUtil;
import cn.wilmar.file.api.RemoteFileService;
import cn.wilmar.file.api.domain.FileFormInfo;
import cn.wilmar.file.api.domain.SysFile;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.microsoft.graph.models.*;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.Constants;
import com.ruoyi.common.core.domain.ByteArrayMultipartFile;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.text.Convert;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.EMLReader;
import com.ruoyi.common.core.utils.MicrosoftGraphUtil;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.DictUtils;
import com.ruoyi.system.api.domain.SysDictData;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.util.List;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zhouming
 * @description 针对表【stac_email_pay_detail(回款明细邮件结构化数据)】的数据库操作Service实现
 * @time 2024-11-14 15:03:19
 */
@Slf4j
@Service
public class StacEmailPayDetailServiceImpl extends ServiceImpl<StacEmailPayDetailMapper, StacEmailPayDetail>
        implements IStacEmailPayDetailService {

    private final RedisService redisService;
    private final MicrosoftGraphProperties graphProperties;
    private final MicrosoftGraphUtil graphUtil;
    private final ICfgStacRefundMailRuleService stacRefundMailRuleService;
    private final IAcrcFormTaxBillingInfoService formTaxBillingInfoService;
    private final RemoteFileService remoteFileService;
    private final ITongYiAiService tongYiAiService;
    private final IXiaoYuAiService xiaoYuAiService;
    private String[] parsePatterns = {
            "yyyy-MM-dd", "yyyy-MM-dd HH:mm:ss", "yyyy/MM/dd", "yyyy/MM/dd HH:mm:ss",
            "yyyy.MM.dd", "yyyy.MM.dd HH:mm:ss", "yyyyMMdd"};

    public StacEmailPayDetailServiceImpl(RedisService redisService, MicrosoftGraphProperties graphProperties, ICfgStacRefundMailRuleService stacRefundMailRuleService, IAcrcFormTaxBillingInfoService formTaxBillingInfoService, RemoteFileService remoteFileService, ITongYiAiService tongYiAiService, IXiaoYuAiService xiaoYuAiService) {
        this.redisService = redisService;
        this.graphProperties = graphProperties;
        this.stacRefundMailRuleService = stacRefundMailRuleService;
        this.formTaxBillingInfoService = formTaxBillingInfoService;
        this.remoteFileService = remoteFileService;
        this.tongYiAiService = tongYiAiService;
        this.xiaoYuAiService = xiaoYuAiService;
        this.graphUtil = new MicrosoftGraphUtil(
                graphProperties.getClientId(),
                graphProperties.getTenantId(),
                graphProperties.getClientSecret(),
                graphProperties.getScopes());
    }

    @Override
    public List<StacEmailPayDetail> selectStacEmailPayList(StacEmailPayDetail stacEmailPayFilter) {
        List<StacEmailPayDetail> stacEmailPayList = list(getQueryWrapper(stacEmailPayFilter));
        if (CollUtil.isEmpty(stacEmailPayList)) {
            return stacEmailPayList;
        }

        //数据状态描述
        Map<String, SysDictData> dictDataMap = DictUtil.loadDictMap(redisService,
                StacConstant.AUTO_STAC_DATA_STATUS);
        //获取附件预览地址
        List<String> fileKeyList = stacEmailPayList.stream()
                .map(StacEmailPayDetail::getFileKey)
                .filter(StringUtils::isNotEmpty)
                .toList();
        Map<String, String> fileUrlMap = new HashMap<>();
        R<Map<String, String>> fileUrlR = remoteFileService.getFileUrlByFileKeys(fileKeyList);
        if (fileUrlR.getCode() == Constants.SUCCESS) {
            fileUrlMap.putAll(fileUrlR.getData());
        }

        stacEmailPayList.forEach(stacEmailPay -> {
            stacEmailPay.setStatusTxt(DictUtil.getDictDesc(dictDataMap, stacEmailPay.getStatus()));
            //前端使用MailWebLink做附件的预览和下载
            if (StringUtils.isNotEmpty(fileUrlMap.get(stacEmailPay.getFileKey()))) {
                stacEmailPay.setMailWebLink(fileUrlMap.get(stacEmailPay.getFileKey()));
            }
        });

        return stacEmailPayList;
    }

    @Override
    public long countStacEmailPayList(StacEmailPayDetail stacEmailPay) {
        return count(getQueryWrapper(stacEmailPay));
    }

    private LambdaQueryWrapper<StacEmailPayDetail> getQueryWrapper(StacEmailPayDetail stacEmailPay) {
        Date fprqBegin = stacEmailPay.getFprqBegin();
        if (fprqBegin != null) {
            fprqBegin = DateUtil.beginOfDay(fprqBegin);
        }

        Date fprqEnd = stacEmailPay.getFprqEnd();
        if (fprqEnd != null) {
            fprqEnd = DateUtil.endOfDay(fprqEnd);
        }

        String mailInfo = stacEmailPay.getMailInfo();
        return new LambdaQueryWrapper<StacEmailPayDetail>()
                .eq(StringUtils.isNotBlank(stacEmailPay.getVkorg()), StacEmailPayDetail::getVkorg, stacEmailPay.getVkorg())
                .eq(StringUtils.isNotBlank(stacEmailPay.getKunnr()), StacEmailPayDetail::getKunnr, stacEmailPay.getKunnr())
                .eq(StringUtils.isNotBlank(stacEmailPay.getFph()), StacEmailPayDetail::getFph, stacEmailPay.getFph())
                .between(fprqBegin != null && fprqEnd != null, StacEmailPayDetail::getFprq, fprqBegin, fprqEnd)
                .eq(stacEmailPay.getFkzje() != null, StacEmailPayDetail::getFkzje, stacEmailPay.getFkzje())
                .eq(StringUtils.isNotBlank(stacEmailPay.getStatus()), StacEmailPayDetail::getStatus, stacEmailPay.getStatus())
                .eq(StringUtils.isNotBlank(stacEmailPay.getStacBusinessId()), StacEmailPayDetail::getStacBusinessId, stacEmailPay.getStacBusinessId())
                .or().like(StringUtils.isNotBlank(mailInfo), StacEmailPayDetail::getMailSentTime, mailInfo)
                .or().like(StringUtils.isNotBlank(mailInfo), StacEmailPayDetail::getMailSender, mailInfo)
                .or().like(StringUtils.isNotBlank(mailInfo), StacEmailPayDetail::getMailSubject, mailInfo)
                .orderByDesc(StacEmailPayDetail::getMailSentTime);
    }

    @Override
    public boolean extractStacMail() {
        //获取配置要解析邮件内容的字段
        List<CfgStacRefundMailRuleDto> mailRuleList = stacRefundMailRuleService.getRuleList(new CfgStacRefundMailRuleVO());
        if (CollUtil.isEmpty(mailRuleList)) {
            return false;
        }
        //每次读取邮件数量
        String extractSize = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + StacConstant.AUTO_STAC_EMAIL_EXTRACT_SIZE);
        //要读取的邮箱
        String extractMailId = graphProperties.getExtractMailId();
        IStacEmailPayDetailService proxyStacEmailPayService = SpringUtils.getAopProxy(this);
        for (CfgStacRefundMailRuleDto mailRule : mailRuleList) {
            String folderId = mailRule.getFolderId();
            List<CfgStacRepayDetailFields> fields = mailRule.getFields();
            if (CollUtil.isEmpty(fields)) {
                continue;
            }
            //将fields按照configId进行groupby，返回一个Map<String, List<CfgStacRepayDetailFields>>对象
            Map<String, List<CfgStacRepayDetailFields>> groupedCfgFields = fields.stream().collect(Collectors.groupingBy(
                    CfgStacRepayDetailFields::getConfigId,
                    Collectors.toList())
            );
            //获取指定邮箱的附件
            List<Message> folderMails = graphUtil.getFolderMails(extractMailId, folderId,
                    Convert.toInt(extractSize, 10));
            if (CollUtil.isEmpty(folderMails)) {
                continue;
            }
            for (Message mailMessage : folderMails) {
                try {
                    //处理邮件附件Excel的内容, 处理完一封commit一次
                    proxyStacEmailPayService.convertEmailAndSaveStacPay(groupedCfgFields, mailMessage, mailRule);
                } catch (Exception e) {
                    log.error("处理邮件异常", e);
                }
            }
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void convertEmailAndSaveStacPay(Map<String, List<CfgStacRepayDetailFields>> groupedCfgFields
            , Message mailMessage, CfgStacRefundMailRule mailRule) {
        //邮件附件抓取类型
        String attachFetchType = mailRule.getAttachFetchType();
        String[] attachFetchTypeArray = StringUtils.isNotEmpty(attachFetchType) ? attachFetchType.split(",") : new String[0];
        //邮件抓取的对象类型
        String bodyFetchType = mailRule.getBodyFetchType();
        String[] bodyFetchTypeArray = StringUtils.isNotEmpty(bodyFetchType) ? bodyFetchType.split(",") : new String[0];
        //1、解析邮件数据
        List<Map<String, Object>> data = new ArrayList<>();
        for (String fetchType : attachFetchTypeArray) {
            List<Map<String, Object>> dataList = parseMailAttachFile(mailMessage, fetchType, mailRule.getAiPrompt());
            data.addAll(dataList);
        }
        for (String fetchType : bodyFetchTypeArray) {
            List<Map<String, Object>> dataList = parseMailBody(mailMessage, fetchType, mailRule.getAiPrompt());
            log.info("解析邮件正文输出结果{}", JSONUtil.toJsonStr(dataList));
            data.addAll(dataList);
        }
        if (CollUtil.isEmpty(data)) {
            // 没有附件、数据为空; 移动邮件到异常文件夹
            moveMailToTargetFolder(mailMessage, false);
            return;
        }
        //data去重，去重逻辑是map所有的key对应的value相同
        data = data.stream().distinct().toList();
        //2、通过配置的字段匹配excel数据, 并保存自动清账邮件明细
        if (!covertEmail2StacPay(mailRule, groupedCfgFields, data, mailMessage)) {
            //处理失败; 移动邮件到异常文件夹
            moveMailToTargetFolder(mailMessage, false);
        }
    }

    @Override
    public List<MailFolderInfo> getMailFolderList() {
        //要读取的邮箱
        String extractMailId = graphProperties.getExtractMailId();
        //要读取的邮箱文件夹id
        String extractMailFolderId = graphProperties.getExtractMailFolderId();
        List<MailFolder> result = graphUtil.getMailFolders(extractMailId, extractMailFolderId);
        return transformMailFolderInfo(result);
    }

    /**
     * 递归解析邮箱文件夹
     *
     * @param result 邮箱文件夹
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.MailFolderInfo>
     * @author: zhanliangliang
     * @time: 2025/3/6 15:44
     */
    private List<MailFolderInfo> transformMailFolderInfo(List<MailFolder> result) {
        List<MailFolderInfo> mailFolderInfos = new ArrayList<>();
        if (CollUtil.isEmpty(result)) {
            return mailFolderInfos;
        }
        for (MailFolder mailFolder : result) {
            MailFolderInfo mailFolderInfo = new MailFolderInfo();
            mailFolderInfo.setFolderId(mailFolder.getId());
            mailFolderInfo.setFolderName(mailFolder.getDisplayName());
            if (CollUtil.isNotEmpty(mailFolder.getChildFolders())) {
                mailFolderInfo.setChildren(transformMailFolderInfo(mailFolder.getChildFolders()));
            }
            mailFolderInfos.add(mailFolderInfo);
        }
        return mailFolderInfos;
    }

    /**
     * 处理邮件的附件
     *
     * @param mailMessage   邮件对象
     * @param mailObjTypeId 要处理的邮件附件类型
     * @return: java.util.List<java.util.Map < java.lang.String, java.lang.Object>>
     * @author: zhanliangliang
     * @time: 2025/3/10 17:07
     */
    private List<Map<String, Object>> parseMailAttachFile(Message mailMessage, String mailObjTypeId, String aiPrompt) {
        //获取附件
        Boolean hasAttachments = mailMessage.getHasAttachments();
        if (hasAttachments == null || !hasAttachments) {
            return ListUtil.empty();
        }

        //邮件唯一标识
        String messageId = mailMessage.getId();
        //要读取的邮箱
        String extractMailId = graphProperties.getExtractMailId();
        //获取附件
        List<Attachment> attachments = graphUtil.getMailAttachById(extractMailId, messageId);
        if (CollUtil.isEmpty(attachments)) {
            return ListUtil.empty();
        }
        Attachment attachment = attachments.getFirst();
        String contentType = attachment.getContentType();
        if (attachment instanceof FileAttachment fileAttachment) {
            //文件附件
            byte[] fileBytes = fileAttachment.getContentBytes();
            if (fileBytes == null) {
                return ListUtil.empty();
            }

            if (MicrosoftMailEnum.MailObjType.TYPE_EXCEL.getTypeId().equals(mailObjTypeId) && isExcelFile(contentType)) {
                ExcelReader reader = ExcelUtil.getReader(new ByteArrayInputStream(fileBytes));
                return reader.readAll();
            } else if (MicrosoftMailEnum.MailObjType.TYPE_PICTURE.getTypeId().equals(mailObjTypeId) && isImage(contentType)) {
                //将fileBytes转base64
                String base64 = Base64.encode(fileBytes);
                // 调用小鱼AI识别图片内容
                return xiaoYuAiService.getFileInfo(aiPrompt, base64, contentType);
            } else if (MicrosoftMailEnum.MailObjType.TYPE_PDF.getTypeId().equals(mailObjTypeId) && isPdfFile(contentType)) {
                //将fileBytes转base64
                String base64 = Base64.encode(fileBytes);
                // 调用小鱼AI识别PDF内容（同图片的逻辑一样）
                return xiaoYuAiService.getFileInfo(aiPrompt, base64, contentType);
            }
            //解析附件结构化数据
        }
        return ListUtil.empty();
    }

    /**
     * 处理邮件正文内容
     *
     * @param mailMessage   邮件对象
     * @param mailObjTypeId 要处理的正文类型（文字or图片）
     * @return: java.util.List<java.util.Map < java.lang.String, java.lang.Object>>
     * @author: zhanliangliang
     * @time: 2025/3/10 17:08
     */
    private List<Map<String, Object>> parseMailBody(Message mailMessage, String mailObjTypeId, String aiPrompt) {
        ItemBody mailBody = mailMessage.getBody();
        assert mailBody != null;
        String contentType = mailBody.getContentType().getValue();
        //要读取的邮箱
        String extractMailId = graphProperties.getExtractMailId();
        //邮件唯一标识
        String messageId = mailMessage.getId();
        //html类型
        if (MicrosoftMailEnum.MailObjType.TYPE_PICTURE.getTypeId().equals(mailObjTypeId) && BodyType.Html.getValue().equals(contentType)) {
            log.info("开始解析邮件正文图片，并调用AI大模型接口识别！");
            List<String> base64Data = EMLReader.getMailBody(graphUtil.getMailContentById(extractMailId, messageId), false);
            List<Map<String, Object>> data = new ArrayList<>();
            base64Data.forEach(item -> data.addAll(xiaoYuAiService.getFileInfo(aiPrompt, item, "image/png")));
            return data;
        } else if (MicrosoftMailEnum.MailObjType.TYPE_CHAR.getTypeId().equals(mailObjTypeId)) {
            log.info("开始解析邮件正文文字，并调用AI大模型接口识别！");
            List<String> content = EMLReader.getMailBody(graphUtil.getMailContentById(extractMailId, messageId), true);
            return xiaoYuAiService.getCharacterInfo(aiPrompt, String.join(",", content));
        }
        return ListUtil.empty();
    }

    public boolean covertEmail2StacPay(CfgStacRefundMailRule mailRule, Map<String, List<CfgStacRepayDetailFields>> groupedCfgFields
            , List<Map<String, Object>> excelDataList, Message mailMessage) {
        //赋值解析邮件附件时日期格式
        initExcelDatePatterns();
        //解析的回款明细数据
        Map<String, StacEmailPayDetail> stacRePayMap = new HashMap<>();
        try {
            FileFormInfo fileInfo = saveMailAsFile(mailMessage);
            if (StringUtils.isEmpty(fileInfo.getFileKey())) {
                /* 附件保存失败; 移动邮件到异常文件夹 */
                return false;
            }

            //在线查看邮件地址前缀
            String webLinkPrefix = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + StacConstant.AUTO_STAC_EMAIL_WEB_LINK_PREFIX);
            //处理业务字段
            boolean matchResult = true;
            List<StacEmailPayDetail> emailPayDetailList = new ArrayList<>();
            for (Map<String, Object> excelRow : excelDataList) {
                //如果excelRow所有的值都为空，则跳过该行
                if (excelRow.values().stream().noneMatch(ObjectUtil::isNotEmpty)) {
                    continue;
                }
                StacEmailPayDetail emailPayDetail = new StacEmailPayDetail();
                /*邮件信息*/
                //发件人
                String mailSender = "";
                if (mailMessage.getSender() != null && mailMessage.getSender().getEmailAddress() != null) {
                    mailSender = mailMessage.getSender().getEmailAddress().getAddress();
                }

                emailPayDetail.setMailSender(mailSender);
                emailPayDetail.setMailSubject(mailMessage.getSubject());
                emailPayDetail.setMailSentTime(DateUtil.date(mailMessage.getSentDateTime()));
                //邮件所属对话的ID
                String conversationId = mailMessage.getConversationId();
                if (StringUtils.isEmpty(webLinkPrefix) || StringUtils.isEmpty(conversationId)) {
                    continue;
                }

                emailPayDetail.setMailWebLink(webLinkPrefix + URLEncoder.encode(conversationId, StandardCharsets.UTF_8));
                /*附件信息*/
                emailPayDetail.setFileKey(fileInfo.getFileKey());
                emailPayDetail.setFileName(fileInfo.getFileName());
                emailPayDetail.setFileType(fileInfo.getFileType());
                emailPayDetail.setFileSize(fileInfo.getFileSize());
                //匹配excel数据
                boolean result = matchExcelRow(excelRow, groupedCfgFields, emailPayDetail);

                //如果存在必填字段值为空的情况
                if (!result) {
                    matchResult = false;
                }
                emailPayDetailList.add(emailPayDetail);
                stacRePayMap.put(emailPayDetail.getFph(), emailPayDetail);
            }
            //通过金税表根据发票号查询销售组织、客户、结算单号
            if (!stacRePayMap.isEmpty() && CollUtil.isNotEmpty(stacRePayMap.keySet())) {
                List<AcrcFormTaxBillingInfo> taxBillingInfos = formTaxBillingInfoService.queryTaxBillingInfo(
                        ListUtil.toList(stacRePayMap.keySet()));
                if (CollUtil.isNotEmpty(taxBillingInfos)) {
                    for (AcrcFormTaxBillingInfo taxBillingInfo : taxBillingInfos) {
                        StacEmailPayDetail emailPayDetail = stacRePayMap.get(taxBillingInfo.getVatnum());
                        if (emailPayDetail != null) {
                            emailPayDetail.setVkorg(taxBillingInfo.getVkorg());
                            emailPayDetail.setVtext(taxBillingInfo.getVtext());
                            emailPayDetail.setKunnr(taxBillingInfo.getKunag());
                            emailPayDetail.setKunnrName(taxBillingInfo.getName1());
                            emailPayDetail.setDocNo(taxBillingInfo.getDocNo());
                        }
                    }
                }
                //如果SAP匹配逻辑为结算单号
                if (ObjectUtil.equals(mailRule.getSapMatchType(), StacConstant.SAP_MATCH_TYPE_DOC_NO)) {
                    Collection<StacEmailPayDetail> stacRePayList = stacRePayMap.values();
                    //将stacRePayMap.values()转换为map，key为docNo，value为StacEmailPayDetail的属性fpje的合计值
                    Map<String, BigDecimal> docNoSumMap = stacRePayList.stream()
                            .filter(item -> StringUtils.isNotEmpty(item.getDocNo()))
                            .collect(Collectors.groupingBy(
                                    StacEmailPayDetail::getDocNo,
                                    Collectors.mapping(
                                            StacEmailPayDetail::getFpje,
                                            Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)
                                    )
                            ));
                    //将stacRePayList的docNo与docNoSumMap的key进行匹配，如果匹配上，则将stacRePayList的fkzje赋值为docNoSumMap的value
                    stacRePayList.forEach(stacRePay -> {
                        String docNo = stacRePay.getDocNo();
                        if (StringUtils.isNotEmpty(docNo)) {
                            BigDecimal sum = docNoSumMap.get(docNo);
                            if (sum != null) {
                                stacRePay.setFkzje(sum);
                            }
                        }
                    });
                }
            }

            //保存业务数据 如果stacRePayMap为空则使用emailPayDetailList
            boolean saveStacRePay = super.saveBatch(!stacRePayMap.isEmpty() ? ListUtil.toList(stacRePayMap.values()) : emailPayDetailList);
            if (!saveStacRePay) {
                throw new ServiceException("自动清账保存解析的邮件数据失败");
            }

            //必须字段, 没匹配到数据移动邮件到异常文件夹
            if (!matchResult) {
                log.error("邮件解析时，必须字段未匹配到数据!");
                return false;
            }
            //移动邮件到已处理
            boolean mailMoved = moveMailToTargetFolder(mailMessage, true);
            if (!mailMoved) {
                throw new ServiceException("自动清账移动邮件到已处理失败");
            }
        } catch (Exception e) {
            throw new ServiceException("自动清账处理邮件异常, " + e.getMessage());
        }
        return true;
    }

    /**
     * 根据配置的自动清账字段匹配excel的内容
     *
     * @param excelRow         行数据
     * @param groupedCfgFields 配置的抽取字段
     * @param emailPayDetail   邮件明细
     * @throws ParseException 日期格式化异常
     */
    private boolean matchExcelRow(Map<String, Object> excelRow, Map<String, List<CfgStacRepayDetailFields>> groupedCfgFields
            , StacEmailPayDetail emailPayDetail) throws ParseException {
        boolean flag = true;
        StringBuilder builder = new StringBuilder();
        for (String configId : groupedCfgFields.keySet()) {
            List<CfgStacRepayDetailFields> cfgContents = groupedCfgFields.get(configId);
            if (CollUtil.isEmpty(cfgContents)) {
                continue;
            }

            Object cellVal = null;
            for (String property : excelRow.keySet()) {
                //判断cfgContents对象里面是否有configContent=property的元素
                for (CfgStacRepayDetailFields cfgContent : cfgContents) {
                    if (cfgContent.getConfigContent().equals(property)) {
                        cellVal = excelRow.get(property);
                        //如果配置了必填但是未取到值，则返回异常
                        if (cfgContent.getRequired() == CommonConstants.NORMAL && ObjectUtil.isEmpty(cellVal)) {
                            flag = false;
                            log.error(com.ruoyi.common.core.utils.StringUtils.format("清账邮件数据抽取{}-{}值为空", configId, cfgContent.getConfigContent()));
                            builder.append(com.ruoyi.common.core.utils.StringUtils.format("未识别到必填字段{}-{};", configId, cfgContent.getConfigContent()));
                        }
                        break;
                    }
                }
            }

            if (ObjectUtil.isEmpty(cellVal)) {
                continue;
            }

            //RV单记账日期
            if ("jzdat".equals(configId)) {
                emailPayDetail.setJzdat(DateUtils.parseDate(cellVal.toString(), null, parsePatterns));
            }

            //付款总金额
            if ("fkzje".equals(configId)) {
                emailPayDetail.setFkzje(NumberUtil.toBigDecimal(cellVal.toString()));
            }

            //金税发票号
            if ("fph".equals(configId)) {
                emailPayDetail.setFph(Convert.toStr(cellVal));
            }

            //金税发票日期
            if ("fprq".equals(configId)) {
                emailPayDetail.setFprq(DateUtils.parseDate(cellVal));
            }

            //金税发票金额
            if ("fpje".equals(configId)) {
                emailPayDetail.setFpje(NumberUtil.toBigDecimal(cellVal.toString()));
            }
        }
        if (!builder.isEmpty()) {
            emailPayDetail.setStatus(StacConstant.AutoStacStatus.INVALID.getState());
            emailPayDetail.setStatusTxt(StacConstant.AutoStacStatus.INVALID.getName());
            emailPayDetail.setErrorMsg(builder.toString());
        }
        return flag;
    }

    private boolean isExcelFile(String mimeType) {
        return "application/vnd.ms-excel".equals(mimeType) || "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet".equals(mimeType);
    }

    private boolean isImage(String mimeType) {
        return mimeType.startsWith("image");
    }

    private boolean isPdfFile(String mimeType) {
        return "application/pdf".equals(mimeType);
    }


    private void initExcelDatePatterns() {
        List<SysDictData> dicList = redisService.getCacheObject(DictUtils.getCacheKey(StacConstant.AUTO_STAC_DATE_PATTERNS));
        if (CollUtil.isEmpty(dicList)) {
            return;
        }

        parsePatterns = dicList.stream().map(SysDictData::getDictValue).toArray(String[]::new);
    }

    /**
     * 移动邮件到指定文件夹
     *
     * @param mailMessage 邮件信息
     * @param mailHandled
     * @return
     */
    public boolean moveMailToTargetFolder(Message mailMessage, boolean mailHandled) {
        //邮件唯一标识
        String messageId = mailMessage.getId();
        //读取的邮箱
        String extractMailId = graphProperties.getExtractMailId();
        //已处理文件夹
        String targetFolder = graphProperties.getDoneFolderId();
        if (!mailHandled) {
            //异常文件夹
            targetFolder = graphProperties.getFailFolderId();
        }

        return graphUtil.moveMailToFolder(extractMailId, messageId, targetFolder);
    }

    /**
     * 获取邮件内容并作为.eml文件上传到s3
     *
     * @param mailMessage 邮件信息
     * @return s3 file key
     */
    public FileFormInfo saveMailAsFile(Message mailMessage) {
        FileFormInfo fileInfo = new FileFormInfo();
        try {
            //要读取的邮箱
            String extractMailId = graphProperties.getExtractMailId();
            //邮件唯一标识
            String messageId = mailMessage.getId();
            //邮箱主题
            String mailSubject = mailMessage.getSubject();
            //获取邮件MIME内容
            InputStream mailContentStream = graphUtil.getMailContentById(extractMailId, messageId);
            //mailSubject截取后面200个字符
            mailSubject = mailSubject.length() > 200 ? mailSubject.substring(0, 200) : mailSubject;
            String fileName = mailSubject + ".eml";
            MultipartFile multipartFile = new ByteArrayMultipartFile("file", fileName,
                    "message/rfc822", IOUtils.toByteArray(mailContentStream));
            R<SysFile> uploadRes = remoteFileService.upload(multipartFile);
            if (Constants.FAIL == uploadRes.getCode()) {
                return fileInfo;
            }
            IoUtil.close(mailContentStream);
            fileInfo.setFileKey(uploadRes.getData().getFileKey());
            fileInfo.setFileName(fileName);
            fileInfo.setFileType("eml");
            fileInfo.setFileSize(multipartFile.getSize());
        } catch (Exception e) {
            log.error("邮件作为.eml文件上传到s3异常,", e);
        }

        return fileInfo;
    }

}




