import { createRouter, createWebHistory } from 'vue-router'
import ArticleList from '../views/ArticleList.vue'
import ArticleEdit from '../views/ArticleEdit.vue'
import CategoryManage from '../views/CategoryManage.vue'
import TagManage from '../views/TagManage.vue'

const routes = [
  {
    path: '/',
    redirect: '/articles'
  },
  {
    path: '/articles',
    name: 'ArticleList',
    component: ArticleList
  },
  {
    path: '/articles/new',
    name: 'ArticleNew',
    component: ArticleEdit
  },
  {
    path: '/articles/edit/:id',
    name: 'ArticleEdit',
    component: ArticleEdit
  },
  {
    path: '/categories',
    name: 'CategoryManage',
    component: CategoryManage
  },
  {
    path: '/tags',
    name: 'TagManage',
    component: TagManage
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
