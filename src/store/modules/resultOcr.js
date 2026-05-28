import { defineStore } from 'pinia'

const useResultOcrStore = defineStore('resultOcr', {
  state: () => ({
    documentNumber: null,
    itemNo: null,
    pushTimes: null,
    checkpointId: null
  }),
  actions: {
    updateSharedData(documentNumber, itemNo, pushTimes, checkpointId) {
      // commit('', documentNumber, itemNo, pushTimes, checkpointId);
      // console.log('updateSharedData', documentNumber, itemNo, pushTimes, checkpointId)
      this.documentNumber = documentNumber
      this.itemNo = itemNo
      this.pushTimes = pushTimes
      this.checkpointId = checkpointId
    }
  }
})

export default useResultOcrStore
