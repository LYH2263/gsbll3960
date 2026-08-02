<template>
  <section class="panel-block">
    <div class="panel-head">
      <div>
        <h3>采购清单执行台</h3>
        <p>按菜品汇总采购任务，逐项勾选完成进度</p>
      </div>
      <div class="panel-head-actions">
        <el-button type="primary" plain @click="$emit('open-shopping-dialog')">新建清单</el-button>
      </div>
    </div>

    <div class="shopping-layout">
      <div>
        <el-table :data="shoppingLists" stripe class="list-table" @row-click="(row) => $emit('load-shopping-detail', row.id)">
          <el-table-column prop="name" label="清单名称" min-width="160" />
          <el-table-column label="进度" width="120">
            <template #default="scope">
              {{ scope.row.purchasedItems }}/{{ scope.row.totalItems }}
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div>
        <el-empty v-if="!shoppingDetail" description="请选择清单查看详情" />
        <template v-else>
          <h3>{{ shoppingDetail.name }}</h3>
          <p class="completion-rate">完成率 {{ formatCompletionRate(shoppingDetail.completionRate) }}</p>
          <el-table :data="shoppingDetail.items" stripe>
            <el-table-column prop="ingredientName" label="食材" min-width="120" />
            <el-table-column label="总需求量" width="160">
              <template #default="scope">
                {{ scope.row.totalQuantityValue }} {{ scope.row.totalQuantityUnit }}
              </template>
            </el-table-column>
            <el-table-column prop="buyingAdvice" label="建议" min-width="220" show-overflow-tooltip />
            <el-table-column label="已采购" width="100">
              <template #default="scope">
                <el-switch
                  :model-value="scope.row.purchased"
                  @change="(v) => $emit('toggle-purchased', scope.row, v)"
                />
              </template>
            </el-table-column>
          </el-table>
        </template>
      </div>
    </div>
  </section>
</template>

<script setup>
defineProps({
  shoppingLists: {
    type: Array,
    default: () => []
  },
  shoppingDetail: {
    type: Object,
    default: null
  }
})

defineEmits(['open-shopping-dialog', 'load-shopping-detail', 'toggle-purchased'])

function formatCompletionRate(rate) {
  const value = Number(rate ?? 0)
  return `${Math.round(value * 100)}%`
}
</script>

<style scoped>
.completion-rate {
  margin: 4px 0 12px;
  color: var(--el-color-primary);
  font-weight: 600;
}
</style>
