package com.ruoyi.common.core.utils;

import cn.hutool.core.collection.ListUtil;
import com.azure.identity.ClientSecretCredential;
import com.azure.identity.ClientSecretCredentialBuilder;
import com.microsoft.graph.models.Attachment;
import com.microsoft.graph.models.MailFolder;
import com.microsoft.graph.models.Message;
import com.microsoft.graph.models.MessageCollectionResponse;
import com.microsoft.graph.serviceclient.GraphServiceClient;
import com.microsoft.graph.users.item.messages.item.move.MovePostRequestBody;

import java.io.InputStream;
import java.util.List;

/**
 * Microsoft Graph API相关工具类
 *
 * @author zhouming
 * @date 2024年12月2日 18:08
 */
public class MicrosoftGraphUtil {

    private final GraphServiceClient graphClient;

    public MicrosoftGraphUtil(String clientId, String tenantId, String clientSecret, String... scopes) {
        //初始化graph service client
        ClientSecretCredential credential = new ClientSecretCredentialBuilder()
                .clientId(clientId)
                .tenantId(tenantId)
                .clientSecret(clientSecret)
                .build();
        this.graphClient = new GraphServiceClient(credential, scopes);
    }

    /**
     * 获取文件夹下邮件
     *
     * @param email 邮箱
     * @return 文件夹下邮件
     */
    public List<Message> getFolderMails(String email, String folderId, int size) {
        MessageCollectionResponse messageFolderResp = graphClient.users()
                .byUserId(email)
                .mailFolders()
                .byMailFolderId(folderId)
                .messages()
                .get(requestConfiguration -> {
                    requestConfiguration.queryParameters.select = new String[]{"id", "sender", "subject", "body", "bodyPreview", "sentDateTime", "hasAttachments", "webLink", "conversationId"};
                    requestConfiguration.queryParameters.top = size;
                    //使用Prefer: IdType="ImmutableId"头，保证唯一标识符id不变; 默认移动邮件时会改变
                    requestConfiguration.headers.add("Prefer", "IdType=\"ImmutableId\"");
                });
        if ((messageFolderResp == null) || messageFolderResp.getValue().isEmpty()) {
            return ListUtil.empty();
        }

        return messageFolderResp.getValue();
    }

    /**
     * 获取邮箱下某个文件夹的子文件夹
     *
     * @param email    邮箱
     * @param folderId 文件夹ID
     * @return: java.util.List<com.microsoft.graph.models.MailFolder>
     * @author: zhanliangliang
     * @time: 2025/3/6 14:57
     */
    public List<MailFolder> getMailFolders(String email, String folderId) {
        return graphClient.users()
                .byUserId(email)
                .mailFolders()
                .byMailFolderId(folderId)
                .childFolders()
                .get()
                .getValue();
    }

    /**
     * 获取邮件下附件
     *
     * @param email     邮箱
     * @param messageId 邮件ID
     * @return InputStream 邮件内容
     */
    public InputStream getMailContentById(String email, String messageId) {
        return graphClient.users()
                .byUserId(email)
                .messages()
                .byMessageId(messageId)
                .content()
                .get();
    }

    /**
     * 获取邮件下附件
     *
     * @param email     邮箱
     * @param messageId 邮件ID
     * @return List<Attachment>
     */
    public List<Attachment> getMailAttachById(String email, String messageId) {
        return graphClient.users()
                .byUserId(email)
                .messages()
                .byMessageId(messageId)
                .attachments()
                .get().getValue();
    }

    /**
     * 移动邮件到指定文件夹
     *
     * @param email     邮箱
     * @param messageId 邮件id
     * @return
     */
    public boolean moveMailToFolder(String email, String messageId, String destinationId) {
        MovePostRequestBody movePostRequestBody = new MovePostRequestBody();
        movePostRequestBody.setDestinationId(destinationId);
        Message movedMessage = graphClient.users()
                .byUserId(email)
                .messages()
                .byMessageId(messageId)
                .move()
                .post(movePostRequestBody);
        return movedMessage != null && StringUtils.isNotEmpty(movedMessage.getId());
    }

}
