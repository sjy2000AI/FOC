package cn.wilmar.voucher.service;

import java.util.List;

public interface IWeiXinService {

    boolean sendTextCard(String toUser, String link, String content);

    boolean sendTextCard(List<String> toUsers, String link, String content);

    boolean sendText(String toUser, String content);

    boolean sendText(List<String> toUsers, String content);

}
