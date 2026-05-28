<template>
    <div class="navbar">
<!--        <hamburger-->
<!--                id="hamburger"-->
<!--                :is-active="appStore.sidebar.opened"-->
<!--                class="hamburger-container"-->
<!--                @toggleClick="toggleSideBar"-->
<!--        />-->
<!--        <breadcrumb id="breadcrumb" class="breadcrumb-container" />-->
        <div class="right-menu">
            <template v-if="appStore.device !== 'mobile'">
                <router-link to="/announce/message">
                    <el-badge :value="userStore.num" style="margin-top: 9px;margin-right: 9px">
                        <el-icon  style="width: 1.3em; height: 2em; margin-right:8px;">
                            <bell />
                        </el-icon>
                    </el-badge>
                </router-link>

                <header-search id="header-search" class="right-menu-item" />

                <screenfull id="screenfull" class="right-menu-item hover-effect" />
            </template>
            <div class="avatar-container">
                <el-dropdown
                        @command="handleCommand"
                        class="right-menu-item hover-effect"
                        trigger="click"
                >
                    <div class="avatar-wrapper">
                        <img :src="userStore.avatar" class="user-avatar" />
                        <el-icon>
                            <svg viewBox="0 0 1024 1024" xmlns="http://www.w3.org/2000/svg" data-v-bd143a29=""><path d="m192 384 320 384 320-384z" fill="#ffffff"></path></svg>
                        </el-icon>
                    </div>
                    <template #dropdown>
                        <el-dropdown-menu>
                            <router-link to="/user/profile">
                                <el-dropdown-item>个人中心</el-dropdown-item>
                            </router-link>
                            <el-dropdown-item divided command="logout">
                                <span>退出登录</span>
                            </el-dropdown-item>
                        </el-dropdown-menu>
                    </template>
                </el-dropdown>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ElMessageBox } from "element-plus"
import Breadcrumb from "@/components/Breadcrumb"
import TopNav from "@/components/TopNav"
import Hamburger from "@/components/Hamburger"
import Screenfull from "@/components/Screenfull"
import SizeSelect from "@/components/SizeSelect"
import HeaderSearch from "@/components/HeaderSearch"
import RuoYiGit from "@/components/RuoYi/Git"
import RuoYiDoc from "@/components/RuoYi/Doc"
import useAppStore from "@/store/modules/app"
import useUserStore from "@/store/modules/user"
import useSettingsStore from "@/store/modules/settings"

const appStore = useAppStore()
const userStore = useUserStore()
const settingsStore = useSettingsStore()

function toggleSideBar() {
    appStore.toggleSideBar()
}

function handleCommand(command) {
    switch (command) {
        case "setLayout":
            setLayout()
            break
        case "logout":
            logout()
            break
        default:
            break
    }
}

function logout() {
    ElMessageBox.confirm("确定注销并退出系统吗？", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
    })
            .then(() => {
                userStore.logOut().then((res) => {
                    window.location.replace(res.logoutUrl)
                })
            })
            .catch(() => {})
}

const emits = defineEmits(["setLayout"])
function setLayout() {
    emits("setLayout")
}
</script>

<style lang="scss" scoped>
.navbar {
  height: 50px;
  overflow: hidden;
  position: relative;
  //background: #fff;
  background-color: #4672c4;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  transition: all 0.28s;

  .hamburger-container {
    line-height: 46px;
    height: 100%;
    float: left;
    cursor: pointer;
    transition: background 0.3s;
    -webkit-tap-highlight-color: transparent;

    &:hover {
      background: rgba(0, 0, 0, 0.025);
    }
  }

  .breadcrumb-container {
    float: left;
    transition: all 0.28s;
  }


  .errLog-container {
    display: inline-block;
    vertical-align: top;
  }

  .right-menu {
    float: right;
    height: 100%;
    line-height: 50px;
    display: flex;

    &:focus {
      outline: none;
    }

    .el-icon svg{
      height: 2em;
      width: 1.3em;
      color: #ecf0f9;
    }

    .right-menu-item {
      display: inline-block;
      padding: 0 8px;
      height: 100%;
      font-size: 18px;
      color: #5a5e66;
      vertical-align: text-bottom;

      &.hover-effect {
        cursor: pointer;
        transition: background 0.3s;

        &:hover {
          background: rgba(0, 0, 0, 0.025);
        }
      }
    }

    .avatar-container {
      margin-right: 40px;

      .avatar-wrapper {
        margin-top: 5px;
        position: relative;

        .user-avatar {
          cursor: pointer;
          width: 40px;
          height: 40px;
          border-radius: 10px;
        }

        i {
          cursor: pointer;
          position: absolute;
          right: -20px;
          top: 25px;
          font-size: 12px;
        }
      }
    }
  }
}
</style>
