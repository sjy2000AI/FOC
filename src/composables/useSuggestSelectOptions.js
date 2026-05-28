import { ref } from 'vue'
import { listJobStdFileOptions, listCoursewareOptions } from '@/api/work/myapply'

/**
 * 作业标准变更标准文件名称、培训课件名称（原字典 work_event_type、px_kj）
 */
export function useSuggestSelectOptions() {
  const jobStdFileOptions = ref([])
  const coursewareOptions = ref([])

  const loadSuggestSelectOptions = async () => {
    try {
      const [jobRes, cwRes] = await Promise.all([
        listJobStdFileOptions(),
        listCoursewareOptions()
      ])
      jobStdFileOptions.value = jobRes.data || []
      coursewareOptions.value = cwRes.data || []
    } catch {
      jobStdFileOptions.value = []
      coursewareOptions.value = []
    }
  }

  return { jobStdFileOptions, coursewareOptions, loadSuggestSelectOptions }
}
