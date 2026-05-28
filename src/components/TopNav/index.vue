<template>
  <el-menu :default-active="activeMenu" mode="horizontal" :class="menu" @select="handleSelect" :ellipsis="false">
    <template v-for="(item, index) in topMenus">
      <el-menu-item
          :style="{ '--theme': theme }"
          :index="item.path"
          :key="index"
          v-if="index < visibleNumber"
      ><svg-icon
          v-if="item.meta && item.meta.icon && item.meta.icon !== '#'"
          :icon-class="item.meta.icon"
      />
        {{ item.meta.title }}</el-menu-item
      >
    </template>
      <el-menu-item :index="'navigate'" @click="openpage">
        <span class="menu-title">菜单管理</span>
      </el-menu-item>
      <!-- 顶部菜单超出数量折叠 -->
      <el-sub-menu :index="'more'"  v-if="topMenus.length > visibleNumber" >
        <template #title>
          <div class="more-title">更多菜单</div>
        </template>
        <template v-for="(item, index) in topMenus">
          <el-menu-item
                  :index="item.path"
                  :key="index"
                  v-if="index >= visibleNumber"
          >
            <svg-icon :icon-class="item.meta.icon"  />
            <span>{{ item.meta.title }}</span>
          </el-menu-item>
        </template>
      </el-sub-menu>
    </el-menu>
    <vxe-modal
            v-model="showDetail"
            title="菜单管理"
            width="80%"
            height="80%"
            min-width="800"
            min-height="400"
            resize
            show-zoom
            esc-closable
            destroy-on-close
            mask-closable
    >
      <div style="height: 100%; overflow-y: auto;">
        <draggable
                :list="topMenus"
                :group="groupA"
                ghost-class="ghost"
                chosen-class="chosenClass"
                animation="300"
                @start="onStart"
                @end="onEnd"
        >
          <template #item="{ element }">
            <div class="item"
                 style="background: #3480fb14; padding: 10px; margin: 5px 0; display: flex; align-items: center;">
              <svg-icon :icon-class="element.meta.icon" style="color: black;" />
              <span style="margin-left: 10px;">{{ element.meta.title }}</span>
            </div>
          </template>
        </draggable>
      </div>
    </vxe-modal>
</template>


<script setup>
import { constantRoutes } from "@/router"
import { isExternal, isHttp } from '@/utils/validate'
import useAppStore from '@/store/modules/app'
import useSettingsStore from '@/store/modules/settings'
import usePermissionStore from '@/store/modules/permission'
import { useRouter, useRoute } from 'vue-router'
import draggable from 'vuedraggable'; // 引入 draggable 组件
import { ref, onMounted, onBeforeUnmount, computed, watch } from 'vue'
import path from 'path'
import { getNormalPath } from "@//utils/ruoyi";

// 顶部栏初始数
const visibleNumber = ref(null);
// 当前激活菜单的 index
const currentIndex = ref(null);
// 隐藏侧边栏路由
const hideList = ['/index', '/user/profile'];

const appStore = useAppStore()
const settingsStore = useSettingsStore()
const permissionStore = usePermissionStore()
const route = useRoute();
const router = useRouter();
const showDetail = ref(false);
// 修改 groupA 配置
const groupA = { name: 'menu', pull: true, put: true };

const onStart = () => {
  console.log("开始拖拽");
};

const onEnd = () => {
  console.log("结束拖拽");
  // 保存当前菜单配置到 localStorage
  localStorage.setItem('topMenus', JSON.stringify(topMenus.value));
};

// 主题颜色
const theme = computed(() => settingsStore.theme);
// 所有的路由信息
const routers = computed(() => permissionStore.topbarRouters);

// 添加 ref 并初始化
const topMenus = ref([]);

// 设置子路由
const childrenMenus = computed(() => {
  let childrenMenus = [];
  routers.value.map((router) => {
    for (let item in router.children) {
      if (router.children[item].parentPath === undefined) {
        if (router.path === "/") {
          router.children[item].path = "/" + router.children[item].path;
        } else {
          if (!isHttp(router.children[item].path)) {
            router.children[item].path = router.path + "/" + router.children[item].path;
          }
        }
        router.children[item].parentPath = router.path;
      }
      childrenMenus.push(router.children[item]);
    }
  })
  return constantRoutes.concat(childrenMenus);
})

// 默认激活的菜单
const activeMenu = computed(() => {
  const path = route.path;
  let activePath = path;
  if (path !== undefined && path.lastIndexOf("/") > 0 && hideList.indexOf(path) === -1) {
    const tmpPath = path.substring(1, path.length);
    activePath = "/" + tmpPath.substring(0, tmpPath.indexOf("/"));
    if (!route.meta.link) {
      appStore.toggleSideBarHide(false);
    }
  } else if (!route.children) {
    activePath = path;
    appStore.toggleSideBarHide(true);
  }
  activeRoutes(activePath);
  return activePath;
})

function setVisibleNumber() {
  const width = document.body.getBoundingClientRect().width / 3;
  visibleNumber.value = parseInt(width / 70);
}

const pageComponentInstance = {
  componentKey: 0
};

function openpage() {
  showDetail.value = true;
}

function ishttp(url) {
  return url.startsWith('http://') || url.startsWith('https://');
}

function handleSelect(key, keyPath) {
  currentIndex.value = key;
  const route = routers.value.find(item => item.path === key);
  if (route) {
    if (ishttp(key)) {
      // http(s):// 路径新窗口打开
      window.open(key, "_blank");
    } else {
      const children = route.children;
      if (children && children.length > 0) {
        let url = children[0].path;
        if (children[0].children && children[0].children.length > 0) {
          for (let i = 0; i < children.length; i++) {
            if (children[i].children && children[i].children.length > 0) {
              url = children[i].children[0].path;
              break;
            }
          }
        }
        console.log(url);
        router.replace({ path: url });
      }
    }
  }
}

function activeRoutes(key) {
  let routes = [];
  if (childrenMenus.value && childrenMenus.value.length > 0) {
    childrenMenus.value.map((item) => {
      if (key == item.parentPath || (key == "index" && "" == item.path)) {
        routes.push(item);
      }
    });
  }
  if (routes.length > 0) {
    permissionStore.setSidebarRouters(routes);
  } else {
    appStore.toggleSideBarHide(true);
  }
  return routes;
}

onMounted(() => {
  // 从 localStorage 加载菜单配置
  const savedTopMenus = localStorage.getItem('topMenus');
  if (savedTopMenus) {
    topMenus.value = JSON.parse(savedTopMenus);
  } else {
    topMenus.value = routers.value.flatMap(menu => {
      if (menu.hidden !== true) {
        // 兼容顶部栏一级菜单内部跳转
        if (menu.path === "/") {
          return menu.children[0];
        } else {
          return menu;
        }
      }
      return [];
    });
  }
  window.addEventListener('resize', setVisibleNumber)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', setVisibleNumber)
})

onMounted(() => {
  setVisibleNumber()
})
</script>

<style lang="scss" scoped>
.el-menu {
  background-color: transparent;
  vertical-align: center;
  height: 90%;
  color: #FFFFFF;
  // font-family: 'PingFangSC-Semibold', 'PingFang SC Semibold', 'PingFang SC', sans-serif;
}

/* 选中时背景色改为浅蓝色 */
.el-menu-item.is-active{
  background-color: #f4f4f5 !important;
  font-size: 16px;
  font-weight: bold;
}



/* 导航面板管理按钮背景颜色 */
.el-menu-item {
  background-color: #4672c4;
  color: white; /* 设置文本颜色为白色 */
  padding: 0 15px; /* 可选：调整内边距 */
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center; /* 确保内容居中 */
}
.el-menu--horizontal>.el-menu-item{
  color: #FFFFFF;
}
.el-menu--horizontal {
  border: none;
}

/* 鼠标悬停时背景色改为 #648bd5 */
 .el-menu-item:hover,
.el-sub-menu__title:hover {
   background-color: #FFFFFF !important;
}

.el-menu--horizontal>.el-menu-item.is-active{
  color: #f2f3f5;
}


.more-title {
  color: white;
}
.more-title:hover {
  color:  #648bd5;
}

:deep(.el-icon svg){
  color: #FFFFFF;
}

:deep(.el-icon svg:hover){
  color: #648bd5;
}
</style>
