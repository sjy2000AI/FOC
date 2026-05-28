<template>
  <div class="flow-item-container">
    <div class="item-left">
      <div class="avatar-content">
        <div class="avatar" :style="{ background: avatarBgColor }" />
        <span class="avatar-name" :style="{ color: avatarNameColor }">{{
          flowItemInfo.completedByTxt ? flowItemInfo.completedByTxt.charAt(0) : ''
        }}</span>
        <el-icon class="check-icon" v-if="flowItemInfo.approveResult === ItemStatType.AGREE">
          <circle-check-filled />
        </el-icon>
        <el-icon class="close-icon" v-if="flowItemInfo.approveResult === ItemStatType.REJECT">
          <CircleCloseFilled />
        </el-icon>
      </div>
      <p class="line" :style="{ background: lineColor }"></p>
    </div>
    <div class="item-right">
      <p class="right-name">{{ flowItemInfo.completedByTxt }}</p>
      <div class="name-desc-content">
        <p class="name-desc">
          <span>{{ `${flowItemInfo.taskNodeName} ` }} </span>
          <span v-if="flowItemInfo.delegatedByTxt">
            <span class="sub-name"> {{ flowItemInfo.taskNodeName }}</span> 代
            <span class="sub-name">{{ flowItemInfo.delegatedByTxt }}</span> 审批
          </span>
        </p>
        <p class="right-time" v-if="flowItemInfo.completedAt">
          {{ flowItemInfo.completedAt }} ｜ {{ flowItemInfo.costTime }}
        </p>
      </div>

      <p class="right-title" :style="{ color: rightTitleColor }">
        {{ flowItemInfo.approveResultTxt }}
      </p>
      <p class="right-content" v-if="flowItemInfo.approveComments">
        {{ flowItemInfo.approveComments }}
      </p>
    </div>
  </div>
</template>

<script setup>
// taskNodeType，0-归档，1-已经经过的节点，2-当前节点，3-预测的节点
// Y:同意, N:不同意, O:任务被收回, A:选择加签, B:退回, C:作废, S:重新提交
const ItemStatType = {
  AGREE: 'Y',
  REJECT: 'N',
  PENDDING: 'P',
  WAIT: 'W',
  WITHDRAW: 'O',
  ADD: 'A',
  BACK: 'N',
  DRAFT: 'N',
  RESUBMIT: 'S'
}
const props = defineProps({
  flowItemInfo: {
    type: Object,
    default: () => ({}),
    require: true
  }
})

let avatarBgColor
let avatarNameColor
let rightTitleColor
let lineColor = '#155752'
// 审批完成
if (props.flowItemInfo.taskNodeType === 0) {
  avatarBgColor = '#d5f0ed'
  avatarNameColor = '#005c52'
  rightTitleColor = '#0da600'
  // 已审批
} else if (
  props.flowItemInfo.taskNodeType === 1 &&
  props.flowItemInfo.approveResult === ItemStatType.AGREE
) {
  avatarBgColor = '#d5f0ed'
  avatarNameColor = '#005c52'
  rightTitleColor = '#0da600'
  // 已审批
} else if (
  props.flowItemInfo.taskNodeType === 1 &&
  props.flowItemInfo.approveResult === ItemStatType.REJECT
) {
  avatarBgColor = '#d5f0ed'
  avatarNameColor = '#005c52'
  rightTitleColor = '#ff2222'
  // 审核中
} else if (props.flowItemInfo.taskNodeType === 2) {
  avatarBgColor = '#ffe2d3'
  avatarNameColor = '#e16c00'
  rightTitleColor = '#ff7e01'
  lineColor = '#cccccc'
  // 未审核
} else if (props.flowItemInfo.taskNodeType === 3) {
  avatarBgColor = '#ececec'
  avatarNameColor = '#666666'
  rightTitleColor = '#666666'
  lineColor = '#cccccc'
}
</script>

<style scoped lang="scss">
.flow-item-container {
  display: flex;
  padding-left: 28px;
  padding-right: 28px;
}

.flow-item-container:nth-last-child(1) {
  .item-left {
    .line {
      background-color: white !important;
    }
  }
}

.item-left {
  display: flex;
  flex-direction: column;
  align-items: center;

  .avatar-content {
    position: relative;
    height: 48px;

    .avatar {
      border-radius: 50%;
      width: 48px;
      height: 48px;
      background-color: #d5f0ed;
    }
    .avatar-name {
      position: absolute;
      left: 0;
      right: 0;
      bottom: 0;
      top: 0;
      height: 48px;
      width: 48px;
      line-height: 48px;
      display: inline-block;
      font-weight: 650;
      color: #005c52;
      text-align: center;
    }
    .check-icon {
      color: #42c333;
      font-size: 22px;
      position: absolute;
      bottom: -4px;
      right: -8px;
    }
    .close-icon {
      color: #ff5555;
      font-size: 22px;
      position: absolute;
      bottom: -4px;
      right: -8px;
    }
  }
  .line {
    flex: 1;
    width: 1px;
    background-color: #155752;
  }
}

.item-right {
  flex: 1;
  margin-left: 20px;
  margin-bottom: 30px;

  .right-name {
    font-weight: 650;
    color: #000000;
    height: 14px;
    line-height: 14px;
  }

  .name-desc-content {
    display: flex;
    justify-content: space-between;
    margin-top: 8px;
    .name-desc {
      color: #333333;
      text-align: left;
      line-height: 12px;
      height: 12px;
      font-size: 12px;

      .sub-name {
        color: #005c52;
      }
    }

    .right-time {
      color: #333333;
      text-align: left;
      line-height: 12px;
      height: 12px;
      font-size: 12px;
    }
  }

  .right-title {
    font-weight: 650;
    text-align: left;
    line-height: 14px;
    height: 14px;
    margin-top: 12px;
  }

  .right-content {
    padding: 8px 2px 8px 8px;
    color: #666666;
    text-align: left;
    font-size: 12px;
    background-color: #f2f3f5;
    line-height: 18px;
    border-radius: 4px;
    margin-top: 8px;
  }
}
</style>
