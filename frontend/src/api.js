import axios from 'axios'

const TOKEN_KEY = 'loveat_token'

const client = axios.create({
  baseURL: '/api',
  timeout: 15000
})

client.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY)
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

client.interceptors.response.use(
  (response) => {
    const payload = response.data
    if (payload && payload.code === 0) {
      return payload.data
    }
    return Promise.reject(new Error(payload?.message || '请求失败'))
  },
  (error) => {
    const message = error?.response?.data?.message || error.message || '网络异常'
    return Promise.reject(new Error(message))
  }
)

export const authStorage = {
  getToken: () => localStorage.getItem(TOKEN_KEY),
  setToken: (token) => localStorage.setItem(TOKEN_KEY, token),
  clearToken: () => localStorage.removeItem(TOKEN_KEY)
}

export const api = {
  login: (body) => client.post('/auth/login', body),
  register: (body) => client.post('/auth/register', body),
  profile: () => client.get('/auth/profile'),
  updateProfile: (body) => client.put('/auth/profile', body),

  categories: () => client.get('/categories'),
  createCategory: (body) => client.post('/categories', body),
  updateCategory: (id, body) => client.put(`/categories/${id}`, body),
  deleteCategory: (id) => client.delete(`/categories/${id}`),

  tags: () => client.get('/tags'),
  createTag: (body) => client.post('/tags', body),
  updateTag: (id, body) => client.put(`/tags/${id}`, body),
  deleteTag: (id) => client.delete(`/tags/${id}`),

  ingredients: (params) => client.get('/ingredients', { params }),
  ingredientNotes: (ingredientId) => client.get(`/ingredients/${ingredientId}/purchase-notes`),
  createIngredientNote: (ingredientId, body) => client.post(`/ingredients/${ingredientId}/purchase-notes`, body),

  dishes: (params) => client.get('/dishes', { params }),
  dishDetail: (id) => client.get(`/dishes/${id}`),
  createDish: (body) => client.post('/dishes', body),
  updateDish: (id, body) => client.put(`/dishes/${id}`, body),
  deleteDish: (id) => client.delete(`/dishes/${id}`),
  randomDish: (params) => client.get('/dishes/random/pick', { params }),
  recordDishEvent: (dishId, body) => client.post(`/dishes/${dishId}/events`, body),

  shoppingLists: () => client.get('/shopping-lists'),
  shoppingListDetail: (id) => client.get(`/shopping-lists/${id}`),
  createShoppingList: (body) => client.post('/shopping-lists', body),
  updateShoppingItem: (listId, itemId, body) => client.patch(`/shopping-lists/${listId}/items/${itemId}`, body)
}
