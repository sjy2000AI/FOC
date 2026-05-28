<template>
  <div class="app-container bk-img" style="">
    <el-space fill :fill-ratio="20" wrap :size="60" style="margin: 50px">
      <el-card
        shadow="never"
        class="box-card dept-card"
        v-for="(dept, index) in deptList"
        :key="index"
      >
        <template #header>
          <div class="card-header">
            <span class="dept-text">{{ dept.deptName }}</span>
          </div>
        </template>
        <el-row>
          <el-col
            v-for="(team, index) in listNotAll(dept.itemList)"
            :key="index"
            :span="24"
            style="margin-bottom: 8px"
          >
            <el-link
              class="team-text"
              @click="
                onOpenCourseDetail(
                  team.id,
                  team.subjectId,
                  team.categoryId,
                  dept.deptName,
                  team.categoryName
                )
              "
              >&bull; {{ team.categoryName }}</el-link
            >
          </el-col>
          <el-col
            v-for="(team, index) in listAll(dept.itemList)"
            :key="index"
            :span="24"
            style="margin-bottom: 10px"
          >
            <el-link
              class="team-text"
              @click="
                onOpenCourseDetail(
                  team.id,
                  team.subjectId,
                  team.categoryId,
                  dept.deptName,
                  team.categoryName
                )
              "
              >&bull; {{ team.categoryName }}</el-link
            >
          </el-col>
        </el-row>
      </el-card>
    </el-space>

    <vxe-modal
      v-model="showCourseDetail"
      :title="`《${deptModal}-${teamModal}》课程清单`"
      height="600"
      width="920"
      mask-closable
      show-zoom
      resize
    >
      <el-space wrap :size="20">
        <el-card
          v-for="(item, index) in currCourseList"
          :key="index"
          class="course-card"
          @click="routerToCourse(item.courseCode)"
        >
          <template #header>
            <el-image :src="item.imgUrl" fit="fill" style="height: 100px">
              <template #error>
                <img :src="gaodunDefault" alt="默认图片" style="height: 100px; object-fit: cover" />
              </template>
            </el-image>
          </template>
          <div>{{ item.courseName }}</div>
        </el-card>
      </el-space>
    </vxe-modal>
    <!--这个iframe用来把token写入浏览器中-->
    <iframe v-show="false" :src="innerSSOUrl"></iframe>
  </div>
</template>

<script setup name="CourseDirectory">
import { onMounted, ref } from 'vue'
import { getAllCategory } from '@//api/train/data'
import { routerToGaodun } from '@//api/train/Gaodun'
import axios from 'axios'
import { getCourseList } from '@//api/train/CourseDirectory'
import gaodunDefault from '@//assets/images/gaodunDefault.png'

const deptList = ref([])
// 是否已经重定向到高顿过（用于把token写到浏览器）
const targetCount = ref(0)
const showCourseDetail = ref(false)
const currCourseList = ref([])
// fetchCourse使用
const subjectId = ref()
const categoryId = ref()
//
const resCourseList = ref([])
//
const deptModal = ref('')
const teamModal = ref('')
// 内部iframe打开
const innerSSOUrl = ref('')

// 打开课程细节弹窗
function onOpenCourseDetail(mainDataId, subjectIdParam, categoryIdParam, deptName, teamName) {
  deptModal.value = deptName
  teamModal.value = teamName
  subjectId.value = subjectIdParam
  categoryId.value = categoryIdParam
  currCourseList.value = []
  getCourseList(mainDataId).then((response) => {
    currCourseList.value = response.data
  })
  showCourseDetail.value = true
}

// 测试获取重定向后的url
function routerToCourse(courseId) {
  routerToGaodun().then(() => {
    if (targetCount.value === 0) {
      window.open(innerSSOUrl.value, '_blank')
      targetCount.value += 1
      setTimeout(function () {
        window.open(`https://wilmar.myun.gaodun.com/new-product/${courseId}`, '_blank')
      }, 1000)
    } else {
      window.open(`https://wilmar.myun.gaodun.com/new-product/${courseId}`, '_blank')
    }
  })
}

// 返回名称不为'全部'的
function listNotAll(list) {
  return list.filter(function (data) {
    return data.categoryName !== '全部'
  })
}

// 返回名称为'全部'的
function listAll(list) {
  return list.filter(function (data) {
    return data.categoryName === '全部'
  })
}

onMounted(() => {
  getAllCategory().then((response) => {
    deptList.value = response.data
  })

  routerToGaodun().then((response) => {
    innerSSOUrl.value = response.msg
    console.log(`gaodun url:${innerSSOUrl.value}`)
  })
})
</script>

<style lang="scss" scoped>
.common-card {
  margin-bottom: 20px;
  border: 0px;
  border-radius: 10px;
  padding: 10px;
}

.common-card-form {
  margin-bottom: 20px;
  border: 0px;
  border-radius: 10px;
  padding: 10px;
  padding: 10px 10px 0px 10px !important;
}

.drawer-title {
  font-weight: bold;
  font-size: 16px;
  color: #000000;
}

.tip-text {
  font-size: small;
  color: #418ab3;
}

.tool-item {
  margin-left: 12px;
}

.checkbox_overflow {
  overflow: scroll;
  max-height: 200px;
  overflow-x: hidden;
  margin-bottom: 15px;

  .checkbox_item {
    margin-left: 10px;
  }
}

.common-width {
  width: 180px;
}

:deep(.el-descriptions__label.el-descriptions__cell.is-bordered-label) {
  width: 130px;
}

.form-mb-0 {
  :deep(.el-form-item--default) {
    margin-bottom: 0px;
  }
}

//.bk-img {
//  background: url('@/assets/images/companyfront.png'),
//    linear-gradient(rgba(0, 0, 0, 0.7), rgba(0, 0, 0, 0.7));
//  background-blend-mode: overlay; /* 使用叠加模式 */
//  background-size: contain; /* 背景图像尺寸 */
//}

.box-card {
  border: 1px solid transparent;
  border-radius: 10px;
  background-color: rgba(255, 255, 255, 0);

  //box-shadow: 5px 5px 0 0 rgba(0, 0, 0, 0.2);
}
.dept-card {
  width: 180px;
  height: 330px;
  overflow-y: hidden;
}
.team-text {
  color: #2f2c2c;
  font-size: 16px;
}
.dept-text {
  color: #2f2c2c;
  font-weight: bold;
  font-size: 21px;
}
.course-card {
  width: 200px;
  height: 200px;
  cursor: pointer;
  position: relative;
}
</style>
