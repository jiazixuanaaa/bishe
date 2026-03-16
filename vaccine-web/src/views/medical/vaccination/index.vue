<template>
  <div class="page-container">
    <el-card class="form-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-icon class="header-icon" :size="24" color="#409EFF"><DocumentAdd /></el-icon>
            <span class="header-title">接种登记</span>
          </div>
          <el-tag v-if="fromAppointment" type="success" effect="dark">
            <el-icon><Check /></el-icon>
            来自预约
          </el-tag>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
        class="vaccination-form"
      >
        <el-divider content-position="left">
          <el-icon><User /></el-icon>
          <span class="divider-text">儿童信息</span>
        </el-divider>

        <!-- 从预约跳转来时，显示儿童姓名（不可编辑） -->
        <el-form-item v-if="fromAppointment" label="儿童姓名">
          <el-input v-model="selectedChild.childName" disabled />
        </el-form-item>

        <!-- 手动登记时，搜索选择儿童 -->
        <el-form-item v-else label="选择儿童" prop="childId">
          <el-select
            v-model="formData.childId"
            placeholder="请输入儿童姓名搜索"
            filterable
            remote
            :remote-method="searchChildren"
            :loading="childLoading"
            @change="handleChildChange"
            style="width: 100%"
          >
            <el-option
              v-for="child in childList"
              :key="child.id"
              :label="child.childName"
              :value="child.id"
            >
              <span>{{ child.childName }}</span>
              <span v-if="child.genderText" style="color: #8492a6; font-size: 13px; margin-left: 10px">
                {{ child.genderText }} / {{ child.ageInMonths }}月龄
              </span>
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item v-if="!fromAppointment && selectedChild.childName" label="儿童姓名">
          <el-input v-model="selectedChild.childName" disabled />
        </el-form-item>

        <el-form-item v-if="selectedChild.genderText" label="性别/月龄">
          <el-input
            :value="`${selectedChild.genderText || ''} / ${selectedChild.ageInMonths || ''}月龄`"
            disabled
          />
        </el-form-item>

        <el-form-item v-if="selectedChild.allergyHistory" label="过敏史">
          <el-input v-model="selectedChild.allergyHistory" type="textarea" :rows="2" disabled />
        </el-form-item>

        <el-divider content-position="left">
          <el-icon><Money /></el-icon>
          <span class="divider-text">收费信息</span>
        </el-divider>

        <el-form-item v-if="fromAppointment && referencePrice !== null" label="参考价格">
          <el-input :value="'¥' + referencePrice" disabled class="price-input">
            <template #prepend>
              <el-icon><PriceTag /></el-icon>
            </template>
            <template #append>
              <el-tag type="info" size="small">仅供参考</el-tag>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item label="实际收费金额" prop="paymentAmount">
          <el-input-number
            v-model="formData.paymentAmount"
            :min="0"
            :precision="2"
            :step="1"
            placeholder="请输入实际收费金额"
            class="payment-input"
          >
            <template #prefix>¥</template>
          </el-input-number>
          <div class="payment-tip">
            <el-icon color="#E6A23C"><InfoFilled /></el-icon>
            <span>请确认已完成现场收费，此处仅登记收费金额用于系统记录</span>
          </div>
        </el-form-item>

        <el-divider content-position="left">
          <el-icon><Memo /></el-icon>
          <span class="divider-text">接种信息</span>
        </el-divider>

        <el-form-item label="疫苗名称" prop="vaccineId">
          <el-select v-model="formData.vaccineId" placeholder="请选择疫苗" style="width: 100%" :disabled="fromAppointment">
            <el-option
              v-for="vaccine in vaccineList"
              :key="vaccine.id"
              :label="vaccine.vaccineName"
              :value="vaccine.id"
            >
              <span>{{ vaccine.vaccineName }}</span>
              <span style="color: #8492a6; font-size: 13px; margin-left: 10px">
                {{ vaccine.vaccineType === 1 ? '一类' : '二类' }}
              </span>
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="接种剂次" prop="doseNumber">
          <el-input-number v-model="formData.doseNumber" :min="1" :max="10" :disabled="fromAppointment" />
        </el-form-item>

        <el-form-item label="疫苗批号" prop="batchNumber">
          <el-input v-model="formData.batchNumber" placeholder="请输入疫苗批号" />
        </el-form-item>

        <el-form-item label="接种日期" prop="vaccinationDate">
          <el-date-picker
            v-model="formData.vaccinationDate"
            type="date"
            placeholder="选择日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="接种时间" prop="vaccinationTime">
          <el-time-picker
            v-model="formData.vaccinationTime"
            placeholder="选择时间"
            value-format="HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="接种门诊" prop="clinicId">
          <el-select v-model="formData.clinicId" placeholder="请选择门诊" style="width: 100%" :disabled="fromAppointment">
            <el-option
              v-for="clinic in clinicList"
              :key="clinic.id"
              :label="clinic.clinicName"
              :value="clinic.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="接种部位" prop="injectionSite">
          <el-input v-model="formData.injectionSite" placeholder="例如：左上臂三角肌" />
        </el-form-item>

        <el-form-item v-if="showNextDoseDate" label="下一针日期">
          <el-date-picker
            v-model="formData.nextDoseDate"
            type="date"
            placeholder="选择下一针接种日期（可选，不填将自动计算）"
            value-format="YYYY-MM-DD"
            style="width: 100%"
            :disabled-date="disablePastDate"
          />
          <div class="next-dose-tip">
            <span v-if="selectedVaccine.intervalDays">
              建议间隔 {{ selectedVaccine.intervalDays }} 天，预计日期：{{ suggestedNextDate }}
            </span>
            <span v-else>如不填写，系统将根据疫苗间隔自动计算</span>
          </div>
        </el-form-item>

        <el-form-item label="不良反应">
          <el-input
            v-model="formData.reaction"
            type="textarea"
            :rows="3"
            placeholder="请填写不良反应情况，如无请留空"
          />
        </el-form-item>

        <el-form-item label="备注">
          <el-input
            v-model="formData.remark"
            type="textarea"
            :rows="2"
            placeholder="其他说明"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" size="large" @click="handleSubmit" :loading="submitLoading" class="submit-btn">
            <el-icon><Select /></el-icon>
            提交登记
          </el-button>
          <el-button size="large" @click="handleReset" class="reset-btn">
            <el-icon><RefreshLeft /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  InfoFilled, DocumentAdd, User, Money, Memo, PriceTag,
  Check, Select, RefreshLeft
} from '@element-plus/icons-vue'
import { getChildPage } from '@/api/child'
import { getEnabledVaccines, getVaccineBatch } from '@/api/vaccine'
import { addVaccinationRecord } from '@/api/vaccination'
import { getEnabledClinics } from '@/api/clinic'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 预约ID（如果从预约列表跳转过来）
const appointmentId = ref(null)
// 是否从预约跳转来的（用于禁用某些字段）
const fromAppointment = ref(false)
// 参考价格（从预约信息中获取）
const referencePrice = ref(null)

// 表单引用
const formRef = ref()
const submitLoading = ref(false)

// 儿童列表
const childList = ref([])
const childLoading = ref(false)
const selectedChild = ref({})

// 疫苗列表
const vaccineList = ref([])

// 门诊列表
const clinicList = ref([])

// 表单数据
const formData = reactive({
  childId: null,
  vaccineId: null,
  doseNumber: 1,
  batchNumber: '',
  vaccinationDate: new Date().toISOString().split('T')[0],
  vaccinationTime: new Date().toTimeString().split(' ')[0],
  clinicId: userStore.userInfo.clinicId || 1,
  injectionSite: '',
  reaction: '',
  remark: '',
  nextDoseDate: null,
  paymentAmount: null  // 收费金额
})

// 选中的疫苗信息
const selectedVaccine = ref({})

// 是否显示下一针日期选择
const showNextDoseDate = computed(() => {
  if (!selectedVaccine.value.doseCount) return false
  return formData.doseNumber < selectedVaccine.value.doseCount
})

// 建议的下一针日期
const suggestedNextDate = computed(() => {
  if (!selectedVaccine.value.intervalDays || !formData.vaccinationDate) return ''
  const date = new Date(formData.vaccinationDate)
  date.setDate(date.getDate() + selectedVaccine.value.intervalDays)
  return date.toISOString().split('T')[0]
})

// 禁用过去的日期
const disablePastDate = (time) => {
  return time.getTime() < Date.now() - 24 * 60 * 60 * 1000
}

// 获取批次号
const fetchBatchNumber = async () => {
  if (formData.vaccineId && formData.doseNumber) {
    try {
      const res = await getVaccineBatch(formData.vaccineId, formData.doseNumber)
      if (res.data) {
        formData.batchNumber = res.data
      }
    } catch (error) {
      console.error('获取批次号失败', error)
    }
  }
}

// 监听疫苗选择变化
watch(() => formData.vaccineId, (newVal) => {
  if (newVal) {
    const vaccine = vaccineList.value.find(v => v.id === newVal)
    if (vaccine) {
      selectedVaccine.value = vaccine
      // 如果没有手动输入收费金额，自动填充疫苗价格作为参考
      if (formData.paymentAmount === null && vaccine.price) {
        formData.paymentAmount = vaccine.price
      }
    }
    // 自动获取批次号
    fetchBatchNumber()
  } else {
    selectedVaccine.value = {}
  }
})

// 监听剂次变化，自动获取批次号
watch(() => formData.doseNumber, () => {
  fetchBatchNumber()
})

// 表单验证规则（动态计算）
const formRules = {
  childId: [{
    required: true,
    message: '请选择儿童',
    trigger: 'change',
    validator: (rule, value, callback) => {
      // 从预约跳转来时，childId已经有值，跳过验证
      if (fromAppointment.value && formData.childId) {
        callback()
      } else if (!value) {
        callback(new Error('请选择儿童'))
      } else {
        callback()
      }
    }
  }],
  vaccineId: [{ required: true, message: '请选择疫苗', trigger: 'change' }],
  doseNumber: [{ required: true, message: '请输入接种剂次', trigger: 'blur' }],
  batchNumber: [{ required: true, message: '请输入疫苗批号', trigger: 'blur' }],
  vaccinationDate: [{ required: true, message: '请选择接种日期', trigger: 'change' }],
  vaccinationTime: [{ required: true, message: '请选择接种时间', trigger: 'change' }],
  clinicId: [{ required: true, message: '请选择接种门诊', trigger: 'change' }],
  injectionSite: [{ required: true, message: '请输入接种部位', trigger: 'blur' }],
  paymentAmount: [{ required: true, message: '请输入实际收费金额', trigger: 'blur' }]
}

// 搜索儿童
const searchChildren = async (query) => {
  if (query) {
    childLoading.value = true
    try {
      const res = await getChildPage({
        pageNum: 1,
        pageSize: 20,
        childName: query
      })
      childList.value = res.data.records
    } catch (error) {
      console.error('搜索儿童失败', error)
    } finally {
      childLoading.value = false
    }
  }
}

// 儿童选择改变
const handleChildChange = (childId) => {
  const child = childList.value.find(c => c.id === childId)
  if (child) {
    selectedChild.value = child
  }
}

// 加载疫苗列表
const loadVaccines = async () => {
  try {
    const res = await getEnabledVaccines()
    vaccineList.value = res.data
  } catch (error) {
    console.error('加载疫苗列表失败', error)
  }
}

const loadClinics = async () => {
  try {
    const res = await getEnabledClinics()
    clinicList.value = res.data || []
  } catch (error) {
    console.error('加载门诊列表失败', error)
  }
}

// 提交表单
const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitLoading.value = true

    // 构造提交数据，包含预约ID
    const submitData = {
      ...formData,
      appointmentId: appointmentId.value ? Number(appointmentId.value) : null
    }

    await addVaccinationRecord(submitData)
    ElMessage.success('接种登记成功')

    // 如果是从预约跳转来的，返回仪表板
    if (appointmentId.value) {
      router.push('/medical/dashboard')
    } else {
      // 重置表单
      handleReset()
    }
  } catch (error) {
    if (error !== false) {
      console.error('提交失败', error)
    }
  } finally {
    submitLoading.value = false
  }
}

// 重置表单
const handleReset = () => {
  formRef.value?.resetFields()
  selectedChild.value = {}
  selectedVaccine.value = {}
  formData.vaccinationDate = new Date().toISOString().split('T')[0]
  formData.vaccinationTime = new Date().toTimeString().split(' ')[0]
  formData.nextDoseDate = null
}

// 初始化
onMounted(async () => {
  await loadVaccines()
  await loadClinics()

  // 检查是否从预约列表跳转过来
  const query = route.query
  if (query.appointmentId) {
    appointmentId.value = query.appointmentId
    fromAppointment.value = true

    // 自动填充预约信息
    if (query.childId) {
      formData.childId = Number(query.childId)
      // 设置选中的儿童信息用于显示
      selectedChild.value = {
        id: Number(query.childId),
        childName: query.childName || ''
      }
    }
    if (query.vaccineId) {
      formData.vaccineId = Number(query.vaccineId)
      // 设置选中的疫苗信息
      const vaccine = vaccineList.value.find(v => v.id === formData.vaccineId)
      if (vaccine) {
        selectedVaccine.value = vaccine
        // 自动填充参考价格
        if (vaccine.price) {
          referencePrice.value = vaccine.price
          formData.paymentAmount = vaccine.price
        }
      }
    }
    if (query.doseNumber) {
      formData.doseNumber = Number(query.doseNumber)
    }
    if (query.clinicId) {
      formData.clinicId = Number(query.clinicId)
      // 确保门诊列表包含该门诊
      const clinicId = Number(query.clinicId)
      if (!clinicList.value.find(c => c.id === clinicId)) {
        clinicList.value.push({
          id: clinicId,
          clinicName: query.clinicName || `门诊${clinicId}`
        })
      }
    }
    // 自动获取批次号（从疫苗表中读取）
    if (formData.vaccineId && formData.doseNumber) {
      await fetchBatchNumber()
    }
  }
})
</script>

<style scoped>
.page-container {
  padding: 20px;
  min-height: calc(100vh - 60px);
}

.form-card {
  max-width: 900px;
  margin: 0 auto;
  border-radius: 8px;
  overflow: hidden;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-title {
  font-size: 18px;
  font-weight: 600;
  color: rgba(255,255,255,0.9);
}

.vaccination-form {
  padding: 20px;
}

.divider-text {
  margin-left: 8px;
  font-weight: 600;
  color: rgba(255,255,255,0.65);
}

.price-input {
  width: 100%;
}

.payment-input {
  width: 100%;
}

.payment-tip {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #E6A23C;
  font-size: 13px;
  margin-top: 8px;
  padding: 12px 16px;
  background-color: rgba(230,162,60,0.1);
  border-radius: 4px;
  border-left: 3px solid #E6A23C;
}

.payment-tip span {
  flex: 1;
  line-height: 1.6;
}

.next-dose-tip {
  color: rgba(255,255,255,0.45);
  font-size: 12px;
  margin-top: 5px;
  padding: 8px 12px;
  background-color: rgba(255,255,255,0.04);
  border-radius: 4px;
  border-left: 3px solid rgba(255,255,255,0.2);
}

.submit-btn {
  min-width: 120px;
  height: 40px;
  font-size: 15px;
  font-weight: 500;
}

.reset-btn {
  min-width: 100px;
  height: 40px;
  font-size: 15px;
  margin-left: 12px;
}

:deep(.el-divider) {
  margin: 28px 0 20px;
}

:deep(.el-divider__text) {
  display: flex;
  align-items: center;
  background-color: transparent;
  padding: 0 12px;
  font-size: 14px;
}

:deep(.el-form-item) {
  margin-bottom: 22px;
}

:deep(.el-input__inner),
:deep(.el-textarea__inner) {
  border-radius: 4px;
}

:deep(.el-select) {
  width: 100%;
}
</style>