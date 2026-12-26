<template>
  <main class="page">
    <header>
      <h1>个人记账</h1>
      <button class="primary" @click="openCreate">+ 新增账目</button>
    </header>

    <p v-if="error" class="error">{{ error }}</p>

    <section class="toolbar">
      <label>
        月份
        <input v-model="filters.month" type="month" @change="reload" />
      </label>
      <label>
        类型
        <select v-model="filters.type" @change="reload">
          <option value="">全部</option>
          <option value="EXPENSE">支出</option>
          <option value="INCOME">收入</option>
        </select>
      </label>
      <label>
        分类
        <select v-model="filters.categoryId" @change="reload">
          <option value="">全部</option>
          <option v-for="c in categories" :key="c.id" :value="c.id">
            {{ c.name }}（{{ c.type === 'INCOME' ? '收入' : '支出' }}）
          </option>
        </select>
      </label>
    </section>

    <StatsCards :stats="stats" />

    <RecordForm
      v-if="showForm"
      :categories="categories"
      :record="editingRecord"
      @save="saveRecord"
      @cancel="closeForm"
    />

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
            <td colspan="6" class="empty">这个月还没有账目</td>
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
          <span>{{ c.name }} · {{ c.type === 'INCOME' ? '收入' : '支出' }}</span>
          <button class="danger" @click="removeCategory(c)">删除</button>
        </li>
      </ul>
    </section>
  </main>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { categoryApi, recordApi, statsApi } from './api/index.js'
import RecordForm from './components/RecordForm.vue'
import StatsCards from './components/StatsCards.vue'

const categories = ref([])
const records = ref([])
const stats = ref(null)
const loading = ref(false)
const error = ref('')
const showForm = ref(false)
const editingRecord = ref(null)

const filters = reactive({
  month: new Date().toISOString().slice(0, 7), // yyyy-MM
  type: '',
  categoryId: ''
})

const newCategory = reactive({ name: '', type: 'EXPENSE' })

async function loadCategories() {
  categories.value = await categoryApi.list()
}

async function reload() {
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
    records.value = recordList
    stats.value = monthly
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingRecord.value = null
  showForm.value = true
}

function openEdit(record) {
  editingRecord.value = record
  showForm.value = true
}

function closeForm() {
  showForm.value = false
  editingRecord.value = null
}

async function saveRecord(payload) {
  error.value = ''
  try {
    if (editingRecord.value) {
      await recordApi.update(editingRecord.value.id, payload)
    } else {
      await recordApi.create(payload)
    }
    closeForm()
    await reload()
  } catch (e) {
    error.value = e.message
  }
}

async function removeRecord(record) {
  if (!window.confirm(`确定删除这笔账目吗？（${record.categoryName} ¥${record.amount}）`)) return
  error.value = ''
  try {
    await recordApi.remove(record.id)
    await reload()
  } catch (e) {
    error.value = e.message
  }
}

async function addCategory() {
  error.value = ''
  try {
    await categoryApi.create({ name: newCategory.name, type: newCategory.type })
    newCategory.name = ''
    await loadCategories()
  } catch (e) {
    error.value = e.message
  }
}

async function removeCategory(category) {
  if (!window.confirm(`确定删除分类「${category.name}」吗？`)) return
  error.value = ''
  try {
    await categoryApi.remove(category.id)
    await loadCategories()
    await reload()
  } catch (e) {
    error.value = e.message
  }
}

onMounted(async () => {
  try {
    await loadCategories()
  } catch (e) {
    error.value = e.message
  }
  await reload()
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
.error {
  background: #fef2f2;
  border: 1px solid #fecaca;
  color: #b91c1c;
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
.toolbar input, .toolbar select, .cat-form input, .cat-form select {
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
  padding: 8px 0;
  border-top: 1px solid #f3f4f6;
  font-size: 14px;
}
</style>
