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
          <div class="detail-head">
            <h3>{{ shoppingDetail.name }}</h3>
            <el-tag type="success" effect="plain">
              完成率 {{ completionPercent }}
            </el-tag>
          </div>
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
import { computed } from 'vue'

const props = defineProps({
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

const completionPercent = computed(() => {
  const rate = props.shoppingDetail?.completionRate
  const numeric = typeof rate === 'number' ? rate : Number(rate)
  if (!Number.isFinite(numeric)) {
    return '0%'
  }
  return `${Math.round(numeric * 100)}%`
})
</script>

<style scoped>
.detail-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}
.detail-head h3 {
  margin: 0;
}
</style>
