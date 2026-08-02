import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { z } from 'zod'
import { api, authStorage } from '../api'

const fallbackCover = 'https://images.unsplash.com/photo-1498837167922-ddd27525d352?auto=format&fit=crop&w=1000&q=80'
const UNSPLASH_PREFIX = 'https://images.unsplash.com/'

const optionalUnsplashImageSchema = z.string().nullable().optional().refine(
  (value) => value == null || value === '' || value.startsWith(UNSPLASH_PREFIX),
  `图片链接需以 ${UNSPLASH_PREFIX} 开头`
)

const authSchema = z.object({
  account: z.string().min(5, '请输入手机号或邮箱'),
  password: z.string().min(6, '密码至少6位')
})

const registerSchema = authSchema.extend({
  nickname: z.string().min(2, '昵称至少2位').max(30, '昵称不超过30位')
})

const dishSchema = z.object({
  categoryId: z.number().int().positive('请选择分类'),
  name: z.string().min(1, '菜品名称不能为空').max(80, '菜品名称不能超过80字'),
  imageUrl: optionalUnsplashImageSchema,
  difficultyLevel: z.number().int().min(1).max(5),
  estimatedMinutes: z.number().int().min(1).max(240),
  ingredients: z.array(z.object({
    ingredientId: z.number().int().positive('请选择食材'),
    quantityValue: z.number().positive('用量需要大于0'),
    quantityUnit: z.string().min(1, '单位不能为空')
  })).min(1, '至少添加一个食材'),
  steps: z.array(z.object({
    stepNo: z.number().int().min(1, '步骤序号从1开始'),
    content: z.string().min(1, '步骤内容不能为空'),
    imageUrl: optionalUnsplashImageSchema
  })).min(1, '至少添加一个步骤')
})

export function useLovEatDashboard() {
  const booting = ref(true)
  const submitting = ref(false)
  const authMode = ref('login')
  const activeTab = ref('dishes')

  const profile = ref(null)
  const authForm = reactive({
    account: '',
    password: '',
    nickname: ''
  })
  const profileForm = reactive({
    nickname: '',
    avatarUrl: '',
    tastePreferences: '',
    newPassword: ''
  })

  const categories = ref([])
  const tags = ref([])
  const ingredients = ref([])
  const dishes = ref([])
  const loading = reactive({
    dishes: false
  })

  const filters = reactive({
    keyword: '',
    categoryId: null,
    tagId: null,
    maxMinutes: null
  })

  const randomDish = ref(null)
  const selectedDishDetail = ref(null)
  const dishDrawerVisible = ref(false)
  const cookingVisible = ref(false)
  const cookingStepIndex = ref(0)

  const dishDialogVisible = ref(false)
  const editingDishId = ref(null)
  const dishForm = reactive(createEmptyDishForm())

  const ingredientKeyword = ref('')
  const notesDialogVisible = ref(false)
  const noteIngredient = ref(null)
  const ingredientNotes = ref([])
  const noteForm = reactive({
    unitPrice: 1,
    purchaseLocation: '',
    tips: ''
  })

  const shoppingDialogVisible = ref(false)
  const shoppingForm = reactive({
    name: '',
    dishIds: [],
    servingsByDish: {}
  })
  const shoppingLists = ref([])
  const shoppingDetail = ref(null)
  const activeShoppingId = ref(null)

  const categoryInput = ref('')
  const tagInput = ref('')

  const isAuthed = computed(() => Boolean(profile.value))
  const currentStep = computed(() => {
    if (!selectedDishDetail.value?.steps?.length) {
      return null
    }
    return selectedDishDetail.value.steps[cookingStepIndex.value]
  })
  const systemDishCount = computed(() => dishes.value.filter((item) => item.systemDish).length)

  onMounted(async () => {
    await bootstrap()
  })

  async function bootstrap() {
    const token = authStorage.getToken()
    if (!token) {
      booting.value = false
      return
    }

    try {
      const me = await api.profile()
      profile.value = me
      fillProfileForm(me)
      await loadAllCoreData()
    } catch {
      authStorage.clearToken()
      profile.value = null
    } finally {
      booting.value = false
    }
  }

  async function submitAuth() {
    try {
      submitting.value = true
      if (authMode.value === 'login') {
        const parsed = authSchema.parse({
          account: authForm.account.trim(),
          password: authForm.password.trim()
        })
        const result = await api.login(parsed)
        onLoginSuccess(result)
        ElMessage.success('登录成功')
        return
      }

      const parsed = registerSchema.parse({
        account: authForm.account.trim(),
        password: authForm.password.trim(),
        nickname: authForm.nickname.trim()
      })
      const result = await api.register(parsed)
      onLoginSuccess(result)
      ElMessage.success('注册成功')
    } catch (error) {
      handleError(error)
    } finally {
      submitting.value = false
    }
  }

  async function onLoginSuccess(payload) {
    authStorage.setToken(payload.token)
    profile.value = payload.profile
    fillProfileForm(payload.profile)
    authForm.account = ''
    authForm.password = ''
    authForm.nickname = ''
    await loadAllCoreData()
  }

  function logout() {
    authStorage.clearToken()
    profile.value = null
    activeTab.value = 'dishes'
    shoppingDetail.value = null
    shoppingLists.value = []
    dishes.value = []
    randomDish.value = null
  }

  async function loadAllCoreData() {
    await Promise.all([
      loadCategories(),
      loadTags(),
      loadIngredients(),
      loadDishes(),
      loadShoppingLists()
    ])
  }

  async function saveProfile() {
    try {
      submitting.value = true
      const payload = {
        nickname: profileForm.nickname?.trim() || undefined,
        avatarUrl: profileForm.avatarUrl?.trim() || undefined,
        tastePreferences: profileForm.tastePreferences?.trim() || '',
        newPassword: profileForm.newPassword?.trim() || undefined
      }
      assertUnsplashImageUrl(payload.avatarUrl, '头像链接')
      const updated = await api.updateProfile(payload)
      profile.value = updated
      fillProfileForm(updated)
      profileForm.newPassword = ''
      ElMessage.success('资料已更新')
    } catch (error) {
      handleError(error)
    } finally {
      submitting.value = false
    }
  }

  async function loadCategories() {
    try {
      categories.value = await api.categories()
    } catch (error) {
      handleError(error)
    }
  }

  async function addCategory() {
    if (!categoryInput.value.trim()) {
      return
    }
    try {
      await api.createCategory({ name: categoryInput.value.trim() })
      categoryInput.value = ''
      await loadCategories()
      ElMessage.success('分类已添加')
    } catch (error) {
      handleError(error)
    }
  }

  async function renameCategory(item) {
    try {
      const { value } = await ElMessageBox.prompt('输入新的分类名称', '重命名分类', {
        inputValue: item.name,
        confirmButtonText: '保存',
        cancelButtonText: '取消'
      })
      await api.updateCategory(item.id, { name: value })
      await loadCategories()
    } catch {
      // cancel
    }
  }

  async function deleteCategory(id) {
    try {
      await api.deleteCategory(id)
      await loadCategories()
      ElMessage.success('分类已删除')
    } catch (error) {
      handleError(error)
    }
  }

  async function loadTags() {
    try {
      tags.value = await api.tags()
    } catch (error) {
      handleError(error)
    }
  }

  async function addTag() {
    if (!tagInput.value.trim()) {
      return
    }
    try {
      await api.createTag({ name: tagInput.value.trim() })
      tagInput.value = ''
      await loadTags()
      ElMessage.success('标签已添加')
    } catch (error) {
      handleError(error)
    }
  }

  async function renameTag(item) {
    try {
      const { value } = await ElMessageBox.prompt('输入新的标签名称', '重命名标签', {
        inputValue: item.name,
        confirmButtonText: '保存',
        cancelButtonText: '取消'
      })
      await api.updateTag(item.id, { name: value })
      await loadTags()
    } catch {
      // cancel
    }
  }

  async function deleteTag(id) {
    try {
      await api.deleteTag(id)
      await loadTags()
      ElMessage.success('标签已删除')
    } catch (error) {
      handleError(error)
    }
  }

  async function loadIngredients() {
    try {
      ingredients.value = await api.ingredients({ keyword: ingredientKeyword.value || undefined })
    } catch (error) {
      handleError(error)
    }
  }

  async function loadDishes() {
    try {
      loading.dishes = true
      dishes.value = await api.dishes({
        keyword: filters.keyword || undefined,
        categoryId: filters.categoryId || undefined,
        tagId: filters.tagId || undefined,
        maxMinutes: filters.maxMinutes || undefined
      })
    } catch (error) {
      handleError(error)
    } finally {
      loading.dishes = false
    }
  }

  async function pickRandomDish() {
    try {
      randomDish.value = await api.randomDish({
        keyword: filters.keyword || undefined,
        categoryId: filters.categoryId || undefined,
        tagId: filters.tagId || undefined,
        maxMinutes: filters.maxMinutes || undefined
      })
      if (randomDish.value?.id) {
        await api.recordDishEvent(randomDish.value.id, { eventType: 'SELECT' })
      }
    } catch (error) {
      handleError(error)
    }
  }

  async function openDishDetail(dishId) {
    try {
      selectedDishDetail.value = await api.dishDetail(dishId)
      dishDrawerVisible.value = true
      await api.recordDishEvent(dishId, { eventType: 'CLICK' })
    } catch (error) {
      handleError(error)
    }
  }

  async function openCookingMode(dishId) {
    try {
      selectedDishDetail.value = await api.dishDetail(dishId)
      cookingStepIndex.value = 0
      cookingVisible.value = true
      await api.recordDishEvent(dishId, { eventType: 'SELECT' })
    } catch (error) {
      handleError(error)
    }
  }

  async function openDishDialog(dishId = null) {
    try {
      editingDishId.value = dishId
      resetDishForm()
      if (dishId) {
        const detail = await api.dishDetail(dishId)
        dishForm.categoryId = detail.categoryId
        dishForm.name = detail.name
        dishForm.imageUrl = detail.imageUrl || ''
        dishForm.description = detail.description || ''
        dishForm.flavorProfile = detail.flavorProfile || ''
        dishForm.difficultyLevel = detail.difficultyLevel
        dishForm.estimatedMinutes = detail.estimatedMinutes
        dishForm.tagIds = detail.tagIds || []
        dishForm.ingredients = (detail.ingredients || []).map((item) => ({
          ingredientId: item.ingredientId,
          quantityValue: Number(item.quantityValue),
          quantityUnit: item.quantityUnit
        }))
        dishForm.steps = (detail.steps || []).map((item) => ({
          stepNo: item.stepNo,
          content: item.content,
          imageUrl: item.imageUrl || ''
        }))
      }
      dishDialogVisible.value = true
    } catch (error) {
      handleError(error)
    }
  }

  async function saveDish() {
    try {
      submitting.value = true
      const payload = {
        categoryId: Number(dishForm.categoryId),
        name: dishForm.name.trim(),
        imageUrl: dishForm.imageUrl?.trim() || null,
        description: dishForm.description?.trim() || null,
        flavorProfile: dishForm.flavorProfile?.trim() || null,
        difficultyLevel: Number(dishForm.difficultyLevel),
        estimatedMinutes: Number(dishForm.estimatedMinutes),
        tagIds: dishForm.tagIds,
        ingredients: dishForm.ingredients.map((item) => ({
          ingredientId: Number(item.ingredientId),
          quantityValue: Number(item.quantityValue),
          quantityUnit: item.quantityUnit?.trim()
        })),
        steps: dishForm.steps.map((item) => ({
          stepNo: Number(item.stepNo),
          content: item.content?.trim(),
          imageUrl: item.imageUrl?.trim() || null
        }))
      }

      dishSchema.parse(payload)

      if (editingDishId.value) {
        await api.updateDish(editingDishId.value, payload)
        ElMessage.success('菜品已更新')
      } else {
        await api.createDish(payload)
        ElMessage.success('菜品已创建')
      }

      dishDialogVisible.value = false
      await loadDishes()
    } catch (error) {
      handleError(error)
    } finally {
      submitting.value = false
    }
  }

  async function removeDish(dishId) {
    try {
      await ElMessageBox.confirm('删除后无法恢复，确认删除该菜品吗？', '提示', {
        type: 'warning'
      })
      await api.deleteDish(dishId)
      await loadDishes()
      ElMessage.success('菜品已删除')
    } catch (error) {
      if (error !== 'cancel') {
        handleError(error)
      }
    }
  }

  function addIngredientRow() {
    dishForm.ingredients.push({ ingredientId: null, quantityValue: 1, quantityUnit: '个' })
  }

  function removeIngredientRow(index) {
    if (dishForm.ingredients.length === 1) {
      ElMessage.warning('至少保留一个食材')
      return
    }
    dishForm.ingredients.splice(index, 1)
  }

  function addStepRow() {
    dishForm.steps.push({ stepNo: dishForm.steps.length + 1, content: '', imageUrl: '' })
  }

  function removeStepRow(index) {
    if (dishForm.steps.length === 1) {
      ElMessage.warning('至少保留一个步骤')
      return
    }
    dishForm.steps.splice(index, 1)
  }

  async function loadShoppingLists() {
    try {
      shoppingLists.value = await api.shoppingLists()
      if (shoppingLists.value.length && !activeShoppingId.value) {
        await loadShoppingDetail(shoppingLists.value[0].id)
      }
    } catch (error) {
      handleError(error)
    }
  }

  async function loadShoppingDetail(listId) {
    try {
      activeShoppingId.value = listId
      shoppingDetail.value = await api.shoppingListDetail(listId)
    } catch (error) {
      handleError(error)
    }
  }

  async function createShoppingList() {
    if (!shoppingForm.dishIds.length) {
      ElMessage.warning('请至少选择一个菜品')
      return
    }
    const invalidServings = shoppingForm.dishIds.some((id) => {
      const value = shoppingForm.servingsByDish?.[id]
      return !Number.isInteger(value) || value < 1
    })
    if (invalidServings) {
      ElMessage.warning('【采购清单】菜品份数必须为正整数')
      return
    }
    try {
      submitting.value = true
      const servingsByDish = {}
      for (const id of shoppingForm.dishIds) {
        servingsByDish[id] = shoppingForm.servingsByDish[id] ?? 1
      }
      const detail = await api.createShoppingList({
        name: shoppingForm.name?.trim() || undefined,
        dishIds: shoppingForm.dishIds,
        servingsByDish
      })
      shoppingDialogVisible.value = false
      shoppingForm.name = ''
      shoppingForm.dishIds = []
      shoppingForm.servingsByDish = {}
      shoppingDetail.value = detail
      activeShoppingId.value = detail.id
      await loadShoppingLists()
      ElMessage.success('采购清单已生成')
    } catch (error) {
      handleError(error)
    } finally {
      submitting.value = false
    }
  }

  async function togglePurchased(item, purchased) {
    if (!activeShoppingId.value) {
      return
    }
    try {
      shoppingDetail.value = await api.updateShoppingItem(activeShoppingId.value, item.itemId, { purchased })
      await loadShoppingLists()
    } catch (error) {
      handleError(error)
    }
  }

  async function openIngredientNotes(ingredient) {
    noteIngredient.value = ingredient
    notesDialogVisible.value = true
    noteForm.unitPrice = 1
    noteForm.purchaseLocation = ''
    noteForm.tips = ''
    await loadIngredientNotes()
  }

  async function saveIngredientNote() {
    if (!noteIngredient.value) {
      return
    }
    try {
      await api.createIngredientNote(noteIngredient.value.id, {
        unitPrice: Number(noteForm.unitPrice),
        purchaseLocation: noteForm.purchaseLocation?.trim() || '',
        tips: noteForm.tips?.trim() || ''
      })
      await loadIngredientNotes()
      ElMessage.success('采购经验已记录')
    } catch (error) {
      handleError(error)
    }
  }

  async function loadIngredientNotes() {
    if (!noteIngredient.value) {
      return
    }
    try {
      ingredientNotes.value = await api.ingredientNotes(noteIngredient.value.id)
    } catch (error) {
      handleError(error)
    }
  }

  function fillProfileForm(user) {
    profileForm.nickname = user.nickname || ''
    profileForm.avatarUrl = user.avatarUrl || ''
    profileForm.tastePreferences = user.tastePreferences || ''
    profileForm.newPassword = ''
  }

  function resetDishForm() {
    Object.assign(dishForm, createEmptyDishForm())
  }

  function createEmptyDishForm() {
    return {
      categoryId: null,
      name: '',
      imageUrl: '',
      description: '',
      flavorProfile: '',
      difficultyLevel: 2,
      estimatedMinutes: 20,
      tagIds: [],
      ingredients: [{ ingredientId: null, quantityValue: 1, quantityUnit: '个' }],
      steps: [{ stepNo: 1, content: '', imageUrl: '' }]
    }
  }

  function handleError(error) {
    const message = error?.issues?.[0]?.message || error?.message || '操作失败'
    ElMessage.error(message)
  }

  function assertUnsplashImageUrl(value, fieldName) {
    if (value && !value.startsWith(UNSPLASH_PREFIX)) {
      throw new Error(`${fieldName}需以 ${UNSPLASH_PREFIX} 开头`)
    }
  }

  return {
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
  }
}
