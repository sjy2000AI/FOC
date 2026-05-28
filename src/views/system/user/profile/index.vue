
<template>
    <div class="container">
        <!-- 个人信息区域 -->
        <div class="profile-header">
            <userAvatar :user="user" />
            <div class="additional-info">
                <div><strong>服务时长:</strong> {{ Math.round(user.serviceTime * 100)/100 }}年</div>
                <div><strong>创建时间:</strong> {{ user.createTime }}</div>
            </div>
            <div class="info">
                <div><strong>姓名:</strong> {{ user.nickName }}</div>
                <div v-if="user.myDept"><strong>部门:</strong> {{ user.myDept }} / {{ user.myTeam }}</div>
                <div v-if="postGroup"><strong>岗位:</strong> {{ postGroup }}</div>
                <div v-if="roleGroup">
                    <strong>角色:</strong>
                    <span v-if="typeof roleGroup === 'string' && roleGroup.length <= 15">{{ roleGroup }}</span>
                    <span v-else>{{ typeof roleGroup === 'string'? roleGroup.slice(0, 15) + '...' : roleGroup }}</span>
                </div>
            </div>
        </div>
        <div class="tabs">
            <div
                    v-for="(tab, index) in tabs"
                    :key="index"
                    :class="['tab', { active: activeTab === tab.id }]"
                    @click="showTab(tab.id)">
                {{ tab.label }}
            </div>
        </div>
        <div id="tab-content" class="tab-content">
            <div v-if="activeTab === 'basic-info'">
                <userInfo :user="user" />
            </div>
            <div v-if="activeTab === 'change-password'">
                <resetPwd />
            </div>
            <div v-if="activeTab === 'my-points'">
                <div class="cards">
                    <markInfo />
                </div>
            </div>
            <div v-if="activeTab === 'leave-balance'">
                <div class="cards">
                    <div class="card" style="width: 48%">
                        <img src="@/assets/images/login-banner.png">
                        <div class="content">调休剩余：{{ dayAnnualLeave }}</div>
                    </div>
                    <div class="card" style="width: 48%">
                        <img src="@/assets/images/login-banner.png">
                        <div class="content">年假剩余：{{ dayCompensatoryLeave }}</div>
                    </div>
                </div>
            </div>
            <div v-if="activeTab === 'my-job-qual'">
                <jobQualification :user="user" :post-group="postGroup" />
            </div>
            <div v-if="activeTab === 'electronic-file'">
                <filesInfo  :user="user" />
            </div>
        </div>
    </div>
</template>

<script>
import userAvatar from "./userAvatar";
import userInfo from "./userInfo";
import resetPwd from "./resetPwd";
import markInfo from "./mark";
import filesInfo from "./files";
import jobQualification from "./jobQualification";
import { getUserProfile,getYear } from "@/api/system/user";

export default {
    name: "Profile",
    components: { userAvatar,filesInfo, userInfo, resetPwd ,markInfo, jobQualification},
    data() {
        return {
            user: {},
            roleGroup: {},
            postGroup: {},
            dayAnnualLeave:'',
            dayCompensatoryLeave:'',
            tabs: [
                { id: 'basic-info', label: '基本资料' },
                { id: 'change-password', label: '修改密码' },
                { id: 'my-points', label: '我的积分' },
                { id: 'leave-balance', label: '休假剩余' },
                { id: 'my-job-qual', label: '我的岗位资质' }
            ],
            activeTab: 'basic-info',
        };
    },
    created() {
        getYear().then(response =>{
            if (response.rows && response.rows[0]) {
                this.dayAnnualLeave = response.rows[0].sytx;
                this.dayCompensatoryLeave = response.rows[0].synj;
            }else{
                this.dayAnnualLeave = '0';
                this.dayCompensatoryLeave = '0';
            }
        })
        this.getUser();

    },
    methods: {
        showTab(tabId) {
            this.activeTab = tabId;
        },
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
<style scoped>

.container {
    max-width: 1200px;
    margin: 0 auto;
    padding: 40px;
    background-color: white;
    border-radius: 8px;
    box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}
.profile-header {
    position: relative;
    display: flex;
    justify-content: center;
    align-items: center;
    border-bottom: 2px solid #ddd;
    padding-bottom: 20px;
    margin-bottom: 30px;
    height: 200px;
    overflow: hidden;
    box-shadow: 0 2px 4px rgba(0,0,0,0.1);
    background: #f2f3f5;
}

.profile-header::before {
    content: "";
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 50%;
    background: url('@/assets/images/background.jpeg') no-repeat center center;
    background-size: cover;
    z-index: 1;

}
.profile-header img {
    border-radius: 50%;
    width: 100px;
    height: 100px;
    margin-right: 20px;
    border: 2px solid #ddd;
    position: absolute;
    top: 50%;
    left: 8%;
    transform: translate(-50%, -50%);
    z-index: 1;
}
.profile-header .info {
    flex-wrap: wrap;
    gap: 20px;
    margin-left: 10%;
    margin-top: 10%;
    width: calc(100% - 352px);
}
.profile-header .info div {
    flex: 1 1 30%;
    box-sizing: border-box;
    padding: 1px;
    font-size: 15px;
    border-radius: 5px;
}
.tabs {
    display: flex;
    border-bottom: 2px solid #ddd;
    margin-bottom: 20px;
    box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}
.tabs .tab {
    flex: 1;
    text-align: center;
    padding: 12px 0;
    margin-right: 10px;
    border-radius: 8px 8px 0 0;
    background: linear-gradient(135deg, #ffffff, #f8f8f8);
    color: #555;
    cursor: pointer;
    transition: background-color 0.3s, color 0.3s, transform 0.3s;
}
.tabs .tab:hover {
    background-color: #f0f0f0;
    color: #000;
    transform: scale(1.05);
}
.tabs .tab.active {
    background-color: #ffffff;
    color: #007bff;
    border-bottom: 2px solid #007bff;
    box-shadow: inset 0 -3px 0 #007bff;
    transform: scale(1.05);
}
.tab-content {
    border: 1px solid #ddd;
    padding: 20px;
    border-radius: 0 0 8px 8px;
    background-color: #ffffff;
    box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}
.card {
    width: 30%;
    margin-left: 10px;
    display: flex;
    align-items: center;
    padding: 10px;
    margin-bottom: 10px;
    border: 1px solid #e4e4e4;
    border-radius: 5px;
    box-shadow: 0 2px 4px rgba(0,0,0,0.1);
    background-color: #ffffff;
}
.card img {
    width: 50px;
    height: 50px;
    margin-right: 15px;
}
.card .content {
    flex: 1;
}
.cards {
    width: 100%;
    display: flex;
    justify-content: center;
}
.additional-info {
    z-index: 1;
    position: absolute;
    top: 10px;
    right: 10px;
    color: white;
    padding: 10px;
    border-radius: 5px;
}
</style>