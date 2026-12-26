<template>
  <section class="cards">
    <div class="card">
      <span class="label">{{ monthPrefix }}收入</span>
      <strong class="income">¥ {{ format(stats?.totalIncome) }}</strong>
    </div>
    <div class="card">
      <span class="label">{{ monthPrefix }}支出</span>
      <strong class="expense">¥ {{ format(stats?.totalExpense) }}</strong>
    </div>
    <div class="card">
      <span class="label">{{ monthPrefix }}结余</span>
      <strong :class="Number(stats?.balance || 0) >= 0 ? 'income' : 'expense'">
        ¥ {{ format(stats?.balance) }}
      </strong>
    </div>
  </section>

  <section v-if="expenseItems.length || incomeItems.length" class="summary">
    <template v-if="expenseItems.length">
      <h3>支出汇总</h3>
      <ul>
        <li v-for="item in expenseItems" :key="item.categoryId">
          <div class="summary-row">
            <span>{{ item.categoryName }}（{{ item.recordCount }} 笔）</span>
            <span class="expense">-¥ {{ format(item.totalAmount) }}</span>
          </div>
          <div class="bar-row">
            <div class="bar-track">
              <div
                class="bar-fill fill-expense"
                :style="{ width: percent(item, stats?.totalExpense) + '%' }"
              ></div>
            </div>
            <span class="percent">{{ percent(item, stats?.totalExpense).toFixed(1) }}%</span>
          </div>
        </li>
      </ul>
    </template>

    <template v-if="incomeItems.length">
      <h3>收入汇总</h3>
      <ul>
        <li v-for="item in incomeItems" :key="item.categoryId">
          <div class="summary-row">
            <span>{{ item.categoryName }}（{{ item.recordCount }} 笔）</span>
            <span class="income">+¥ {{ format(item.totalAmount) }}</span>
          </div>
          <div class="bar-row">
            <div class="bar-track">
              <div
                class="bar-fill fill-income"
                :style="{ width: percent(item, stats?.totalIncome) + '%' }"
              ></div>
            </div>
            <span class="percent">{{ percent(item, stats?.totalIncome).toFixed(1) }}%</span>
          </div>
        </li>
      </ul>
    </template>
  </section>
</template>

<script setup>
import { computed } from 'vue'
import { formatLocalMonth } from '../utils/date.js'

const props = defineProps({
  stats: { type: Object, default: null },
  month: { type: String, default: '' }
})

// "本月" for the current month, otherwise "YYYY-MM " so historical
// months are not mislabelled as the current one.
const monthPrefix = computed(() =>
  !props.month || props.month === formatLocalMonth() ? '本月' : `${props.month} `
)

function itemsOfType(type) {
  return (props.stats?.byCategory || [])
    .filter((item) => item.type === type)
    .sort((a, b) => Number(b.totalAmount || 0) - Number(a.totalAmount || 0))
}

const expenseItems = computed(() => itemsOfType('EXPENSE'))
const incomeItems = computed(() => itemsOfType('INCOME'))

function format(value) {
  return Number(value || 0).toFixed(2)
}

// Share of the month's total expense/income, 0 when the total is 0.
function percent(item, total) {
  const totalNumber = Number(total || 0)
  if (!totalNumber) return 0
  return (Number(item.totalAmount || 0) / totalNumber) * 100
}
</script>

<style scoped>
.cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  margin: 16px 0;
}
.card {
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.label { color: #6b7280; font-size: 14px; }
.card strong { font-size: 24px; }
.income { color: #16a34a; }
.expense { color: #dc2626; }
.summary {
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  padding: 8px 16px 16px;
  margin-bottom: 16px;
}
.summary ul { list-style: none; margin: 0; padding: 0; }
.summary li {
  padding: 8px 0;
  border-top: 1px solid #f3f4f6;
}
.summary-row {
  display: flex;
  justify-content: space-between;
}
.bar-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 6px;
}
.bar-track {
  flex: 1;
  height: 6px;
  background: #f3f4f6;
  border-radius: 999px;
  overflow: hidden;
}
.bar-fill {
  height: 100%;
  border-radius: 999px;
}
.fill-expense { background: #dc2626; }
.fill-income { background: #16a34a; }
.percent {
  min-width: 48px;
  text-align: right;
  font-size: 13px;
  color: #6b7280;
}
@media (max-width: 640px) {
  .cards { grid-template-columns: 1fr; }
}
</style>
