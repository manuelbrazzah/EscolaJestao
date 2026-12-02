
import { createRouter, createWebHistory } from 'vue-router';

import Dashboard from '../views/Dashboard.vue';
import Alunos from '../views/Alunos.vue';

const routes = [
    {
        path: '/',
        name: 'Dashboard',
        component: Dashboard,
        meta: {
            titulo: 'Painel Principal',
            descricao: 'Bem-vindo ao sistema Jasmy'
        }
    },
    {
        path: '/alunos',
        name: 'Alunos',
        component: Alunos,
        meta: {
            titulo: 'Gestão de Alunos',
            descricao: 'Registo e gestão dos alunos da escola'
        }
    },
    {
        path: '/matriculas',
        name: 'Matriculas',
        component: Dashboard,
        meta: { titulo: 'Matrículas', descricao: 'Gestão de matrículas' }
    },
    {
        path: '/turmas',
        name: 'Turmas',
        component: Dashboard,
        meta: { titulo: 'Turmas', descricao: 'Gestão de turmas' }
    },
    {
        path: '/professores',
        name: 'Professores',
        component: Dashboard,
        meta: { titulo: 'Professores', descricao: 'Gestão de professores' }
    },
    {
        path: '/disciplinas',
        name: 'Disciplinas',
        component: Dashboard,
        meta: { titulo: 'Disciplinas', descricao: 'Gestão de disciplinas' }
    },
    {
        path: '/pagamentos',
        name: 'Pagamentos',
        component: Dashboard,
        meta: { titulo: 'Pagamentos', descricao: 'Gestão de pagamentos' }
    },
    {
        path: '/definicoes',
        name: 'Definicoes',
        component: Dashboard,
        meta: { titulo: 'Definições', descricao: 'Configurações do sistema' }
    }
];

const router = createRouter({
    history: createWebHistory(),
    routes
});

export default router;
