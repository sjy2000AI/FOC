
<template>
    <div class="app-container">
        <el-row :gutter="20">
            <el-col :span="4" :xs="24">
                <el-card class="box-card">
                    <div>
                        <div class="text-center">
                            <userAvatar :user="user" />
                        </div>
                        <ul class="list-group list-group-striped">
                            <li class="list-group-item">
                                <svg-icon icon-class="user" />用户账号
                                <div class="pull-right">{{ user.userName }}</div>
                            </li>
                            <li class="list-group-item">
                                <svg-icon icon-class="tree" />组织
                                <div class="pull-right" v-if="user.myDept">{{ user.myDept }} / {{ user.myTeam }}</div>
                            </li>
                            <li class="list-group-item">
                                <svg-icon icon-class="tree" />岗位
                                <div class="pull-right" v-if="postGroup">{{ postGroup }}</div>
                            </li>
                            <li class="list-group-item">
                                <svg-icon icon-class="peoples" />所属角色
                                <div class="pull-right">{{ roleGroup }}</div>
                            </li>
                            <li class="list-group-item">
                                <svg-icon icon-class="peoples" />服务时长
                                <div class="pull-right">{{ Math.round(user.serviceTime * 100)/100 }}年</div>
                            </li>
                            <li class="list-group-item">
                                <svg-icon icon-class="date" />创建日期
                                <div class="pull-right">{{ user.createTime }}</div>
                            </li>
                            <li class="list-group-item">
                                <svg-icon icon-class="date" />调休剩余
                                <div class="pull-right">{{dayAnnualLeave}}</div>
                            </li>
                            <li class="list-group-item">
                                <svg-icon icon-class="date" />年假剩余
                                <div class="pull-right">{{ dayCompensatoryLeave }}</div>
                            </li>
                        </ul>
                    </div>
                </el-card>
            </el-col>
            <el-col :span="20" :xs="24">
                <el-card>
                    <div slot="header" class="clearfix">
                        <span>个人中心</span>
                    </div>
                    <el-tabs v-model="activeTab">
                        <el-tab-pane label="基本资料" name="userinfo">
                            <userInfo :user="user" />
                        </el-tab-pane>
                        <el-tab-pane label="修改密码" name="resetPwd">
                            <resetPwd />
                        </el-tab-pane>
                        <el-tab-pane label="我的积分" name="mark">
                            <markInfo />
                        </el-tab-pane>
                    </el-tabs>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>

<script>
import userAvatar from "./userAvatar";
import userInfo from "./userInfo";
import resetPwd from "./resetPwd";
import markInfo from "./mark";
import { getUserProfile,getYear } from "@/api/system/user";

export default {
    name: "Profile",
    components: { userAvatar, userInfo, resetPwd ,markInfo},
    data() {
        return {
            user: {},
            roleGroup: {},
            postGroup: {},
            dayAnnualLeave:'',
            dayCompensatoryLeave:'',
            activeTab: "userinfo",
        };
    },
    created() {
        getYear().then(response =>{
            if (response.rows && response.rows[0]) {
                this.dayAnnualLeave = response.rows[0].bnxzjb;
                this.dayCompensatoryLeave = response.rows[0].bnyydx;
            }else{
                this.dayAnnualLeave = '0';
                this.dayCompensatoryLeave = '0';
            }
        })
        this.getUser();

    },
    methods: {
        getUser() {
            getUserProfile().then(response => {
                this.user = response.data;
                // console.log(response.data)
                this.roleGroup = response.roleGroup;
                this.postGroup = response.postGroup;
            });

        }

    }
};
</script>
