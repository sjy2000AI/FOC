<template>
  <div
      id="menu-container"
      class="menu-container"
      :style="{
      backgroundColor:
        sideTheme === 'theme-dark' ? variables.menuBackground : variables.menuLightBackground
    }"
  >
    <div class="menu-content">
      <logo v-if="showLogo" :collapse="isCollapse" />
      <el-scrollbar :class="sideTheme" wrap-class="scrollbar-wrapper">
        <el-menu
            :default-active="activeMenu"
            :collapse="isCollapse"
            :background-color="
            sideTheme === 'theme-dark' ? variables.menuBackground : variables.menuLightBackground
          "
            :text-color="sideTheme === 'theme-dark' ? variables.menuColor : variables.menuLightColor"
            :unique-opened="true"
            :active-text-color="theme"
            :collapse-transition="false"
            mode="vertical"
        >
          <sidebar-item
              v-for="(route, index) in sidebarRouters"
              :key="route.path + index"
              :item="route"
              :base-path="route.path"
          />
        </el-menu>
      </el-scrollbar>
    </div>
    <div id="drap-meuline" v-show="!isCollapse" />
  </div>
</template>

<script setup>
import SidebarItem from './SidebarItem'
import variables from '@//assets/styles/variables.module.scss'
import useAppStore from '@//store/modules/app'
import useSettingsStore from '@//store/modules/settings'
import usePermissionStore from '@//store/modules/permission'
import useResize from '@//layout/hooks/useResize'
import {computed, nextTick, onMounted} from "vue";


const route = useRoute()
const appStore = useAppStore()
const settingsStore = useSettingsStore()
const permissionStore = usePermissionStore()

const sidebarRouters = computed(() => permissionStore.sidebarRouters)
const showLogo = computed(() => settingsStore.sidebarLogo)
const sideTheme = computed(() => settingsStore.sideTheme)
const theme = computed(() => settingsStore.theme)
const isCollapse = computed(() => !appStore.sidebar.opened)

const activeMenu = computed(() => {
  const { meta, path } = route
  // if set path, the sidebar will highlight the path you set
  if (meta.activeMenu) {
    return meta.activeMenu
  }
  return path
})

useResize()

</script>

<style lang="scss" scoped>
.menu-container {
  display: flex;

  .menu-content {
    width: calc(100% - 8px);
  }

  #drap-meuline {
    background: transparent;
    width: 8px;
    height: 100%;
    cursor: col-resize;
  }
}
</style>
