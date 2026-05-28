package cn.wilmar.acrc.enums;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: TODO
 * @date 2025/3/10 14:00
 */
public enum MicrosoftMailEnum {

    AREA_ATTACHMENT("attachment", "邮件附件"),
    AREA_BODY("body", "邮件正文");

    private final String areaId;
    private final String areaName;

    MicrosoftMailEnum(String areaId, String areaName) {
        this.areaId = areaId;
        this.areaName = areaName;
    }

    public String getAreaId() {
        return areaId;
    }

    public String getAreaName() {
        return areaName;
    }

    public enum MailObjType {
        TYPE_EXCEL("excel", "Excel", new String[]{"attachment"}),
        TYPE_PDF("pdf", "PDF", new String[]{"attachment"}),
        TYPE_PICTURE("picture", "图片", new String[]{"attachment", "body"}),
        TYPE_CHAR("char", "文字", new String[]{"body"});

        private final String typeId;
        private final String typeName;

        private final String[] areaId;

        MailObjType(String typeId, String typeName, String[] areaId) {
            this.typeId = typeId;
            this.typeName = typeName;
            this.areaId = areaId;
        }

        //根据areaId获取MailObjType
        public static List<MailObjType> getMailObjTypeByAreaId(String areaId) {
            List<MailObjType> mailObjTypes = new ArrayList<>();
            for (MailObjType mailObjType : MailObjType.values()) {
                for (String mailAreaId : mailObjType.areaId) {
                    if (mailAreaId.equals(areaId)) {
                        mailObjTypes.add(mailObjType);
                    }
                }
            }
            return mailObjTypes;
        }

        public static String getValueById(String typeId) {
            for (MailObjType mailObjType : MailObjType.values()) {
                if (typeId.equals(mailObjType.getTypeId())) {
                    return mailObjType.getTypeName();
                }
            }
            return "";
        }

        public String getTypeId() {
            return typeId;
        }

        public String getTypeName() {
            return typeName;
        }
    }


}
