<template>
    <div :class="classObj" class="app-wrapper" :style="{ '--current-color': theme }">
        <div :style="navbarStyle" class="pl20 pr20">
            <div class="nav-left-container">
                <router-link to="/index">
                    <div class="logo-container">
                        <el-image :src="logo" style="width: 146px; height: 18px" />
                    </div>
                </router-link>
                <top-nav id="topmenu-container" />
            </div>
            <navbar />
        </div>
        <div v-if="device === 'mobile' && sidebar.opened" class="drawer-bg" @click="handleClickOutside"/>
        <div v-if="sidebar.opened && !sidebar.hide" style="height: 100%; position: absolute; z-index: 9;">
            <sidebar id="sidebar" class="sidebar-container"/>
        </div>
        <div v-else>
            <sidebar v-if="!sidebar.hide" class="sidebar-container"/>
        </div>
        <div
                :class="{
        'main-container': true,
        hasTagsView: needTagsView,
        hasTagsAndFooter: needTagsViewAndFooterView,
        sidebarHide: sidebar.hide
      }"
                :style="{ paddingTop: isFullscreen ? '30px' : '56px' }"
                id="main-container"
        >
            <div :class="{ 'fixed-header': fixedHeader }" >
                <navbar @setLayout="setLayout" />
                <tags-view v-if="needTagsView" />
            </div>
            <app-main />
            <settings ref="settingRef" />
        </div>
    </div>
</template>

<script setup>
import ResizeBox from './components/ResizeBox.vue'
import { useWindowSize } from '@vueuse/core'
import Sidebar from './components/Sidebar/index.vue'
import logo from '@//assets/logo/logo.png'
import TopNav from '@/components/TopNav'
import { AppMain, Navbar, Settings, TagsView } from './components'
import defaultSettings from '@/settings'

import useAppStore from '@/store/modules/app'
import useSettingsStore from '@/store/modules/settings'
import { useFullscreen } from '@vueuse/core'


const needTagsViewAndFooterView = computed(() => settingsStore.tagsViewAndFooter)

const { isFullscreen } = useFullscreen()
const navbarStyle = computed(() => {
    const style = {
        width: '100%',
        height: isFullscreen.value ? '34px' : '56px',
        'background-color': theme.value,
        position: 'fixed',
        'z-index': '1002',
        top: 0,
        display: 'flex',
        'align-items': 'center',
        'justify-content': 'space-between'
    }
    return style
})
const settingsStore = useSettingsStore()
const theme = computed(() => settingsStore.theme);
const sideTheme = computed(() => settingsStore.sideTheme);
const sidebar = computed(() => useAppStore().sidebar);
const device = computed(() => useAppStore().device);
const needTagsView = computed(() => settingsStore.tagsView);
const fixedHeader = computed(() => settingsStore.fixedHeader);

const classObj = computed(() => ({
    hideSidebar: !sidebar.value.opened,
    openSidebar: sidebar.value.opened,
    withoutAnimation: sidebar.value.withoutAnimation,
    mobile: device.value === 'mobile'
}))

const { width, height } = useWindowSize();
const WIDTH = 992; // refer to Bootstrap's responsive design

watchEffect(() => {
    if (device.value === 'mobile' && sidebar.value.opened) {
        useAppStore().closeSideBar({ withoutAnimation: false })
    }
    if (width.value - 1 < WIDTH) {
        useAppStore().toggleDevice('mobile')
        useAppStore().closeSideBar({ withoutAnimation: true })
    } else {
        useAppStore().toggleDevice('desktop')
    }
})

function handleClickOutside() {
    useAppStore().closeSideBar({ withoutAnimation: false })
}

const settingRef = ref(null);
function setLayout() {
    settingRef.value.openSetting();
}
</script>

<style lang="scss" scoped>
@import "@/assets/styles/mixin.scss";
@import "@/assets/styles/variables.module.scss";

.nav-left-container {
  display: inline-flex;
  display: inline-flex;
  align-items: center;
  height: 100%;

  .logo-container {
    display: inline-flex;
    display: inline-flex;
    align-items: center;
    height: 90%;
    margin-right: 35px;
    margin-left: 15px;
    .title {
      font-weight: 700;
      color: #ffffff;
    }
  }
}

.app-wrapper {
  @include clearfix;
  position: relative;
  height: 100%;
  width: 100%;

  &.mobile.openSidebar {
    position: fixed;
    top: 0;
  }
}

.drawer-bg {
  background: #000;
  opacity: 0.3;
  width: 100%;
  top: 0;
  height: 100%;
  position: absolute;
  z-index: 999;
}

.fixed-header {
  position: fixed;
  top: 0;
  right: 0;
  z-index: 9;
  width: calc(100% - var(--sidebar-width, #{$base-sidebar-width}));
  transition: width 0.28s;
}

.hideSidebar .fixed-header {
  width: calc(100% - 54px);
  transition: width 0.28s;
}

.sidebarHide .fixed-header {
  width: 100%;
  transition: width 0.28s;
}

.mobile .fixed-header {
  width: 100%;
  transition: width 0.28s;
}

/* 添加过渡效果 */
.main-container {
  transition: margin-left 0.28s;
}

</style>
