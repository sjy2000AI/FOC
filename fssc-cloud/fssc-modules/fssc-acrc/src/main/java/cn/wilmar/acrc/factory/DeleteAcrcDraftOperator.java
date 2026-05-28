package cn.wilmar.acrc.factory;

import java.util.List;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.factory
 * @description: 删除草稿操作
 * @author: guofeng5
 * @createAt: 2024-05-15 11:22
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-05-15 11:22
 * @comments: 删除草稿操作
 * @version: V1.0
 */
public interface DeleteAcrcDraftOperator {
    /**
     * 删除草稿操作
     * @param: 业务单号
     * @return: boolean
     * @author: guof
     * @Date: 2024-05-15 11:22
     */
    boolean deleteAcrcDraft(List<String> busIdList);
}
