<template>
  <div class="tranferbox">
    <!--左侧菜单树-->
    <div >
      <el-card shadow="never" class="tree_card">
      <div class="titbox">
              <b>菜单列表</b>
          </div>
      <div style="margin: 10px 10px 10px 0;">
        <el-input
          placeholder="搜索页面"
          suffix-icon="Search"
          v-model="filterText"
          clearable
          @keyup="searchTree(filterText)"
        ></el-input>
      </div>
      <div class="wordbox">
        <el-tree
          @check="getData"
          show-checkbox
          class="filter-tree"
          node-key="menuId"
          :data="data"
          :props="defaultProps"
          :filter-node-method="filterNode"
          ref="treeRef"
          default-expand-all
          highlight-current
        ></el-tree>
      </div>
      </el-card>
    </div>

    <Sort class="icon_mid" />

    <!--右侧当前已选-->
    <el-card shadow="never" class="tree_card">
      <div >
        <div class="titbox">
          <b>已选择菜单（{{ keyarr.length }}）<span class="drag-tip">可拖拽移动顺序</span></b>
        </div>
        <div class="wordbox">
          <div style="margin:20px;">
            <draggable
                    v-model="keyarr"
                    item-key="menuId"
                    tag="div"
                    :animation="200"
                    :fallback-on-body="true"
                    :ghost-class="'drag-ghost'"
                    :chosen-class="'drag-chosen'"
                    :force-fallback="true"
            >
              <template #item="{ element }">
                <div :key="element.menuId" class="item_row">
                  <el-row>
                    <el-col :span="15">{{ element.menuName }}</el-col>
                    <el-col :span="5">
                      <el-button type="danger" link :icon="Delete" :text="true" @click="removeData(element)" class="del_button"/>
                    </el-col>
                  </el-row>
                </div>
              </template>
            </draggable>
          </div>
        </div>
      </div>
    </el-card>
  </div>
  <!--按钮-->
  <el-row class="commit-button" justify="end">
    <el-button type="primary" size="" @click="commitFastFun">确认提交</el-button>
    <!--
        <el-button type="default" @click="cancel">取消</el-button>
-->
  </el-row>
</template>

<script setup name="KuaiJieTransfer">
import { listMenuPage } from '@/api/system/menu'
import { onMounted } from 'vue'
import SvgIcon from '@//components/SvgIcon/index.vue'
import { Delete } from '@element-plus/icons-vue'
import { commitFast, getFast } from '@//api/system'
import draggable from 'vuedraggable'

/**
 * 变量
 */
const checkList = ref([])
const keyarr = ref([])
const filterText = ref('')
// 树形数据
const data = ref([])
const defaultProps = ref({
  children: 'children',
  label: 'menuName'
})
// 菜单树列表
const menuList = ref([])
const { proxy } = getCurrentInstance()
const emit = defineEmits(['is-commit']);
const defaultTree = ref([])
const treeRef = ref()

/**
 * 方法
 */
// 关键词搜索
function filterNode(value, data) {
    // console.log("定位filterNode：",value, data)
  if (!value) return true
  return data.menuName.indexOf(value) !== -1
}
// 获取数据操作
function getData() {
  keyarr.value = []
  checkList.value = proxy.$refs.treeRef.getCheckedNodes()
  // console.log("checkList: ",checkList.value)
  if (checkList.value.length !== 0) {
    for (let i = 0; i < checkList.value.length; i++) {
      if (!checkList.value[i].children) {
        keyarr.value.push(checkList.value[i])
        // console.log(checkList.value[i])
      }
    }
  } else {
    keyarr.value = []
  }
}

function setCheckedNodes(arr) {
  proxy.$refs.treeRef.setCheckedNodes(arr)
}
// 删除右侧选中框项目
function removeData(data) {
  const checklist = keyarr.value
  // console.log("keyarr: ",keyarr.value,"\ndata: ",data);
  for (let i = 0; i < checklist.length; i++) {
    if (checklist[i].menuId === data.menuId) {
      checklist.splice(i, 1)
    }
  }
  // console.log("keyarr: ",keyarr.value)
  keyarr.value = checklist
  setCheckedNodes(keyarr.value)
}
// Tree中查询
function searchTree(val) {
    // console.log("输入搜索框内容：",val)
  proxy.$refs.treeRef.filter(val.trim())
}

// 查询所有的菜单列表
const queryParams = ref({
  menuName: undefined,
  visible: undefined
})
// 获取菜单树列表
function getMenuList() {
    listMenuPage(queryParams.value).then((response) => {
    menuList.value = proxy.handleTree(response.data, 'menuId')
    data.value = menuList.value
    // console.log("menuList: ",menuList.value);
    getFastFun()
  })
}
// 提交快捷操作修改
function commitFastFun() {
  commitFast(keyarr.value).then((response) => {
      if (response.code === 200) {
          proxy.$modal.notifySuccess("设置成功")
      }else{
          proxy.$modal.notifyError(response.msg)
      }
    emit('is-commit', '这是从子组件回传的数据');
  })
}
// 获取用户对应的快捷操作列表
function getFastFun() {
  getFast().then((response) => {
    if (response.code === 200) {

      keyarr.value = response.data
      // 左侧tree
      setCheckedNodes(keyarr.value)
    } else {
      proxy.$modal.msgError(response.msg)
    }
  })
}
// 关闭drawer
function cancel() {}

onMounted(() => {

})

getMenuList()
// getFastFun()
</script>

<style scoped>
.tranferbox {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px 0 20px;

  .conbox {
    height: 450px;
    border: 1px solid #e9eaed;
    border-radius: 2px;
    background: #fdfdfd;
    width: 80%;

    .titbox {
      height: 14px;
      line-height: 14px;
      font-size: 14px;
    }

    .wordbox {
      font-size: 12px;
      height: 90%;
      margin-top: 10px;
      overflow-y: auto;

      .el-tree-node__label {
        font-size: 12px;
      }

      ul {
        li {
          list-style-type: none;

          .inli {
            display: flex;
            align-items: baseline;
            padding: 10px 10px 10px 10px;
            cursor: pointer;
            margin-bottom: 2px;
            color: #93a9d3
          }

          span {
            font-size: 14px;
            display: block;
            width: 100%;
            padding-left: 20px;
          }
        }
      }
    }
  }
}
.commit-button {
  margin-top: 10px;
}
.tree_card{
    padding: 20px;
    border-radius: 10px;
    height: 400px;
    width: 300px;
    overflow-y:auto;
  border-width: 2px;

}
.del_button{
    margin-left: 5px;
}
.icon_mid{
    width: 3em;
    height: 3em;
    -webkit-transform:rotate(-90deg);
}
.item_row{
    margin: 5px;
    user-select: none;
}
.drag-tip {
  font-size: 10px;
  color: #999;
  opacity: 0.7;
  float: right;
}
</style>
