<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">🦁 动物管理</h1>
      <button 
        v-if="canCreateAnimal" 
        class="btn btn-primary" 
        @click="openModal()"
      >
        ➕ 新增动物
      </button>
    </div>

    <div class="card table-card">
      <table class="data-table">
        <thead>
          <tr>
            <th>头像</th>
            <th>名称</th>
            <th>物种</th>
            <th>品种</th>
            <th>年龄</th>
            <th>性别</th>
            <th>区域</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="animal in animals" :key="animal.id">
            <td>
              <span class="animal-avatar">{{ animal.avatar || '🐾' }}</span>
            </td>
            <td>{{ animal.name }}</td>
            <td>{{ animal.species }}</td>
            <td>{{ animal.breed || '-' }}</td>
            <td>{{ animal.age || '-' }}</td>
            <td>
              <span class="gender-tag" :class="animal.gender">
                {{ animal.gender === 'male' ? '♂ 公' : animal.gender === 'female' ? '♀ 母' : '-' }}
              </span>
            </td>
            <td>
              <span class="area-tag">{{ animal.area || '-' }}</span>
            </td>
            <td class="actions">
              <button 
                class="action-btn view" 
                @click="viewDetail(animal)"
                title="查看详情"
              >👁️</button>
              <button 
                v-if="canEditAnimal" 
                class="action-btn edit" 
                @click="openModal(animal)"
                title="编辑"
              >✏️</button>
              <button 
                v-if="canDeleteAnimal" 
                class="action-btn delete" 
                @click="deleteAnimal(animal)"
                title="删除"
              >🗑️</button>
            </td>
          </tr>
          <tr v-if="animals.length === 0">
            <td colspan="8" class="empty-row">
              <span class="empty-icon">🦒</span>
              <p>暂无动物数据</p>
            </td>
          </tr>
        </tbody>
      </table>

      <Pagination
        v-model:page="pagination.page"
        v-model:pageSize="pagination.pageSize"
        :total="pagination.total"
        :totalPages="pagination.totalPages"
        @change="loadData"
      />
    </div>

    <div v-if="showModal" class="modal-overlay" @click.self="closeModal">
      <div class="modal card">
        <div class="modal-header">
          <h2>{{ editingAnimal ? '✏️ 编辑动物' : '➕ 新增动物' }}</h2>
          <button class="close-btn" @click="closeModal">✕</button>
        </div>

        <div class="modal-body">
          <div class="form-row">
            <div class="form-group">
              <label>名称 <span class="required">*</span></label>
              <input v-model="form.name" class="input-field" placeholder="请输入动物名称" />
            </div>
            <div class="form-group">
              <label>物种 <span class="required">*</span></label>
              <input v-model="form.species" class="input-field" placeholder="如：大熊猫、狮子" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>品种</label>
              <input v-model="form.breed" class="input-field" placeholder="请输入品种" />
            </div>
            <div class="form-group">
              <label>年龄</label>
              <input v-model="form.age" class="input-field" placeholder="如：5岁" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>性别</label>
              <select v-model="form.gender" class="input-field">
                <option value="">请选择</option>
                <option value="male">公</option>
                <option value="female">母</option>
              </select>
            </div>
            <div class="form-group">
              <label>活动区域 <span class="required">*</span></label>
              <input v-model="form.area" class="input-field" placeholder="如：猛兽区、熊猫馆" />
            </div>
          </div>
          <div class="form-group">
            <label>头像</label>
            <div class="avatar-picker">
              <span
                v-for="emoji in avatarOptions"
                :key="emoji"
                class="avatar-option"
                :class="{ selected: form.avatar === emoji }"
                @click="form.avatar = emoji"
              >{{ emoji }}</span>
            </div>
          </div>
          <div class="form-group">
            <label>简介描述</label>
            <textarea v-model="form.description" class="input-field textarea" placeholder="请输入动物简介" rows="3"></textarea>
          </div>
          <div class="form-group">
            <label>导游介绍信息</label>
            <textarea v-model="form.introduction" class="input-field textarea" placeholder="请输入导游用的介绍信息" rows="3"></textarea>
          </div>
        </div>

        <div class="modal-footer">
          <button class="btn btn-outline" @click="closeModal">取消</button>
          <button class="btn btn-primary" @click="saveAnimal">保存</button>
        </div>
      </div>
    </div>

    <div v-if="showDetail" class="modal-overlay detail-modal" @click.self="closeDetail">
      <div class="modal card detail-content">
        <div class="modal-header">
          <h2>{{ selectedAnimal?.avatar || '🐾' }} {{ selectedAnimal?.name }} - 详细信息</h2>
          <button class="close-btn" @click="closeDetail">✕</button>
        </div>

        <div class="detail-body">
          <div class="detail-tabs">
            <button 
              class="tab-btn" 
              :class="{ active: activeTab === 'info' }"
              @click="activeTab = 'info'"
            >基本信息</button>
            <button 
              class="tab-btn" 
              :class="{ active: activeTab === 'habit' }"
              @click="activeTab = 'habit'"
            >生活习性</button>
            <button 
              class="tab-btn" 
              :class="{ active: activeTab === 'health' }"
              @click="activeTab = 'health'"
            >健康记录</button>
            <button 
              class="tab-btn" 
              :class="{ active: activeTab === 'diet' }"
              @click="activeTab = 'diet'"
            >饮食记录</button>
          </div>

          <div v-if="activeTab === 'info'" class="tab-content">
            <div class="info-grid">
              <div class="info-item">
                <span class="info-label">物种</span>
                <span class="info-value">{{ selectedAnimal?.species || '-' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">品种</span>
                <span class="info-value">{{ selectedAnimal?.breed || '-' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">年龄</span>
                <span class="info-value">{{ selectedAnimal?.age || '-' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">性别</span>
                <span class="info-value">{{ selectedAnimal?.gender === 'male' ? '公' : selectedAnimal?.gender === 'female' ? '母' : '-' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">活动区域</span>
                <span class="info-value">{{ selectedAnimal?.area || '-' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">创建时间</span>
                <span class="info-value">{{ formatDate(selectedAnimal?.createdAt) }}</span>
              </div>
            </div>
            <div class="info-section" v-if="selectedAnimal?.description">
              <h4>简介描述</h4>
              <p>{{ selectedAnimal.description }}</p>
            </div>
            <div class="info-section" v-if="selectedAnimal?.introduction">
              <h4>导游介绍</h4>
              <p class="intro-text">{{ selectedAnimal.introduction }}</p>
            </div>
          </div>

          <div v-if="activeTab === 'habit'" class="tab-content">
            <div v-if="!isKeeper" class="habit-display">
              <div class="habit-item" v-if="animalHabit?.activityPattern">
                <span class="habit-label">活动规律</span>
                <span class="habit-value">{{ animalHabit.activityPattern }}</span>
              </div>
              <div class="habit-item" v-if="animalHabit?.socialBehavior">
                <span class="habit-label">社交行为</span>
                <span class="habit-value">{{ animalHabit.socialBehavior }}</span>
              </div>
              <div class="habit-item" v-if="animalHabit?.preferredEnvironment">
                <span class="habit-label">偏好环境</span>
                <span class="habit-value">{{ animalHabit.preferredEnvironment }}</span>
              </div>
              <div class="habit-item" v-if="animalHabit?.sleepingHabits">
                <span class="habit-label">睡眠习惯</span>
                <span class="habit-value">{{ animalHabit.sleepingHabits }}</span>
              </div>
              <div class="habit-item" v-if="animalHabit?.specialNeeds">
                <span class="habit-label">特殊需求</span>
                <span class="habit-value">{{ animalHabit.specialNeeds }}</span>
              </div>
              <div class="habit-item" v-if="animalHabit?.notes">
                <span class="habit-label">备注</span>
                <span class="habit-value">{{ animalHabit.notes }}</span>
              </div>
              <div v-if="!animalHabit" class="empty-section">
                <span class="empty-icon">📝</span>
                <p>暂无生活习性记录</p>
              </div>
            </div>
            <div v-else class="habit-form">
              <div class="form-group">
                <label>活动规律</label>
                <input v-model="habitForm.activityPattern" class="input-field" placeholder="如：白天活动，夜间休息" />
              </div>
              <div class="form-group">
                <label>社交行为</label>
                <input v-model="habitForm.socialBehavior" class="input-field" placeholder="如：群居，喜欢与同类互动" />
              </div>
              <div class="form-group">
                <label>偏好环境</label>
                <input v-model="habitForm.preferredEnvironment" class="input-field" placeholder="如：温暖湿润的环境" />
              </div>
              <div class="form-group">
                <label>睡眠习惯</label>
                <input v-model="habitForm.sleepingHabits" class="input-field" placeholder="如：每天睡眠约10小时" />
              </div>
              <div class="form-group">
                <label>特殊需求</label>
                <input v-model="habitForm.specialNeeds" class="input-field" placeholder="如：需要定期修剪指甲" />
              </div>
              <div class="form-group">
                <label>备注</label>
                <textarea v-model="habitForm.notes" class="input-field textarea" rows="2"></textarea>
              </div>
              <button class="btn btn-primary" @click="saveHabit">💾 保存</button>
            </div>
          </div>

          <div v-if="activeTab === 'health'" class="tab-content">
            <div class="record-header">
              <h3>健康记录</h3>
              <button 
                v-if="isKeeper" 
                class="btn btn-primary btn-sm"
                @click="openHealthModal()"
              >➕ 新增记录</button>
            </div>
            <div class="record-list">
              <div v-for="record in healthRecords" :key="record.id" class="record-card">
                <div class="record-header-row">
                  <span class="record-date">{{ record.recordDate }}</span>
                  <span class="health-status" :class="getStatusClass(record.healthStatus)">
                    {{ record.healthStatus || '未记录' }}
                  </span>
                  <div class="record-actions" v-if="isKeeper">
                    <button class="mini-btn" @click="editHealthRecord(record)">✏️</button>
                    <button class="mini-btn danger" @click="deleteHealthRecord(record)">🗑️</button>
                  </div>
                </div>
                <div class="record-details">
                  <div v-if="record.symptoms" class="record-detail">
                    <span class="detail-label">症状：</span>{{ record.symptoms }}
                  </div>
                  <div v-if="record.treatment" class="record-detail">
                    <span class="detail-label">治疗：</span>{{ record.treatment }}
                  </div>
                  <div v-if="record.veterinarian" class="record-detail">
                    <span class="detail-label">兽医：</span>{{ record.veterinarian }}
                  </div>
                  <div v-if="record.notes" class="record-detail">
                    <span class="detail-label">备注：</span>{{ record.notes }}
                  </div>
                </div>
              </div>
              <div v-if="healthRecords.length === 0" class="empty-section">
                <span class="empty-icon">💊</span>
                <p>暂无健康记录</p>
              </div>
            </div>
          </div>

          <div v-if="activeTab === 'diet'" class="tab-content">
            <div class="record-header">
              <h3>饮食饮水记录</h3>
              <button 
                v-if="isKeeper" 
                class="btn btn-primary btn-sm"
                @click="openDietModal()"
              >➕ 新增记录</button>
            </div>
            <div class="record-list">
              <div v-for="diet in diets" :key="diet.id" class="record-card">
                <div class="record-header-row">
                  <span class="record-date">{{ diet.recordDate }}</span>
                  <div class="record-actions" v-if="isKeeper">
                    <button class="mini-btn" @click="editDiet(diet)">✏️</button>
                    <button class="mini-btn danger" @click="deleteDiet(diet)">🗑️</button>
                  </div>
                </div>
                <div class="record-details">
                  <div v-if="diet.foodType" class="record-detail">
                    <span class="detail-label">食物类型：</span>{{ diet.foodType }}
                  </div>
                  <div v-if="diet.foodAmount" class="record-detail">
                    <span class="detail-label">食量：</span>{{ diet.foodAmount }}
                  </div>
                  <div v-if="diet.waterAmount" class="record-detail">
                    <span class="detail-label">饮水量：</span>{{ diet.waterAmount }}
                  </div>
                  <div v-if="diet.feedingFrequency" class="record-detail">
                    <span class="detail-label">喂食频率：</span>{{ diet.feedingFrequency }}
                  </div>
                  <div v-if="diet.dietaryRestrictions" class="record-detail">
                    <span class="detail-label">饮食限制：</span>{{ diet.dietaryRestrictions }}
                  </div>
                  <div v-if="diet.notes" class="record-detail">
                    <span class="detail-label">备注：</span>{{ diet.notes }}
                  </div>
                </div>
              </div>
              <div v-if="diets.length === 0" class="empty-section">
                <span class="empty-icon">🍖</span>
                <p>暂无饮食记录</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-if="showHealthModal" class="modal-overlay" @click.self="closeHealthModal">
      <div class="modal card small-modal">
        <div class="modal-header">
          <h2>{{ editingHealthRecord ? '✏️ 编辑健康记录' : '➕ 新增健康记录' }}</h2>
          <button class="close-btn" @click="closeHealthModal">✕</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>记录日期</label>
            <input v-model="healthForm.recordDate" type="date" class="input-field" />
          </div>
          <div class="form-group">
            <label>健康状态</label>
            <select v-model="healthForm.healthStatus" class="input-field">
              <option value="">请选择</option>
              <option value="健康">健康</option>
              <option value="良好">良好</option>
              <option value="一般">一般</option>
              <option value="需观察">需观察</option>
              <option value="治疗中">治疗中</option>
            </select>
          </div>
          <div class="form-group">
            <label>症状</label>
            <textarea v-model="healthForm.symptoms" class="input-field textarea" rows="2"></textarea>
          </div>
          <div class="form-group">
            <label>治疗措施</label>
            <textarea v-model="healthForm.treatment" class="input-field textarea" rows="2"></textarea>
          </div>
          <div class="form-group">
            <label>兽医</label>
            <input v-model="healthForm.veterinarian" class="input-field" />
          </div>
          <div class="form-group">
            <label>备注</label>
            <textarea v-model="healthForm.notes" class="input-field textarea" rows="2"></textarea>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-outline" @click="closeHealthModal">取消</button>
          <button class="btn btn-primary" @click="saveHealthRecord">保存</button>
        </div>
      </div>
    </div>

    <div v-if="showDietModal" class="modal-overlay" @click.self="closeDietModal">
      <div class="modal card small-modal">
        <div class="modal-header">
          <h2>{{ editingDiet ? '✏️ 编辑饮食记录' : '➕ 新增饮食记录' }}</h2>
          <button class="close-btn" @click="closeDietModal">✕</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>记录日期</label>
            <input v-model="dietForm.recordDate" type="date" class="input-field" />
          </div>
          <div class="form-group">
            <label>食物类型</label>
            <input v-model="dietForm.foodType" class="input-field" placeholder="如：竹子、肉类" />
          </div>
          <div class="form-group">
            <label>食量</label>
            <input v-model="dietForm.foodAmount" class="input-field" placeholder="如：20kg/天" />
          </div>
          <div class="form-group">
            <label>饮水量</label>
            <input v-model="dietForm.waterAmount" class="input-field" placeholder="如：10L/天" />
          </div>
          <div class="form-group">
            <label>喂食频率</label>
            <input v-model="dietForm.feedingFrequency" class="input-field" placeholder="如：每天2次" />
          </div>
          <div class="form-group">
            <label>饮食限制</label>
            <input v-model="dietForm.dietaryRestrictions" class="input-field" placeholder="如：禁食甜食" />
          </div>
          <div class="form-group">
            <label>备注</label>
            <textarea v-model="dietForm.notes" class="input-field textarea" rows="2"></textarea>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-outline" @click="closeDietModal">取消</button>
          <button class="btn btn-primary" @click="saveDiet">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { 
  getAnimals, createAnimal, updateAnimal, deleteAnimal as apiDeleteAnimal,
  getAnimalHabit, saveAnimalHabit,
  getHealthRecords, createHealthRecord, updateHealthRecord, deleteHealthRecord as apiDeleteHealthRecord,
  getDiets, createDiet, updateDiet, deleteDiet as apiDeleteDiet
} from '@/api/animals'
import { useAuthStore } from '@/stores/auth'
import Pagination from '@/components/Pagination.vue'

const authStore = useAuthStore()

const animals = ref([])
const showModal = ref(false)
const editingAnimal = ref(null)
const showDetail = ref(false)
const selectedAnimal = ref(null)
const activeTab = ref('info')

const animalHabit = ref(null)
const healthRecords = ref([])
const diets = ref([])

const showHealthModal = ref(false)
const editingHealthRecord = ref(null)
const showDietModal = ref(false)
const editingDiet = ref(null)

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0,
  totalPages: 1
})

const avatarOptions = ['🐼', '🦁', '🐯', '🐘', '🦒', '🐒', '🐻', '🦊', '🐰', '🐨', '🦜', '🐍', '🦉', '🐧', '🦓', '🦒']

const defaultForm = {
  id: null,
  name: '',
  species: '',
  breed: '',
  age: '',
  gender: '',
  area: '',
  description: '',
  introduction: '',
  avatar: '🦁'
}

const form = reactive({ ...defaultForm })

const defaultHabitForm = {
  id: null,
  animalId: null,
  activityPattern: '',
  socialBehavior: '',
  preferredEnvironment: '',
  sleepingHabits: '',
  specialNeeds: '',
  notes: ''
}

const habitForm = reactive({ ...defaultHabitForm })

const defaultHealthForm = {
  id: null,
  recordDate: '',
  healthStatus: '',
  symptoms: '',
  treatment: '',
  veterinarian: '',
  notes: ''
}

const healthForm = reactive({ ...defaultHealthForm })

const defaultDietForm = {
  id: null,
  recordDate: '',
  foodType: '',
  foodAmount: '',
  waterAmount: '',
  feedingFrequency: '',
  dietaryRestrictions: '',
  notes: ''
}

const dietForm = reactive({ ...defaultDietForm })

const isAdmin = computed(() => authStore.hasRole('ADMIN'))
const isKeeper = computed(() => authStore.hasRole('KEEPER'))
const isTourGuider = computed(() => authStore.hasRole('TOUR_GUIDER'))

const canCreateAnimal = computed(() => isAdmin.value)
const canEditAnimal = computed(() => isAdmin.value)
const canDeleteAnimal = computed(() => isAdmin.value)

const today = new Date().toISOString().split('T')[0]

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleDateString('zh-CN')
}

const getStatusClass = (status) => {
  const map = {
    '健康': 'good',
    '良好': 'good',
    '一般': 'normal',
    '需观察': 'warning',
    '治疗中': 'danger'
  }
  return map[status] || ''
}

const loadData = async () => {
  try {
    const res = await getAnimals({ page: pagination.page, pageSize: pagination.pageSize })
    animals.value = res.data.data || []
    pagination.total = res.data.total || 0
    pagination.totalPages = res.data.totalPages || 1
  } catch (e) {
    if (e.response?.status === 403) {
      alert(e.response.data?.message || '无权限')
    } else {
      console.error('加载数据失败', e)
    }
  }
}

const openModal = (animal = null) => {
  editingAnimal.value = animal
  if (animal) {
    Object.assign(form, { ...animal })
  } else {
    Object.assign(form, { ...defaultForm })
  }
  showModal.value = true
}

const closeModal = () => {
  showModal.value = false
  editingAnimal.value = null
}

const saveAnimal = async () => {
  try {
    if (!form.name || !form.species || !form.area) {
      alert('请填写必填项')
      return
    }
    if (editingAnimal.value) {
      await updateAnimal(form.id, form)
    } else {
      await createAnimal(form)
    }
    closeModal()
    loadData()
  } catch (e) {
    if (e.response?.status === 403) {
      alert(e.response.data?.message || '无权限操作')
    } else {
      alert(e.response?.data?.message || '保存失败')
    }
  }
}

const deleteAnimal = async (animal) => {
  if (confirm(`确定要删除动物 "${animal.name}" 吗？`)) {
    try {
      await apiDeleteAnimal(animal.id)
      loadData()
    } catch (e) {
      if (e.response?.status === 403) {
        alert(e.response.data?.message || '无权限删除')
      } else {
        alert('删除失败')
      }
    }
  }
}

const viewDetail = async (animal) => {
  selectedAnimal.value = animal
  activeTab.value = 'info'
  showDetail.value = true
  
  try {
    const [habitRes, healthRes, dietRes] = await Promise.all([
      getAnimalHabit(animal.id),
      getHealthRecords(animal.id),
      getDiets(animal.id)
    ])
    animalHabit.value = habitRes.data.data
    healthRecords.value = healthRes.data.data || []
    diets.value = dietRes.data.data || []
    
    if (animalHabit.value) {
      Object.assign(habitForm, { ...animalHabit.value })
    } else {
      Object.assign(habitForm, { ...defaultHabitForm, animalId: animal.id })
    }
  } catch (e) {
    console.error('加载详情失败', e)
  }
}

const closeDetail = () => {
  showDetail.value = false
  selectedAnimal.value = null
  animalHabit.value = null
  healthRecords.value = []
  diets.value = []
}

const saveHabit = async () => {
  try {
    habitForm.animalId = selectedAnimal.value.id
    const res = await saveAnimalHabit(selectedAnimal.value.id, habitForm)
    animalHabit.value = res.data.data
    alert('保存成功')
  } catch (e) {
    if (e.response?.status === 403) {
      alert(e.response.data?.message || '无权限操作')
    } else {
      alert('保存失败')
    }
  }
}

const openHealthModal = (record = null) => {
  editingHealthRecord.value = record
  if (record) {
    Object.assign(healthForm, { ...record })
  } else {
    Object.assign(healthForm, { ...defaultHealthForm, recordDate: today })
  }
  showHealthModal.value = true
}

const closeHealthModal = () => {
  showHealthModal.value = false
  editingHealthRecord.value = null
}

const editHealthRecord = (record) => {
  openHealthModal(record)
}

const saveHealthRecord = async () => {
  try {
    if (editingHealthRecord.value) {
      await updateHealthRecord(healthForm.id, healthForm)
    } else {
      await createHealthRecord(selectedAnimal.value.id, healthForm)
    }
    closeHealthModal()
    const res = await getHealthRecords(selectedAnimal.value.id)
    healthRecords.value = res.data.data || []
  } catch (e) {
    if (e.response?.status === 403) {
      alert(e.response.data?.message || '无权限操作')
    } else {
      alert('保存失败')
    }
  }
}

const deleteHealthRecord = async (record) => {
  if (confirm('确定要删除这条健康记录吗？')) {
    try {
      await apiDeleteHealthRecord(record.id)
      const res = await getHealthRecords(selectedAnimal.value.id)
      healthRecords.value = res.data.data || []
    } catch (e) {
      if (e.response?.status === 403) {
        alert(e.response.data?.message || '无权限删除')
      } else {
        alert('删除失败')
      }
    }
  }
}

const openDietModal = (diet = null) => {
  editingDiet.value = diet
  if (diet) {
    Object.assign(dietForm, { ...diet })
  } else {
    Object.assign(dietForm, { ...defaultDietForm, recordDate: today })
  }
  showDietModal.value = true
}

const closeDietModal = () => {
  showDietModal.value = false
  editingDiet.value = null
}

const editDiet = (diet) => {
  openDietModal(diet)
}

const saveDiet = async () => {
  try {
    if (editingDiet.value) {
      await updateDiet(dietForm.id, dietForm)
    } else {
      await createDiet(selectedAnimal.value.id, dietForm)
    }
    closeDietModal()
    const res = await getDiets(selectedAnimal.value.id)
    diets.value = res.data.data || []
  } catch (e) {
    if (e.response?.status === 403) {
      alert(e.response.data?.message || '无权限操作')
    } else {
      alert('保存失败')
    }
  }
}

const deleteDiet = async (diet) => {
  if (confirm('确定要删除这条饮食记录吗？')) {
    try {
      await apiDeleteDiet(diet.id)
      const res = await getDiets(selectedAnimal.value.id)
      diets.value = res.data.data || []
    } catch (e) {
      if (e.response?.status === 403) {
        alert(e.response.data?.message || '无权限删除')
      } else {
        alert('删除失败')
      }
    }
  }
}

onMounted(loadData)
</script>

<style scoped>
.page-container {
  max-width: 100%;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  font-size: 24px;
  color: var(--primary-dark);
  display: flex;
  align-items: center;
  gap: 10px;
}

.table-card {
  padding: 0;
  overflow: hidden;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th,
.data-table td {
  padding: 14px 16px;
  text-align: left;
  border-bottom: 1px solid var(--border-color);
}

.data-table th {
  background: linear-gradient(135deg, #e8f5e9, #f1f8e9);
  color: var(--primary-dark);
  font-weight: 600;
  font-size: 13px;
}

.data-table tbody tr:hover {
  background: #f5fcf5;
}

.animal-avatar {
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #fff3e0, #ffe0b2);
  border-radius: 50%;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.gender-tag {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
}

.gender-tag.male {
  background: linear-gradient(135deg, #e3f2fd, #bbdefb);
  color: #1565c0;
}

.gender-tag.female {
  background: linear-gradient(135deg, #fce4ec, #f8bbd9);
  color: #c2185b;
}

.area-tag {
  display: inline-block;
  padding: 4px 12px;
  background: linear-gradient(135deg, #e8f5e9, #c8e6c9);
  color: #2e7d32;
  border-radius: 12px;
  font-size: 12px;
}

.actions {
  display: flex;
  gap: 8px;
}

.action-btn {
  width: 32px;
  height: 32px;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  transition: var(--transition);
}

.action-btn.view {
  background: #e3f2fd;
}

.action-btn.view:hover {
  background: #bbdefb;
}

.action-btn.edit {
  background: #fff3e0;
}

.action-btn.edit:hover {
  background: #ffe0b2;
}

.action-btn.delete {
  background: #ffebee;
}

.action-btn.delete:hover {
  background: #ffcdd2;
}

.empty-row {
  text-align: center;
  padding: 60px 20px;
}

.empty-icon {
  font-size: 48px;
  display: block;
  margin-bottom: 12px;
}

.empty-row p {
  color: var(--text-muted);
}

.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal {
  width: 500px;
  max-height: 90vh;
  overflow-y: auto;
  padding: 0;
}

.modal.small-modal {
  width: 420px;
}

.modal.detail-content {
  width: 700px;
  max-width: 90vw;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid var(--border-color);
}

.modal-header h2 {
  font-size: 18px;
  color: var(--primary-dark);
  margin: 0;
}

.close-btn {
  width: 32px;
  height: 32px;
  border: none;
  background: #f5f5f5;
  border-radius: 50%;
  cursor: pointer;
  font-size: 16px;
}

.modal-body {
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.form-group label {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.form-group label .required {
  color: #f44336;
}

.textarea {
  min-height: 60px;
  resize: vertical;
}

.avatar-picker {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.avatar-option {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  border: 2px solid var(--border-color);
  border-radius: 8px;
  cursor: pointer;
  transition: var(--transition);
}

.avatar-option:hover {
  border-color: var(--primary-light);
}

.avatar-option.selected {
  border-color: var(--primary-color);
  background: #e8f5e9;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 24px;
  border-top: 1px solid var(--border-color);
}

.detail-body {
  padding: 24px;
}

.detail-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
  border-bottom: 2px solid var(--border-color);
  padding-bottom: 0;
}

.tab-btn {
  padding: 10px 20px;
  border: none;
  background: none;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  color: var(--text-muted);
  border-bottom: 2px solid transparent;
  margin-bottom: -2px;
  transition: var(--transition);
}

.tab-btn:hover {
  color: var(--primary-color);
}

.tab-btn.active {
  color: var(--primary-color);
  border-bottom-color: var(--primary-color);
}

.tab-content {
  min-height: 300px;
}

.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-bottom: 20px;
}

.info-item {
  padding: 12px 16px;
  background: #f8faf8;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 12px;
  color: var(--text-muted);
}

.info-value {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
}

.info-section {
  margin-top: 20px;
}

.info-section h4 {
  font-size: 14px;
  color: var(--primary-dark);
  margin-bottom: 8px;
}

.info-section p {
  padding: 12px;
  background: #f8faf8;
  border-radius: 8px;
  line-height: 1.6;
}

.intro-text {
  border-left: 3px solid var(--primary-color);
  padding-left: 12px;
}

.habit-display {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.habit-item {
  display: flex;
  gap: 12px;
  padding: 12px 16px;
  background: #f8faf8;
  border-radius: 8px;
}

.habit-label {
  min-width: 80px;
  font-size: 13px;
  color: var(--text-muted);
  font-weight: 500;
}

.habit-value {
  font-size: 14px;
  color: var(--text-primary);
}

.habit-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.record-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.record-header h3 {
  font-size: 16px;
  color: var(--primary-dark);
  margin: 0;
}

.btn-sm {
  padding: 6px 14px;
  font-size: 12px;
}

.record-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.record-card {
  padding: 16px;
  background: #f8faf8;
  border-radius: 8px;
  border-left: 3px solid var(--primary-light);
}

.record-header-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.record-date {
  font-weight: 600;
  color: var(--primary-dark);
}

.health-status {
  padding: 2px 10px;
  border-radius: 10px;
  font-size: 12px;
}

.health-status.good {
  background: #e8f5e9;
  color: #2e7d32;
}

.health-status.normal {
  background: #fff3e0;
  color: #ef6c00;
}

.health-status.warning {
  background: #fff8e1;
  color: #f57c00;
}

.health-status.danger {
  background: #ffebee;
  color: #c62828;
}

.record-actions {
  margin-left: auto;
  display: flex;
  gap: 4px;
}

.mini-btn {
  width: 24px;
  height: 24px;
  border: none;
  background: #e0e0e0;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
}

.mini-btn.danger {
  background: #ffcdd2;
}

.record-details {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.record-detail {
  font-size: 13px;
  color: var(--text-secondary);
}

.detail-label {
  font-weight: 500;
  color: var(--text-muted);
}

.empty-section {
  text-align: center;
  padding: 40px 20px;
}

.empty-section .empty-icon {
  font-size: 36px;
}

.empty-section p {
  color: var(--text-muted);
  margin-top: 8px;
}
</style>
