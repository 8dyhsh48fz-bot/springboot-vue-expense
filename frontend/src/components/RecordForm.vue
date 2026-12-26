<template>
  <form class="form" @submit.prevent="submit">
    <h3>{{ editing ? '编辑账目' : '新增账目' }}</h3>

    <label>
      类型
      <select v-model="form.type" @change="onTypeChange">
        <option value="EXPENSE">支出</option>
        <option value="INCOME">收入</option>
      </select>
    </label>

    <label>
      分类
      <select v-model.number="form.categoryId" required>
        <option :value="null" disabled>请选择分类</option>
        <option v-for="c in filteredCategories" :key="c.id" :value="c.id">
          {{ c.name }}
        </option>
      </select>
    </label>

    <label>
      金额
      <input v-model.number="form.amount" type="number" min="0.01" step="0.01" required />
    </label>

    <label>
      日期
      <input v-model="form.recordDate" type="date" required />
    </label>

    <label>
      备注
      <input v-model.trim="form.note" type="text" maxlength="255" placeholder="可选" />
    </label>

    <div class="actions">
      <button type="submit" :disabled="saving">{{ saving ? '保存中…' : '保存' }}</button>
      <button type="button" class="ghost" @click="$emit('cancel')">取消</button>
    </div>
  </form>
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue'

const props = defineProps({
  categories: { type: Array, default: () => [] },
  // null = create mode; an object = edit that record
  record: { type: Object, default: null }
})
const emit = defineEmits(['save', 'cancel'])

const saving = ref(false)
const editing = computed(() => props.record !== null)

const form = reactive({
  type: 'EXPENSE',
  categoryId: null,
  amount: null,
  recordDate: new Date().toISOString().slice(0, 10),
  note: ''
})

const filteredCategories = computed(() =>
  props.categories.filter((c) => c.type === form.type)
)

watch(
  () => props.record,
  (record) => {
    if (record) {
      form.type = record.type
      form.categoryId = record.categoryId
      form.amount = Number(record.amount)
      form.recordDate = record.recordDate
      form.note = record.note || ''
    }
  },
  { immediate: true }
)

function onTypeChange() {
  // Category list changes with the type, so reset the selection.
  form.categoryId = null
}

async function submit() {
  saving.value = true
  try {
    await emit('save', {
      categoryId: form.categoryId,
      amount: form.amount,
      recordDate: form.recordDate,
      note: form.note || null
    })
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.form {
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  padding: 16px;
  margin-bottom: 16px;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
  gap: 12px;
  align-items: end;
}
.form h3 { grid-column: 1 / -1; margin: 0; }
label { display: flex; flex-direction: column; gap: 6px; font-size: 14px; color: #374151; }
input, select {
  padding: 8px 10px;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  font-size: 14px;
}
.actions { display: flex; gap: 8px; }
button {
  padding: 8px 18px;
  border: none;
  border-radius: 8px;
  background: #2563eb;
  color: #fff;
  cursor: pointer;
}
button:disabled { opacity: 0.6; cursor: default; }
button.ghost { background: #e5e7eb; color: #111827; }
</style>
