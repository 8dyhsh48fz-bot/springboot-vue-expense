<template>
  <main class="page">
    <header>
      <h1>个人记账</h1>
      <button class="primary" @click="openCreate">+ 新增账目</button>
    </header>

    <p v-if="error" class="error">{{ error }}</p>
    <p v-if="notice" class="notice">{{ notice }}</p>

    <section class="toolbar">
      <label>
        月份
        <input v-model="filters.month" type="month" @change="reload" />
      </label>
      <label>
        类型
        <select v-model="filters.type" @change="onTypeFilterChange">
          <option value="">全部</option>
          <option value="EXPENSE">支出</option>
          <option value="INCOME">收入</option>
        </select>
      </label>
      <label>
        分类
        <select v-model="filters.categoryId" @change="reload">
          <option value="">全部</option>
          <option v-for="c in filterCategories" :key="c.id" :value="c.id">
            {{ c.name }}（{{ c.type === 'INCOME' ? '收入' : '支出' }}）
          </option>
        </select>
      </label>
    </section>

    <StatsCards :stats="stats" :month="filters.month" />

    <div v-if="showForm" ref="formWrap">
      <RecordForm
        :categories="categories"
        :record="editingRecord"
        :saving="saving"
        :default-date="defaultDate"
        @save="saveRecord"
        @cancel="closeForm"
      />
    </div>

    <section class="table-wrap">
      <table>
        <thead>
          <tr>
            <th>日期</th>
            <th>分类</th>
            <th>类型</th>
            <th class="num">金额</th>
            <th>备注</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="r in records" :key="r.id">
            <td>{{ r.recordDate }}</td>
            <td>{{ r.categoryName }}</td>
            <td>{{ r.type === 'INCOME' ? '收入' : '支出' }}</td>
            <td class="num" :class="r.type === 'INCOME' ? 'income' : 'expense'">
              {{ r.type === 'INCOME' ? '+' : '-' }}¥ {{ Number(r.amount).toFixed(2) }}
            </td>
            <td>{{ r.note || '-' }}</td>
            <td class="ops">
              <button @click="openEdit(r)">编辑</button>
              <button class="danger" @click="removeRecord(r)">删除</button>
            </td>
          </tr>
          <tr v-if="!loading && records.length === 0">
            <td colspan="6" class="empty">
              {{ filters.type || filters.categoryId ? '当前筛选条件下没有账目' : '这个月还没有账目' }}
            </td>
          </tr>
          <tr v-if="loading">
            <td colspan="6" class="empty">加载中…</td>
          </tr>
        </tbody>
      </table>
    </section>

    <section class="categories">
      <h3>分类管理</h3>
      <form class="cat-form" @submit.prevent="addCategory">
        <input v-model.trim="newCategory.name" placeholder="新分类名称" maxlength="50" required />
        <select v-model="newCategory.type">
          <option value="EXPENSE">支出</option>
          <option value="INCOME">收入</option>
        </select>
        <button type="submit">添加分类</button>
      </form>
      <ul class="cat-list">
        <li v-for="c in categories" :key="c.id">
          <form
            v-if="editingCategoryId === c.id"
            class="cat-edit"
            @submit.prevent="saveCategoryEdit(c)"
          >
            <input v-model.trim="categoryDraft.name" maxlength="50" required />
            <select v-model="categoryDraft.type">
              <option value="EXPENSE">支出</option>
              <option value="INCOME">收入</option>
            </select>
            <input
              v-model="categoryDraft.sortOrder"
              class="sort-input"
              type="number"
              placeholder="排序（可空）"
            />
            <button type="submit" class="primary" :disabled="savingCategory">
              {{ savingCategory ? '保存中…' : '保存' }}
            </button>
            <button type="button" :disabled="savingCategory" @click="cancelCategoryEdit">
              取消
            </button>
          </form>
          <template v-else>
            <span>
              {{ c.name }} · {{ c.type === 'INCOME' ? '收入' : '支出' }}
              <template v-if="c.sortOrder != null"> · 排序 {{ c.sortOrder }}</template>
            </span>
            <span class="cat-actions">
              <button @click="startCategoryEdit(c)">编辑</button>
              <button class="danger" @click="removeCategory(c)">删除</button>
            </span>
          </template>
        </li>
      </ul>
    </section>
  </main>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { categoryApi, recordApi, statsApi } from './api/index.js'
import { formatLocalDate, formatLocalMonth } from './utils/date.js'
import RecordForm from './components/RecordForm.vue'
import StatsCards from './components/StatsCards.vue'

const categories = ref([])
const records = ref([])
const stats = ref(null)
const loading = ref(false)
const error = ref('')
const notice = ref('')
const showForm = ref(false)
const editingRecord = ref(null)
const saving = ref(false)
const formWrap = ref(null)

const filters = reactive({
  month: formatLocalMonth(), // yyyy-MM, local time
  type: '',
  categoryId: ''
})

const newCategory = reactive({ name: '', type: 'EXPENSE' })

// Inline category editing: one row at a time.
const editingCategoryId = ref(null)
const categoryDraft = reactive({ name: '', type: 'EXPENSE', sortOrder: '' })
const savingCategory = ref(false)

// Category options follow the type filter.
const filterCategories = computed(() =>
  filters.type ? categories.value.filter((c) => c.type === filters.type) : categories.value
)

// Default date for a new record: today in the current month, otherwise
// the first day of the month being viewed.
const defaultDate = computed(() =>
  !filters.month || filters.month === formatLocalMonth()
    ? formatLocalDate()
    : `${filters.month}-01`
)

// Race guard: only the latest reload may write state.
let requestId = 0

async function loadCategories() {
  categories.value = await categoryApi.list()
}

async function reload() {
  if (!filters.month) filters.month = formatLocalMonth()
  const myId = ++requestId
  loading.value = true
  error.value = ''
  try {
    const params = { month: filters.month }
    if (filters.type) params.type = filters.type
    if (filters.categoryId) params.categoryId = filters.categoryId
    const [recordList, monthly] = await Promise.all([
      recordApi.list(params),
      statsApi.monthly(filters.month)
    ])
    if (myId !== requestId) return
    records.value = recordList
    stats.value = monthly
  } catch (e) {
    if (myId !== requestId) return
    error.value = e.message
  } finally {
    if (myId === requestId) loading.value = false
  }
}

function onTypeFilterChange() {
  // Drop a category selection that no longer matches the type filter.
  if (
    filters.categoryId !== '' &&
    !filterCategories.value.some((c) => String(c.id) === String(filters.categoryId))
  ) {
    filters.categoryId = ''
  }
  reload()
}

function openCreate() {
  editingRecord.value = null
  showForm.value = true
}

function openEdit(record) {
  editingRecord.value = record
  showForm.value = true
  nextTick(() => {
    formWrap.value?.scrollIntoView({ behavior: 'smooth', block: 'start' })
  })
}

function closeForm() {
  showForm.value = false
  editingRecord.value = null
}

async function saveRecord(payload) {
  if (saving.value) return
  saving.value = true
  error.value = ''
  notice.value = ''
  // Capture before closeForm() clears editingRecord.
  const editingId = editingRecord.value?.id ?? null
  const savedMonth = (payload.recordDate || '').slice(0, 7)
  try {
    if (editingId !== null) {
      await recordApi.update(editingId, payload)
    } else {
      await recordApi.create(payload)
    }
    closeForm()
    await reload()
    notice.value =
      savedMonth && savedMonth !== filters.month
        ? `已保存到 ${savedMonth}（不在当前筛选月份中，切换月份可查看）`
        : '保存成功'
  } catch (e) {
    error.value = e.message
  } finally {
    saving.value = false
  }
}

async function removeRecord(record) {
  if (
    !window.confirm(
      `确定删除这笔账目吗？（${record.categoryName} ¥${Number(record.amount).toFixed(2)}）`
    )
  ) {
    return
  }
  error.value = ''
  notice.value = ''
  try {
    await recordApi.remove(record.id)
    await reload()
  } catch (e) {
    error.value = e.message
  }
}

async function addCategory() {
  error.value = ''
  notice.value = ''
  try {
    await categoryApi.create({ name: newCategory.name, type: newCategory.type })
    newCategory.name = ''
    await loadCategories()
  } catch (e) {
    error.value = e.message
  }
}

function startCategoryEdit(category) {
  editingCategoryId.value = category.id
  categoryDraft.name = category.name
  categoryDraft.type = category.type
  categoryDraft.sortOrder = category.sortOrder ?? ''
}

function cancelCategoryEdit() {
  editingCategoryId.value = null
}

async function saveCategoryEdit(category) {
  if (savingCategory.value) return
  savingCategory.value = true
  error.value = ''
  notice.value = ''
  try {
    await categoryApi.update(category.id, {
      name: categoryDraft.name,
      type: categoryDraft.type,
      sortOrder:
        categoryDraft.sortOrder === '' || categoryDraft.sortOrder === null
          ? null
          : Number(categoryDraft.sortOrder)
    })
    editingCategoryId.value = null
    // Category names/types can appear in the record list and summary.
    await loadCategories()
    await reload()
  } catch (e) {
    // Stay in edit mode so the user can fix the input.
    error.value = e.message
  } finally {
    savingCategory.value = false
  }
}

async function removeCategory(category) {
  if (!window.confirm(`确定删除分类「${category.name}」吗？`)) return
  error.value = ''
  notice.value = ''
  try {
    await categoryApi.remove(category.id)
    if (String(filters.categoryId) === String(category.id)) {
      filters.categoryId = ''
    }
    if (editingCategoryId.value === category.id) {
      editingCategoryId.value = null
    }
    await loadCategories()
    await reload()
  } catch (e) {
    error.value = e.message
  }
}

onMounted(async () => {
  // Load everything in parallel so a category error is not cleared by
  // a subsequent reload, and share the requestId race guard with it.
  const myId = ++requestId
  loading.value = true
  error.value = ''
  try {
    const [cats, recordList, monthly] = await Promise.all([
      categoryApi.list(),
      recordApi.list({ month: filters.month }),
      statsApi.monthly(filters.month)
    ])
    if (myId !== requestId) return
    categories.value = cats
    records.value = recordList
    stats.value = monthly
  } catch (e) {
    if (myId !== requestId) return
    error.value = e.message
  } finally {
    if (myId === requestId) loading.value = false
  }
})
</script>

<style>
* { box-sizing: border-box; }
body {
  margin: 0;
  background: #f9fafb;
  color: #111827;
  font-family: system-ui, -apple-system, "Segoe UI", "Microsoft YaHei", sans-serif;
}
</style>

<style scoped>
.page { max-width: 960px; margin: 0 auto; padding: 24px 16px 48px; }
header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
header h1 { margin: 0; font-size: 26px; }
button {
  padding: 7px 14px;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  background: #fff;
  cursor: pointer;
  font-size: 14px;
}
button.primary { background: #2563eb; border-color: #2563eb; color: #fff; }
button.danger { color: #dc2626; }
button:disabled { opacity: 0.6; cursor: default; }
.error {
  position: sticky;
  top: 12px;
  z-index: 10;
  background: #fef2f2;
  border: 1px solid #fecaca;
  color: #b91c1c;
  border-radius: 8px;
  padding: 10px 14px;
}
.notice {
  position: sticky;
  top: 12px;
  z-index: 10;
  background: #f0fdf4;
  border: 1px solid #bbf7d0;
  color: #15803d;
  border-radius: 8px;
  padding: 10px 14px;
}
.toolbar {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin: 16px 0 0;
}
.toolbar label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #374151;
}
.toolbar input, .toolbar select, .cat-form input, .cat-form select,
.cat-edit input, .cat-edit select {
  padding: 8px 10px;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  font-size: 14px;
  background: #fff;
}
.table-wrap {
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  overflow-x: auto;
}
table { width: 100%; border-collapse: collapse; font-size: 14px; }
th, td { padding: 10px 14px; text-align: left; border-bottom: 1px solid #f3f4f6; }
th { color: #6b7280; font-weight: 600; }
td.num, th.num { text-align: right; }
.income { color: #16a34a; }
.expense { color: #dc2626; }
.ops { white-space: nowrap; }
.ops button + button { margin-left: 6px; }
.empty { text-align: center; color: #9ca3af; }
.categories {
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  padding: 8px 16px 16px;
  margin-top: 16px;
}
.cat-form { display: flex; flex-wrap: wrap; gap: 8px; margin-bottom: 8px; }
.cat-list { list-style: none; margin: 0; padding: 0; }
.cat-list li {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
  border-top: 1px solid #f3f4f6;
  font-size: 14px;
}
.cat-actions { white-space: nowrap; }
.cat-actions button + button { margin-left: 6px; }
.cat-edit {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  flex: 1;
}
.cat-edit .sort-input { width: 120px; }
</style>
