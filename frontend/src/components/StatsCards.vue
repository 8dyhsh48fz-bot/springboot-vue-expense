<template>
  <section class="cards">
    <div class="card">
      <span class="label">本月收入</span>
      <strong class="income">¥ {{ format(stats?.totalIncome) }}</strong>
    </div>
    <div class="card">
      <span class="label">本月支出</span>
      <strong class="expense">¥ {{ format(stats?.totalExpense) }}</strong>
    </div>
    <div class="card">
      <span class="label">本月结余</span>
      <strong :class="Number(stats?.balance || 0) >= 0 ? 'income' : 'expense'">
        ¥ {{ format(stats?.balance) }}
      </strong>
    </div>
  </section>

  <section v-if="stats?.byCategory?.length" class="summary">
    <h3>按分类汇总</h3>
    <ul>
      <li v-for="item in stats.byCategory" :key="item.categoryId">
        <span>{{ item.categoryName }}（{{ item.recordCount }} 笔）</span>
        <span :class="item.type === 'INCOME' ? 'income' : 'expense'">
          {{ item.type === 'INCOME' ? '+' : '-' }}¥ {{ format(item.totalAmount) }}
        </span>
      </li>
    </ul>
  </section>
</template>

<script setup>
defineProps({
  stats: { type: Object, default: null }
})

function format(value) {
  return Number(value || 0).toFixed(2)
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
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-top: 1px solid #f3f4f6;
}
@media (max-width: 640px) {
  .cards { grid-template-columns: 1fr; }
}
</style>
