import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import PollView from '../views/PollView.vue'; // <-- Importamos la nueva vista (aún no existe)

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: HomeView
    },
    {
      path: '/poll/:id', // <-- La URL dinámica (ej: /poll/5)
      name: 'poll',
      component: PollView
    }
  ]
})

export default router