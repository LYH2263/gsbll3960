<template>
  <ErrorBoundary>
    <div class="console-root">
      <div class="aurora aurora-a"></div>
      <div class="aurora aurora-b"></div>

      <main class="console-main">
        <el-skeleton v-if="booting" :rows="12" animated />

        <AuthSection
          v-else-if="!isAuthed"
          v-model:auth-mode="authMode"
          :auth-form="authForm"
          :submitting="submitting"
          @submit="submitAuth"
        />

        <section v-else class="dashboard-shell">
          <SidebarNav
            v-model:active-tab="activeTab"
            :profile="profile"
            :dishes-length="dishes.length"
          />

          <div class="workspace">
            <WorkspaceHeader :profile="profile" @logout="logout" />

            <StatsGrid
              :dishes-length="dishes.length"
              :system-dish-count="systemDishCount"
              :ingredients-length="ingredients.length"
              :shopping-lists-length="shoppingLists.length"
            />

            <DishPanel
              v-show="activeTab === 'dishes'"
              :loading="loading"
              :filters="filters"
              :categories="categories"
              :tags="tags"
              :random-dish="randomDish"
              :dishes="dishes"
              :fallback-cover="fallbackCover"
              @load-dishes="loadDishes"
              @open-create-dish="openDishDialog()"
              @open-shopping-dialog="shoppingDialogVisible = true"
              @pick-random="pickRandomDish"
              @open-dish-detail="openDishDetail"
              @open-cooking-mode="openCookingMode"
              @open-edit-dish="openDishDialog"
              @remove-dish="removeDish"
            />

            <IngredientPanel
              v-show="activeTab === 'ingredients'"
              v-model:ingredient-keyword="ingredientKeyword"
              :ingredients="ingredients"
              @load-ingredients="loadIngredients"
              @open-notes="openIngredientNotes"
            />

            <ShoppingPanel
              v-show="activeTab === 'shopping'"
              :shopping-lists="shoppingLists"
              :shopping-detail="shoppingDetail"
              @open-shopping-dialog="shoppingDialogVisible = true"
              @load-shopping-detail="loadShoppingDetail"
              @toggle-purchased="togglePurchased"
            />

            <ProfilePanel
              v-show="activeTab === 'profile'"
              v-model:category-input="categoryInput"
              v-model:tag-input="tagInput"
              :profile-form="profileForm"
              :categories="categories"
              :tags="tags"
              @save-profile="saveProfile"
              @add-category="addCategory"
              @rename-category="renameCategory"
              @delete-category="deleteCategory"
              @add-tag="addTag"
              @rename-tag="renameTag"
              @delete-tag="deleteTag"
            />
          </div>
        </section>
      </main>

      <DishDialog
        v-model="dishDialogVisible"
        :title="dishDialogTitle"
        :categories="categories"
        :tags="tags"
        :ingredients="ingredients"
        :dish-form="dishForm"
        :submitting="submitting"
        @save="saveDish"
        @add-ingredient-row="addIngredientRow"
        @remove-ingredient-row="removeIngredientRow"
        @add-step-row="addStepRow"
        @remove-step-row="removeStepRow"
      />

      <DishDetailDrawer
        v-model="dishDrawerVisible"
        :selected-dish-detail="selectedDishDetail"
        :fallback-cover="fallbackCover"
      />

      <CookingDialog
        v-model="cookingVisible"
        :selected-dish-detail="selectedDishDetail"
        :current-step="currentStep"
        :can-prev="canPrevStep"
        :can-next="canNextStep"
        @prev-step="prevCookingStep"
        @next-step="nextCookingStep"
      />

      <ShoppingDialog
        v-model="shoppingDialogVisible"
        :shopping-form="shoppingForm"
        :dishes="dishes"
        :submitting="submitting"
        @create="createShoppingList"
      />

      <NotesDialog
        v-model="notesDialogVisible"
        :note-ingredient="noteIngredient"
        :note-form="noteForm"
        :ingredient-notes="ingredientNotes"
        @save="saveIngredientNote"
      />
    </div>
  </ErrorBoundary>
</template>

<script setup>
import { computed } from 'vue'
import ErrorBoundary from './components/ErrorBoundary.vue'
import AuthSection from './components/dashboard/AuthSection.vue'
import SidebarNav from './components/dashboard/SidebarNav.vue'
import WorkspaceHeader from './components/dashboard/WorkspaceHeader.vue'
import StatsGrid from './components/dashboard/StatsGrid.vue'
import DishPanel from './components/dashboard/panels/DishPanel.vue'
import IngredientPanel from './components/dashboard/panels/IngredientPanel.vue'
import ShoppingPanel from './components/dashboard/panels/ShoppingPanel.vue'
import ProfilePanel from './components/dashboard/panels/ProfilePanel.vue'
import DishDialog from './components/dashboard/dialogs/DishDialog.vue'
import DishDetailDrawer from './components/dashboard/dialogs/DishDetailDrawer.vue'
import CookingDialog from './components/dashboard/dialogs/CookingDialog.vue'
import ShoppingDialog from './components/dashboard/dialogs/ShoppingDialog.vue'
import NotesDialog from './components/dashboard/dialogs/NotesDialog.vue'
import { useLovEatDashboard } from './composables/useLovEatDashboard'

const {
  fallbackCover,
  booting,
  submitting,
  authMode,
  activeTab,
  profile,
  authForm,
  profileForm,
  categories,
  tags,
  ingredients,
  dishes,
  loading,
  filters,
  randomDish,
  selectedDishDetail,
  dishDrawerVisible,
  cookingVisible,
  cookingStepIndex,
  dishDialogVisible,
  editingDishId,
  dishForm,
  ingredientKeyword,
  notesDialogVisible,
  noteIngredient,
  ingredientNotes,
  noteForm,
  shoppingDialogVisible,
  shoppingForm,
  shoppingLists,
  shoppingDetail,
  categoryInput,
  tagInput,
  isAuthed,
  currentStep,
  systemDishCount,
  submitAuth,
  logout,
  saveProfile,
  loadIngredients,
  loadDishes,
  pickRandomDish,
  openDishDetail,
  openCookingMode,
  openDishDialog,
  saveDish,
  removeDish,
  addIngredientRow,
  removeIngredientRow,
  addStepRow,
  removeStepRow,
  loadShoppingDetail,
  createShoppingList,
  togglePurchased,
  openIngredientNotes,
  saveIngredientNote,
  addCategory,
  renameCategory,
  deleteCategory,
  addTag,
  renameTag,
  deleteTag
} = useLovEatDashboard()

const dishDialogTitle = computed(() => (editingDishId.value ? '编辑菜品' : '新增菜品'))
const canPrevStep = computed(() => cookingStepIndex.value > 0)
const canNextStep = computed(() => {
  const stepSize = selectedDishDetail.value?.steps?.length || 0
  return cookingStepIndex.value < stepSize - 1
})

function prevCookingStep() {
  if (canPrevStep.value) {
    cookingStepIndex.value -= 1
  }
}

function nextCookingStep() {
  if (canNextStep.value) {
    cookingStepIndex.value += 1
  }
}
</script>
