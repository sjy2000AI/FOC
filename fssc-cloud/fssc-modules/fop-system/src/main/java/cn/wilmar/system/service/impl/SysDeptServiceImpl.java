package cn.wilmar.system.service.impl;

import cn.wilmar.system.domain.vo.TreeSelect;
import cn.wilmar.system.mapper.SysDeptMapper;
import cn.wilmar.system.mapper.SysRoleMapper;
import cn.wilmar.system.service.ISysDeptService;
import com.ruoyi.common.core.constant.UserConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.text.Convert;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datascope.annotation.DataScope;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.domain.fop.FopSysDept;
import com.ruoyi.system.api.domain.fop.FopSysRole;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 部门管理 服务实现
 *
 * @author ruoyi
 */
@Service
public class SysDeptServiceImpl implements ISysDeptService
{
    @Autowired
    private SysDeptMapper deptMapper;

    @Autowired
    private SysRoleMapper roleMapper;

    @Override
    public FopSysDept getDeptByName(String deptName) {
        return deptMapper.getDeptByName(deptName);
    }

    /**
     * 查询部门管理数据
     *
     * @param dept 部门信息
     * @return 部门信息集合
     */
    @Slave
    @Override
    @DataScope(deptAlias = "d")
    public List<FopSysDept> selectDeptList(FopSysDept dept)
    {
        return deptMapper.selectDeptList(dept);
    }
    /**
     * 查询会议待办部门管理数据
     *
     * @param dept 部门信息
     * @return 部门信息集合
     */
    @Override
    public List<FopSysDept> selectDeptListMeeting(FopSysDept dept)
    {
        return deptMapper.selectDeptListMeeting(dept);
    }
    /**
     * 查询部门树结构信息
     *
     * @param dept 部门信息
     * @return 部门树信息集合
     */
    @Slave
    @Override
    public List<TreeSelect> selectDeptTreeList(FopSysDept dept)
    {
        List<FopSysDept> depts = SpringUtils.getAopProxy(this).selectDeptList(dept);
        return buildDeptTreeSelect(depts);
    }

    /**
     * 查询会议待办部门树结构信息
     *
     * @param dept 部门信息
     * @return 部门树信息集合
     */
    @Override
    public List<TreeSelect> selectDeptTreeListMeeting(FopSysDept dept)
    {
        List<FopSysDept> depts = SpringUtils.getAopProxy(this).selectDeptListMeeting(dept);
        return buildDeptTreeSelect(depts);
    }

    /**
     * 构建前端所需要树结构
     *
     * @param depts 部门列表
     * @return 树结构列表
     */
    @Slave
    @Override
    public List<FopSysDept> buildDeptTree(List<FopSysDept> depts)
    {
        List<FopSysDept> returnList = new ArrayList<FopSysDept>();
        List<Long> tempList = depts.stream().map(FopSysDept::getDeptId).collect(Collectors.toList());
        for (FopSysDept dept : depts)
        {
            // 如果是顶级节点, 遍历该父节点的所有子节点
            if (!tempList.contains(dept.getParentId()))
            {
                recursionFn(depts, dept);
                returnList.add(dept);
            }
        }
        if (returnList.isEmpty())
        {
            returnList = depts;
        }
        return returnList;
    }

    /**
     * 构建前端所需要下拉树结构
     *
     * @param depts 部门列表
     * @return 下拉树结构列表
     */
    @Slave
    @Override
    public List<TreeSelect> buildDeptTreeSelect(List<FopSysDept> depts)
    {
        List<FopSysDept> deptTrees = buildDeptTree(depts);
        return deptTrees.stream().map(TreeSelect::new).collect(Collectors.toList());
    }

    /**
     * 根据角色ID查询部门树信息
     *
     * @param roleId 角色ID
     * @return 选中部门列表
     */
    @Slave
    @Override
    public List<Long> selectDeptListByRoleId(Long roleId)
    {
        FopSysRole role = roleMapper.selectRoleById(roleId);
        return deptMapper.selectDeptListByRoleId(roleId, role.isDeptCheckStrictly());
    }

    /**
     * 根据部门ID查询信息
     *
     * @param deptId 部门ID
     * @return 部门信息
     */
    @Slave
    @Override
    public FopSysDept selectDeptById(Long deptId)
    {
        return deptMapper.selectDeptById(deptId);
    }

    /**
     * 根据ID查询所有子部门（正常状态）
     *
     * @param deptId 部门ID
     * @return 子部门数
     */
    @Slave
    @Override
    public int selectNormalChildrenDeptById(Long deptId)
    {
        return deptMapper.selectNormalChildrenDeptById(deptId);
    }

    /**
     * 是否存在子节点
     *
     * @param deptId 部门ID
     * @return 结果
     */
    @Override
    public boolean hasChildByDeptId(Long deptId)
    {
        int result = deptMapper.hasChildByDeptId(deptId);
        return result > 0;
    }

    /**
     * 查询部门是否存在用户
     *
     * @param deptId 部门ID
     * @return 结果 true 存在 false 不存在
     */
    @Override
    public boolean checkDeptExistUser(Long deptId)
    {
        int result = deptMapper.checkDeptExistUser(deptId);
        return result > 0;
    }

    /**
     * 校验部门名称是否唯一
     *
     * @param dept 部门信息
     * @return 结果
     */
    @Override
    public boolean checkDeptNameUnique(FopSysDept dept)
    {
        Long deptId = StringUtils.isNull(dept.getDeptId()) ? -1L : dept.getDeptId();
        FopSysDept info = deptMapper.checkDeptNameUnique(dept.getDeptName(), dept.getParentId());
        if (StringUtils.isNotNull(info) && info.getDeptId().longValue() != deptId.longValue())
        {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验部门是否有数据权限
     *
     * @param deptId 部门id
     */
    @Override
    public void checkDeptDataScope(Long deptId)
    {
        if (!FopSysUser.isAdmin(FopSecurityUtils.getUserId()))
        {
            FopSysDept dept = new FopSysDept();
            dept.setDeptId(deptId);
            List<FopSysDept> depts = SpringUtils.getAopProxy(this).selectDeptList(dept);
            if (StringUtils.isEmpty(depts))
            {
                throw new ServiceException("没有权限访问部门数据！");
            }
        }
    }

    /**
     * 新增保存部门信息
     *
     * @param dept 部门信息
     * @return 结果
     */
    @Override
    public int insertDept(FopSysDept dept)
    {
        FopSysDept info = deptMapper.selectDeptById(dept.getParentId());
        // 如果父节点不为正常状态,则不允许新增子节点
        if (!UserConstants.DEPT_NORMAL.equals(info.getStatus()))
        {
            throw new ServiceException("部门停用，不允许新增");
        }
        dept.setAncestors(info.getAncestors() + "," + dept.getParentId());

        /**
         * 所有架构标识：j，g，b，z
         */
        //设置架构标识
        if (info.getTag() == null || info.getTag() == ""){  //无上级，为集团
            dept.setTag("j");
        }
        else if("j".equals(info.getTag())){  //上级为集团
            dept.setTag("g");
        }
        else if("g".equals(info.getTag())) {    //上级为公司
            dept.setTag("b");
        }
        else if("b".equals(info.getTag())){     //上级为部门
            dept.setTag("z");
        }
        //设置父部门名称
        if(info != null){
            dept.setParentName(info.getDeptName());
        }

        return deptMapper.insertDept(dept);
    }

    /**
     * 修改保存部门信息
     *
     * @param dept 部门信息
     * @return 结果
     */
    @Override
    public int updateDept(FopSysDept dept)
    {
        FopSysDept newParentDept = deptMapper.selectDeptById(dept.getParentId());
        FopSysDept oldDept = deptMapper.selectDeptById(dept.getDeptId());
        if (StringUtils.isNotNull(newParentDept) && StringUtils.isNotNull(oldDept))
        {
            String newAncestors = newParentDept.getAncestors() + "," + newParentDept.getDeptId();
            //设置父部门名称
            if(newParentDept != null){
                dept.setParentName(newParentDept.getDeptName());
            }

            String oldAncestors = oldDept.getAncestors();
            dept.setAncestors(newAncestors);
            updateDeptChildren(dept.getDeptId(), newAncestors, oldAncestors);
        }

        int result = deptMapper.updateDept(dept);
        if (UserConstants.DEPT_NORMAL.equals(dept.getStatus()) && StringUtils.isNotEmpty(dept.getAncestors())
                && !StringUtils.equals("0", dept.getAncestors()))
        {
            // 如果该部门是启用状态，则启用该部门的所有上级部门
            updateParentDeptStatusNormal(dept);
        }
        return result;
    }

    /**
     * 修改该部门的父级部门状态
     *
     * @param dept 当前部门
     */
    private void updateParentDeptStatusNormal(FopSysDept dept)
    {
        String ancestors = dept.getAncestors();
        Long[] deptIds = Convert.toLongArray(ancestors);
        deptMapper.updateDeptStatusNormal(deptIds);
    }

    /**
     * 修改子元素关系
     *
     * @param deptId 被修改的部门ID
     * @param newAncestors 新的父ID集合
     * @param oldAncestors 旧的父ID集合
     */
    public void updateDeptChildren(Long deptId, String newAncestors, String oldAncestors)
    {
        List<FopSysDept> children = deptMapper.selectChildrenDeptById(deptId);
        for (FopSysDept child : children)
        {
            child.setAncestors(child.getAncestors().replaceFirst(oldAncestors, newAncestors));
        }
        if (children.size() > 0)
        {
            deptMapper.updateDeptChildren(children);
        }
    }

    /**
     * 删除部门管理信息
     *
     * @param deptId 部门ID
     * @return 结果
     */
    @Override
    public int deleteDeptById(Long deptId)
    {
        return deptMapper.deleteDeptById(deptId);
    }

    @Override
    public Map<String, String> getAllDeptName(Long deptId) {
        Map<String,String > resMap = new HashMap<>();
        FopSysDept dept = deptMapper.selectDeptById(deptId);
        if ("z".equals(dept.getTag())){ //组级别
//            user.setMyTeam(dept.getDeptName()); //设置我的组?
            resMap.put("myTeam",dept.getDeptName());
            FopSysDept parent = deptMapper.selectDeptById(dept.getParentId());
//            user.setMyDept(parent.getDeptName());  //设置我的部门
            resMap.put("myDept",parent.getDeptName());
            FopSysDept company = deptMapper.selectDeptById(parent.getParentId());
//            user.setMyCompany(company.getDeptName());  //设置我的公司
            resMap.put("myCompany",company.getDeptName());
        }
        else if("b".equals(dept.getTag())) {    //“部门”级别
            resMap.put("myTeam",null);
//            user.setMyDept(dept.getDeptName()); //设置我的部门
            resMap.put("myDept",dept.getDeptName());
            FopSysDept company = deptMapper.selectDeptById(dept.getParentId());
//            user.setMyCompany(company.getDeptName());   //设置我的公司
            resMap.put("myCompany",company.getDeptName());
        }
        else if("g".equals(dept.getTag())){ //"公司"级别
            resMap.put("myDept",null);
            resMap.put("myTeam",null);
//            user.setMyCompany(dept.getDeptName());  //设置我的公司
            resMap.put("myCompany",dept.getDeptName());
        }
        else{
            //do nothing
        }
        return resMap;
    }

    /**
     * 递归列表
     */
    private void recursionFn(List<FopSysDept> list, FopSysDept t)
    {
        // 得到子节点列表
        List<FopSysDept> childList = getChildList(list, t);
        t.setChildren(childList);
        for (FopSysDept tChild : childList)
        {
            if (hasChild(list, tChild))
            {
                recursionFn(list, tChild);
            }
        }
    }

    /**
     * 得到子节点列表
     */
    private List<FopSysDept> getChildList(List<FopSysDept> list, FopSysDept t)
    {
        List<FopSysDept> tlist = new ArrayList<FopSysDept>();
        Iterator<FopSysDept> it = list.iterator();
        while (it.hasNext())
        {
            FopSysDept n = (FopSysDept) it.next();
            if (StringUtils.isNotNull(n.getParentId()) && n.getParentId().longValue() == t.getDeptId().longValue())
            {
                tlist.add(n);
            }
        }
        return tlist;
    }

    /**
     * 判断是否有子节点
     */
    private boolean hasChild(List<FopSysDept> list, FopSysDept t)
    {
        return getChildList(list, t).size() > 0 ? true : false;
    }
}
