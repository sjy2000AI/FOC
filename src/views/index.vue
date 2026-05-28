<template>
  <div class="app-container home" style="background-color: #f6f6f6">
    <!--顶部四块卡片 1-->
    <el-row :gutter="12" class="row-flex">
      <el-col :span="6" style="position: relative">
        <el-card
            shadow="hover"
            class="card blue no_border"
            @click="toRouter('/work/mywork/myTodo/epmpending')"
        >
          <div class="card-content">
            <img
                src="../../src/assets/images/fop/normal_u132.png"
                width="64"
                height="64"
            />
            <div class="card-content-right">
              <p>
                <span class="card-content-number">{{ cardNum.workPendNum }}</span>
                <span class="card-content-number-desc"> 个</span>
              </p>
              <span class="card-content-desc">作业待办数</span>
            </div>
          </div>
          <div class="blue-bg"></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card
            shadow="hover"
            class="card yellow no_border"
            @click="toRouter('/work/mywork/myTodo/noepmpending/worklist')"
        >
          <div class="card-content">
            <img
                src="../../src/assets/images/fop/normal_u133.png"
                width="64"
                height="64"
            />
            <div class="card-content-right">
              <span class="card-content-number">{{ cardNum.noworkPendNum }}</span>
              <span class="card-content-number-desc"> 个</span>
              <br />
              <span class="card-content-desc">非作业待办数</span>
            </div>
          </div>
          <div class="yellow-bg"></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="card orange no_border">
          <div class="card-content">
            <img
                src="../../src/assets/images/fop/normal_u322.png"
                width="64"
                height="64"
            />
            <div class="card-content-right">
              <span class="card-content-number">{{ cardNum.otherPendNum }}</span>
              <span class="card-content-number-desc"> 个</span>
              <br />
              <span class="card-content-desc">其他待办数</span>
            </div>
          </div>
          <div class="orange-bg"></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="card-wide-area white" @click="toRouter('/user/profile')">
          <div class="card-content">
            <div class="card-content-left">
              <el-image :src="avatar" class="card-content-icon" />
            </div>
            <div class="card-content-right">
              <span class="card-content-right-title">{{
                  user.nickName ? user.nickName : '暂无姓名'
                }}</span>
              <br />
              <span class="card-content-right-desc">{{
                  user.myDept ? user.myDept : '暂无部门'
                }}</span>
              <br />
              <span class="card-content-right-desc">{{
                  user.postStr ? user.postStr : '暂无岗位'
                }}</span>
              <br />
              <span class="card-content-right-desc">{{
                  user.serviceTime ? Math.round(user.serviceTime * 100) / 100 + '年' : '暂无服务时间'
                }}</span>
              <br />
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="12" class="row-flex section">
      <el-col :span="18">
        <!--消息提醒-->
        <el-card shadow="never" class="card_height_2 no_border">
          <template #header>
            <div class="flex justify-between h-3">
              <span class="card-title">消息通知</span>
              <el-link
                  type="primary"
                  :underline="false"
                  style="float: right"
                  @click="toRouter('/announce/notice')"
              >查看更多</el-link
              >
            </div>
          </template>
          <el-skeleton :loading="loading" animated>
            <sub-notice></sub-notice>
          </el-skeleton>
        </el-card>
        <!--日程管理-->
        <el-card shadow="never" style="height: 616px" class="section no_border">
          <template #header>
            <div class="flex justify-between h-3">
              <span class="card-title">日程管理</span>
            </div>
          </template>
          <el-skeleton :loading="loading" animated>
            <MyFullCalendar></MyFullCalendar>
          </el-skeleton>
        </el-card>
      </el-col>

      <!--快捷入口-->
      <el-col :span="6">
        <!--外链系统-->
        <el-card shadow="never" class="card_height_2 no_border">
          <template #header>
            <div>
              <span class="card-title">外链系统</span>
              <el-link
                  type="primary"
                  :underline="false"
                  style="float: right"
                  @click="handleClickWaiLian"
              >管理</el-link
              >
            </div>
          </template>
          <el-skeleton :loading="loading" animated>
            <el-row :gutter="5" type="flex" justify="start" align="middle" style="padding: 10px">
              <el-col
                  v-for="(item, index) in links.slice(0, 12)"
                  :key="index"
                  :span="6"
                  style="margin: 2px 0 2px 0"
              >
                <el-card shadow="hover" @click="goTarget(item.url)" class="wl_card">
                  <div class="wl_card_icon">
                    <el-image :src="getImageUrl(item.img)" :fit="'fill'" style="width: 40px">
                      <template #placeholder>
                        <div class="image-slot">
                          <el-image :src="getDefaultImageUrl()" style="width: 40px"></el-image>
                        </div>
                      </template>
                    </el-image>
                  </div>
                  <div class="wl_card_text">
                    {{ item.name }}
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </el-skeleton>
        </el-card>
        <!--快捷菜单-->
        <el-card shadow="never" class="section card_height_3 no_border">
          <template #header>
            <div class="flex justify-between h-3">
              <span class="card-title">快捷页面</span>
              <el-link
                  type="primary"
                  :underline="false"
                  style="float: right"
                  @click="handleClickKuaiJie"
              >管理</el-link
              >
            </div>
          </template>
          <el-skeleton :loading="loading" animated>
            <el-row :gutter="5" type="flex" justify="start" align="middle" style="padding: 20px">
              <el-col v-for="item in projects" :span="6" style="margin: 2px 0 2px 0">
                <el-card shadow="hover" @click="toRouter(item.url)" class="kj_card">
                  <div class="kj_card_icon">
                    <svg-icon :icon-class="item.icon" style="margin-top: 10px" />
                  </div>
                  <div class="kj_card_text">
                    {{ item.name }}
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </el-skeleton>
        </el-card>
        <!--其他模块-->
        <el-affix :offset="120">
          <el-card shadow="never" style="height: 302px" class="section no_border">
            <template #header>
              <div class="flex justify-between h-3">
                <span class="card-title">便利贴</span>
                <el-link type="primary" :underline="false" style="float: right" @click="saveTips"
                >保存</el-link
                >
              </div>
            </template>
            <el-skeleton :loading="loading" animated>
              <sub-editor :min-height="200" v-model="tip"></sub-editor>
            </el-skeleton>
          </el-card>
        </el-affix>
      </el-col>
    </el-row>

    <!--外链系统-管理界面-->
    <el-dialog v-model="showWaiLian" width="800" draggable destroy-on-close>
      <template #title>
        <span class="drawer-title">{{ '外链系统管理台' }}</span>
      </template>
      <wai-lian-transfer @is-commit="handleIsCommit"></wai-lian-transfer>
    </el-dialog>

    <!--快捷页面-管理界面-->
    <el-dialog v-model="showKuaiJie" width="800" draggable destroy-on-close>
      <template #title>
        <span class="drawer-title">{{ '快捷页面管理台' }}</span>
      </template>
      <kuai-jie-transfer @is-commit="handleIsCommit"></kuai-jie-transfer>
    </el-dialog>
    <el-dialog v-model="entity" width="450px" style="padding: 2px;margin-top: -50px">
      <div style="position: relative; width: 100%; height: 100%;">
        <img src="../assets/images/entry1.jpeg" alt="" style="width: 100%; height: 100%;margin-top:-25px;">
        <div style="position: absolute; top: 21px; left: 39%; font-size: 23px; font-weight: bold;color: rgba(249, 252, 61)">
          {{year}}
        </div>
        <div style="position: absolute; top: 155px; left: 91px; font-size: 18px;color: rgba(249, 252, 61)">
          {{year}}
        </div>
        <div style="position: absolute; top: 12%; left: 10%; font-size: 22px; font-weight: bold;color: rgba(249, 252, 61)">
          亲爱的{{nickname}}：
        </div>
        <div style="position: absolute; top: 57%; right: 8%; font-size: 15px; font-weight: bold;color: rgba(249, 252, 61)">
          {{formattedDate}}
        </div>
      </div>
      <el-button @click="enteryClick" type="primary" plain style="margin-left: 322px;margin-top: 5px;" >不再提示</el-button>
    </el-dialog>
    <el-dialog v-model="entityLess" width="450px" style="margin-top: -50px">
      <div style="position: relative; width: 100%; height: 100%;">
        <img src="../assets/images/entry1.jpeg" alt="" style="width: 100%; height: 100%;margin-top:-25px;">
        <div style="position: absolute; top: 21px; left: 41%; font-size: 23px; font-weight: bold;color: rgba(249, 252, 61)">
          {{year}}
        </div>
        <div style="position: absolute; top: 157px; left: 97px; font-size: 19px;color: rgba(249, 252, 61)">
          {{year}}
        </div>
        <div style="position: absolute; top: 12%; left: 10%; font-size: 22px; font-weight: bold;color: rgba(249, 252, 61)">
          亲爱的{{nickname}}：
        </div>
        <div style="position: absolute; top: 57%; right: 8%; font-size: 15px; font-weight: bold;color: rgba(249, 252, 61)">
          {{formattedDate}}
        </div>
      </div>
      <el-button @click="enteryClick" type="primary" plain style="margin-left:322px;margin-top: 5px;" >不再提示</el-button>
    </el-dialog>
    <el-dialog v-model="birthday" width="450px" style="padding: 10px;margin-top: 10px">
      <div style="position: relative; width: 100%; height: 100%;">
        <img src="@/assets/images/birthday.jpeg" alt="" style="width: 100%; height: 100%;margin-top:-30px;">
        <div style="position: absolute; top: 6%; left: 10%; font-size: 40px; font-weight: bold; background: linear-gradient(45deg, #FFD700, #ff9900); -webkit-background-clip: text; color: transparent;">
          {{nickname}}
        </div>
      </div>
      <el-button @click="birthdayClick" type="primary" plain style="margin-left: 300px;margin-top: 5px;">不再提示</el-button>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 1.import
 */
import { getUserProfile,birthdayClicks,enteryClicks } from '@/api/system/user'
import router from '@/router'
import { onMounted, reactive } from 'vue'
import useUserStore from '@//store/modules/user'
import MyFullCalendar from '@/components/MyFullCalendar/index.vue'
import SubNotice from '@//views/system/notice/SubNotice.vue'
import { listMenu } from '@/api/system/menu'
import KuaiJieTransfer from '@//components/TreeTransfer/KuaiJieTransfer.vue'
import { getCardNum, getFast } from '@//api/system'
import WaiLianTransfer from '@//components/TreeTransfer/WaiLianTransfer.vue'
import { getOut } from '@//api/system/systemInfo'
import SubEditor from '@//components/Editor/SubEditor.vue'
import SvgIcon from '@//components/SvgIcon/index.vue'
import {listEpmpendingflow} from '@//api/work/epmpendingflow'
const formattedDate = computed(() => {
  const date = new Date();
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${year}年${month}月${day}日`;
});
/**
 * 2.变量
 */
// 版本号
const birthday = ref(false)
const entity = ref(false)
const entityLess = ref(false)
const version = ref('1.8.0')
const user = ref({
  nickName: null,
  userCode: null,
  myDept: null,
  myTeam: null,
  postStr: null,
  serviceTime: null
})
const nickname =ref('')
const year =ref('')
const postGroup = ref(null)
const roleGroup = ref(null)
//用户最后登录时间
const latestLogin = ref(null)
//骨架加载
const loading = ref(true)
const userStore = useUserStore()
const avatar = ref(userStore.avatar)
const options = reactive({
  img: userStore.avatar, // 裁剪图片的地址
  autoCrop: true, // 是否默认生成截图框
  autoCropWidth: 200, // 默认生成截图框宽度
  autoCropHeight: 200, // 默认生成截图框高度
  fixedBox: true, // 固定截图框大小 不允许改变
  outputType: 'png', // 默认生成截图为PNG格式
  previews: {} //预览数据
})
const projects = ref([])
const links = ref([])
const today = ref(null)
//是否展示快捷操作-管理界面
const showKuaiJie = ref(false)
//是否展示外链系统-管理界面
const showWaiLian = ref(false)
//菜单树列表
const menuList = ref([])
const { proxy } = getCurrentInstance()
//用户对应的快捷操作
const fastProjects = ref([])
//便利贴内容
const tip = ref(
    '<blockquote><em style="color: rgb(136, 136, 136);">可录入您的工作提醒</em></blockquote>'
)
const cardNum = reactive({
  workPendNum: 0,
  noworkPendNum: 0,
  otherPendNum: 0
})

/**
 * 方法
 */
function getImageUrl(name) {
  console.log('注意！', name)
  //     return new URL(`../assets/blogPhotos/${name}.jpg`, import.meta.url).href;
  return new URL(`../assets/images/WaiLian/${name}.png`, import.meta.url).href
}
function getDefaultImageUrl() {
  const name = 'defaultSystem'
  return new URL(`../assets/images/WaiLian/${name}.png`, import.meta.url).href
}

function goTarget(href) {
  window.open(href, '_blank')
}
function birthdayClick() {
  birthday.value=false
  birthdayClicks(1)
}
function enteryClick() {
  entity.value = false
  entityLess.value = false
  enteryClicks(1)
}
//获取用户信息
function getUser() {
  getUserProfile().then((response) => {
    let currentDate = new Date();
    let currentYear = currentDate.getFullYear();
    let currentMonth = currentDate.getMonth() + 1;
    let currentDay = currentDate.getDate();
    user.value = response.data //用户主要信息
    let birthdayMonth = new Date(user.value.birthday).getMonth() + 1;
    let birthdayDay = new Date(user.value.birthday).getDate();
    if (currentMonth == birthdayMonth && currentDay == birthdayDay && user.value.birthdayFlag == '0') {
      birthday.value=true
    }else if(currentMonth !== birthdayMonth && currentDay !== birthdayDay) {
      birthday.value=false
      birthdayClicks(0)
    }else {
      birthday.value=false
    }
    let entryDayYear = new Date(user.value.entryDay).getFullYear();
    let entryDayMonth = new Date(user.value.entryDay).getMonth() + 1;
    let entryDayDay = new Date(user.value.entryDay).getDate();
    let difference = currentYear - entryDayYear;
    if (currentMonth === entryDayMonth && currentDay === entryDayDay && user.value.entryFlag == '0' && difference>=10) {
      entity.value=true
    } else if (currentMonth === entryDayMonth && currentDay === entryDayDay && user.value.entryFlag == '0' && difference<10) {
      entityLess.value=true
    }else if(currentMonth !== entryDayMonth && currentDay !== entryDayDay) {
      entity.value=false
      entityLess.value=false
      enteryClicks(0)
    }else {
      entity.value=false
      entityLess.value=false
    }
    year.value=difference
    nickname.value=user.value.nickName
    roleGroup.value = response.postGroup
    postGroup.value = response.roleGroup
    latestLogin.value = response.latestLogin
    loading.value = false
  })
}
//路由跳转
function toRouter(url) {
  router.push({
    path: url
  })
}

/**
 * 初始执行
 */
getUser()
// 获取当前日期
var date = new Date()
var nowMonth = date.getMonth() + 1
var strDate = date.getDate()
if (nowMonth >= 1 && nowMonth <= 9) {
  nowMonth = '0' + nowMonth
}
if (strDate >= 0 && strDate <= 9) {
  strDate = '0' + strDate
}
today.value = date.getFullYear() + '年' + nowMonth + '月' + strDate + '日'

/** 查询菜单列表 */
const queryParams = ref({
  menuName: undefined,
  visible: undefined
})
function getMenuList() {
  listMenu(queryParams.value).then((response) => {
    menuList.value = proxy.handleTree(response.data, 'menuId')
    // console.log("menuList: ",menuList.value);
  })
}

//点击快捷操作的“管理”
function handleClickKuaiJie() {
  getMenuList()
  showKuaiJie.value = true
}

//点击外链系统的“管理”
function handleClickWaiLian() {
  showWaiLian.value = true
}

function saveTips() {
  // console.log(tip.value);
}

function initGetFast() {
  projects.value = []
  //获取当前用户的快捷菜单
  getFast().then((response) => {
    let fastMenuList = response.data
    for (let i = 0; i < fastMenuList.length; i++) {
      projects.value.push({
        name: fastMenuList[i].menuName,
        url: fastMenuList[i].urlPath,
        icon: fastMenuList[i].icon
      })
    }
    // console.log("projects:",projects.value)
  })
}

function initGetOut() {
  links.value = []
  //获取当前用户的外链系统
  getOut().then((response) => {
    let outList = response.data
    outList.forEach((item) => {
      links.value.push({
        name: item.sysName,
        url: item.systemUrl,
        img: item.remark
      })
    })
    // console.log("links",links.value);
  })
}

function initGetCardNum() {
  //获取用户的非作业待办数量
  getCardNum().then((response) => {
    if (response.code === 200) {
      cardNum.noworkPendNum = response.data.noworkPendNum
      cardNum.otherPendNum = response.data.otherPendNum
    }
  })
  // 获取作业待办数量
  listEpmpendingflow().then((response) => {
    cardNum.workPendNum = response.total
  })
}

// 组件调用结束后执行的方法
const handleIsCommit = (data) => {
  // console.log('handleIsCommit方法被执行, ', data)
  // 更新外链系统与快捷菜单的数据
  initGetFast()
  initGetOut()
  showWaiLian.value = false
  showKuaiJie.value = false
}

onMounted(() => {
  initGetFast()
  initGetOut()
  initGetCardNum()
})
</script>

<style scoped lang="scss">
@import 'index';

.card {
  height: 132px;
  border-radius: 10px;
  box-sizing: border-box;
  padding: 34px 5px 34px 32px;
  cursor: pointer;
  position: relative;

  .card-content {
    display: flex;

    &-right {
      margin-left: 18px;

      .card-content-number {
        font-weight: 650;
        color: #ffffff;
        text-align: left;
        line-height: 36px;
        font-size: 40px;
      }
      .card-content-number-desc {
        font-weight: 650;
        color: #ffffff;
        text-align: left;
        line-height: normal;
        font-size: 14px;
      }

      .card-content-desc {
        color: #ffffff;
        text-align: left;
        line-height: 19px;
        font-size: 14px;
        display: inline-block;
        margin-top: 5px;
      }
    }
  }
}

.card-wide-area {
  height: 132px;
  border-radius: 10px;
  box-sizing: border-box;
  padding: 0 5px 0 0;
  position: relative;
  cursor: pointer;

  .card-content {
    .card-content-left {
      background-image: url('@/assets/images/profile-bg.png');
      width: 128px;
      height: calc(100% + 3px);
      position: absolute;
      border-radius: 4px;
      margin-top: -3px;

      .card-content-icon {
        width: 70px;
        height: 70px;
        border-radius: 50%;
        top: 50%;
        left: 50%;
        transform: translate(-50%, -50%);
      }
    }

    .card-content-right {
      margin-left: 128px;
      padding: 24px;
      .card-content-right-title {
        font-weight: 650;
        color: #333333;
        line-height: 16px;
        font-size: 16px;
        margin-bottom: 12px;
        display: inline-block;
      }
      .card-content-right-desc {
        color: #999999;
        line-height: 12px;
        font-size: 12px;
        margin-bottom: 5px;
        display: inline-block;
      }
    }
  }
}

.section {
  border-radius: 10px;
  margin-top: 12px;
}

.on-top {
  z-index: 99;
}

:deep(.el-card__body) {
  height: 100%;
  padding: 0 !important;
}
.blue {
  background-image: linear-gradient(-180deg, #8ab6fe 0%, #6aa5fb 100%);
  position: relative;
}

.blue-bg {
  background-image: url('@/assets/images/fop/normal_u330.png');
  background-repeat: no-repeat;
  width: 100%;
  height: 100%;
  position: absolute;
  top: 0;
  right: 0;
  width: 177px;
  height: 132px;
}
.yellow {
  background-image: linear-gradient(-180deg, #bf95fe 0%, #b467fb 100%);
}

.yellow-bg {
  background-image: url('@/assets/images/fop/normal_u331.png');
  background-repeat: no-repeat;
  width: 177px;
  height: 132px;
  position: absolute;
  top: 0;
  right: 0;
}

.orange {
  background-image: linear-gradient(-180deg, #ffb661 0%, #ff9446 100%);
}
.orange-bg {
  background-image: url('@/assets/images/fop/normal_u332.png');
  background-repeat: no-repeat;
  width: 177px;
  height: 132px;
  position: absolute;
  top: 0;
  right: 0;
}
.white {
  background-color: #ffffff;
}
.drawer-title {
  font-weight: bold;
  font-size: 16px;
  color: #000000;
}
.card_height_1 {
}
.card_height_2 {
  border-radius: 10px;
  height: 350px;
}
.card_height_3 {
  border-radius: 10px;

  height: 302px;
}
.wl_card {
  height: 90px;
  cursor: pointer;
  border: 0;
  border-radius: 5px;
  .wl_card_icon {
    width: 100%;
    height: 45px;
    margin-top: 10px;
    display: flex;
    justify-content: center;
    align-items: center;
  }
  .wl_card_text {
    width: 100%;
    text-align: center;
  }
}
.kj_card {
  height: 70px;
  cursor: pointer;
  border: 0;
  border-radius: 5px;
  .kj_card_icon {
    width: 100%;
    height: 32px;
    display: flex;
    justify-content: center;
    align-items: center;
  }
  .kj_card_text {
    width: 100%;
    text-align: center;
  }
}
.card-title {
  font-weight: bold;
  font-size: 16px;
}
.no_border {
  border: 0px;
}


</style>
